/*
 * Copyright (C) 2019 Google Inc.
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

package io.github.aaron_gh.sandfly.screenreader.gesture;

import static io.github.aaron_gh.sandfly.utils.gestures.GestureManifold.GESTURE_2_FINGER_PINCH;
import static io.github.aaron_gh.sandfly.utils.gestures.GestureManifold.GESTURE_2_FINGER_ROTATE_CLOCKWISE;
import static io.github.aaron_gh.sandfly.utils.gestures.GestureManifold.GESTURE_2_FINGER_ROTATE_COUNTERCLOCKWISE;
import static io.github.aaron_gh.sandfly.utils.gestures.GestureManifold.GESTURE_2_FINGER_SCRUB;
import static io.github.aaron_gh.sandfly.utils.gestures.GestureManifold.GESTURE_2_FINGER_SINGLE_TAP_AND_HOLD;
import static io.github.aaron_gh.sandfly.utils.gestures.GestureManifold.GESTURE_2_FINGER_SPREAD;
import static io.github.aaron_gh.sandfly.utils.gestures.GestureManifold.GESTURE_3_FINGER_PINCH;
import static io.github.aaron_gh.sandfly.utils.gestures.GestureManifold.GESTURE_3_FINGER_QUADRUPLE_TAP;
import static io.github.aaron_gh.sandfly.utils.gestures.GestureManifold.GESTURE_3_FINGER_SPREAD;
import static io.github.aaron_gh.sandfly.utils.gestures.GestureManifold.GESTURE_4_FINGER_SINGLE_TAP_BOTTOM;
import static io.github.aaron_gh.sandfly.utils.gestures.GestureManifold.GESTURE_4_FINGER_SINGLE_TAP_TOP;
import static io.github.aaron_gh.sandfly.utils.gestures.GestureManifold.GESTURE_4_FINGER_PINCH;
import static io.github.aaron_gh.sandfly.utils.gestures.GestureManifold.GESTURE_4_FINGER_SPREAD;
import static io.github.aaron_gh.sandfly.utils.gestures.GestureManifold.GESTURE_EDGE_LONG_SWIPE_DOWN_FROM_TOP_LEFT;
import static io.github.aaron_gh.sandfly.utils.gestures.GestureManifold.GESTURE_EDGE_LONG_SWIPE_DOWN_FROM_TOP_RIGHT;
import static io.github.aaron_gh.sandfly.utils.gestures.GestureManifold.GESTURE_EDGE_LONG_SWIPE_LEFT_FROM_RIGHT_BOTTOM;
import static io.github.aaron_gh.sandfly.utils.gestures.GestureManifold.GESTURE_EDGE_SWIPE_UP_ALONG_LEFT;
import static io.github.aaron_gh.sandfly.utils.gestures.GestureManifold.GESTURE_EDGE_SWIPE_DOWN_ALONG_LEFT;
import static io.github.aaron_gh.sandfly.utils.gestures.GestureManifold.GESTURE_EDGE_SWIPE_UP_ALONG_RIGHT;
import static io.github.aaron_gh.sandfly.utils.gestures.GestureManifold.GESTURE_EDGE_SWIPE_DOWN_ALONG_RIGHT;
import static io.github.aaron_gh.sandfly.utils.gestures.GestureManifold.GESTURE_EDGE_SWIPE_LEFT_ALONG_TOP;
import static io.github.aaron_gh.sandfly.utils.gestures.GestureManifold.GESTURE_EDGE_SWIPE_RIGHT_ALONG_TOP;
import static io.github.aaron_gh.sandfly.utils.gestures.GestureManifold.GESTURE_EDGE_SWIPE_LEFT_ALONG_BOTTOM;
import static io.github.aaron_gh.sandfly.utils.gestures.GestureManifold.GESTURE_EDGE_SWIPE_RIGHT_ALONG_BOTTOM;
import static io.github.aaron_gh.sandfly.utils.gestures.GestureManifold.GESTURE_CORNER_TOP_LEFT_TAP;
import static io.github.aaron_gh.sandfly.utils.gestures.GestureManifold.GESTURE_CORNER_TOP_LEFT_DOUBLE_TAP;
import static io.github.aaron_gh.sandfly.utils.gestures.GestureManifold.GESTURE_CORNER_TOP_LEFT_TRIPLE_TAP;
import static io.github.aaron_gh.sandfly.utils.gestures.GestureManifold.GESTURE_CORNER_TOP_LEFT_DOUBLE_TAP_AND_HOLD;
import static io.github.aaron_gh.sandfly.utils.gestures.GestureManifold.GESTURE_CORNER_TOP_LEFT_TRIPLE_TAP_AND_HOLD;
import static io.github.aaron_gh.sandfly.utils.gestures.GestureManifold.GESTURE_CORNER_TOP_RIGHT_TAP;
import static io.github.aaron_gh.sandfly.utils.gestures.GestureManifold.GESTURE_CORNER_TOP_RIGHT_DOUBLE_TAP;
import static io.github.aaron_gh.sandfly.utils.gestures.GestureManifold.GESTURE_CORNER_TOP_RIGHT_TRIPLE_TAP;
import static io.github.aaron_gh.sandfly.utils.gestures.GestureManifold.GESTURE_CORNER_TOP_RIGHT_DOUBLE_TAP_AND_HOLD;
import static io.github.aaron_gh.sandfly.utils.gestures.GestureManifold.GESTURE_CORNER_TOP_RIGHT_TRIPLE_TAP_AND_HOLD;
import static io.github.aaron_gh.sandfly.utils.gestures.GestureManifold.GESTURE_CORNER_BOTTOM_LEFT_TAP;
import static io.github.aaron_gh.sandfly.utils.gestures.GestureManifold.GESTURE_CORNER_BOTTOM_LEFT_DOUBLE_TAP;
import static io.github.aaron_gh.sandfly.utils.gestures.GestureManifold.GESTURE_CORNER_BOTTOM_LEFT_TRIPLE_TAP;
import static io.github.aaron_gh.sandfly.utils.gestures.GestureManifold.GESTURE_CORNER_BOTTOM_LEFT_DOUBLE_TAP_AND_HOLD;
import static io.github.aaron_gh.sandfly.utils.gestures.GestureManifold.GESTURE_CORNER_BOTTOM_LEFT_TRIPLE_TAP_AND_HOLD;
import static io.github.aaron_gh.sandfly.utils.gestures.GestureManifold.GESTURE_CORNER_BOTTOM_RIGHT_TAP;
import static io.github.aaron_gh.sandfly.utils.gestures.GestureManifold.GESTURE_CORNER_BOTTOM_RIGHT_DOUBLE_TAP;
import static io.github.aaron_gh.sandfly.utils.gestures.GestureManifold.GESTURE_CORNER_BOTTOM_RIGHT_TRIPLE_TAP;
import static io.github.aaron_gh.sandfly.utils.gestures.GestureManifold.GESTURE_CORNER_BOTTOM_RIGHT_DOUBLE_TAP_AND_HOLD;
import static io.github.aaron_gh.sandfly.utils.gestures.GestureManifold.GESTURE_CORNER_BOTTOM_RIGHT_TRIPLE_TAP_AND_HOLD;
import static io.github.aaron_gh.sandfly.utils.gestures.GestureManifold.GESTURE_EDGE_LONG_SWIPE_LEFT_FROM_RIGHT_TOP;
import static io.github.aaron_gh.sandfly.utils.gestures.GestureManifold.GESTURE_EDGE_LONG_SWIPE_RIGHT_FROM_LEFT_BOTTOM;
import static io.github.aaron_gh.sandfly.utils.gestures.GestureManifold.GESTURE_EDGE_LONG_SWIPE_RIGHT_FROM_LEFT_TOP;
import static io.github.aaron_gh.sandfly.utils.gestures.GestureManifold.GESTURE_EDGE_LONG_SWIPE_UP_FROM_BOTTOM;
import static io.github.aaron_gh.sandfly.utils.gestures.GestureManifold.GESTURE_EDGE_SWIPE_DOWN_FROM_TOP_LEFT;
import static io.github.aaron_gh.sandfly.utils.gestures.GestureManifold.GESTURE_EDGE_SWIPE_DOWN_FROM_TOP_RIGHT;
import static io.github.aaron_gh.sandfly.utils.gestures.GestureManifold.GESTURE_EDGE_SWIPE_LEFT_FROM_RIGHT_BOTTOM;
import static io.github.aaron_gh.sandfly.utils.gestures.GestureManifold.GESTURE_EDGE_SWIPE_LEFT_FROM_RIGHT_TOP;
import static io.github.aaron_gh.sandfly.utils.gestures.GestureManifold.GESTURE_EDGE_SWIPE_RIGHT_FROM_LEFT_BOTTOM;
import static io.github.aaron_gh.sandfly.utils.gestures.GestureManifold.GESTURE_EDGE_SWIPE_RIGHT_FROM_LEFT_TOP;
import static io.github.aaron_gh.sandfly.utils.gestures.GestureManifold.GESTURE_EDGE_SWIPE_UP_FROM_BOTTOM;
import static io.github.aaron_gh.sandfly.utils.gestures.GestureManifold.GESTURE_FAKED_SPLIT_TYPING;
import static io.github.aaron_gh.sandfly.utils.gestures.GestureManifold.GESTURE_SWIPE_DOWN_AND_HOLD;
import static io.github.aaron_gh.sandfly.utils.gestures.GestureManifold.GESTURE_SWIPE_DOWN_AND_LEFT_AND_HOLD;
import static io.github.aaron_gh.sandfly.utils.gestures.GestureManifold.GESTURE_SWIPE_DOWN_AND_RIGHT_AND_HOLD;
import static io.github.aaron_gh.sandfly.utils.gestures.GestureManifold.GESTURE_SWIPE_DOWN_AND_UP_AND_HOLD;
import static io.github.aaron_gh.sandfly.utils.gestures.GestureManifold.GESTURE_SWIPE_LEFT_AND_DOWN_AND_HOLD;
import static io.github.aaron_gh.sandfly.utils.gestures.GestureManifold.GESTURE_SWIPE_LEFT_AND_HOLD;
import static io.github.aaron_gh.sandfly.utils.gestures.GestureManifold.GESTURE_SWIPE_LEFT_AND_RIGHT_AND_HOLD;
import static io.github.aaron_gh.sandfly.utils.gestures.GestureManifold.GESTURE_SWIPE_LEFT_AND_UP_AND_HOLD;
import static io.github.aaron_gh.sandfly.utils.gestures.GestureManifold.GESTURE_SWIPE_RIGHT_AND_DOWN_AND_HOLD;
import static io.github.aaron_gh.sandfly.utils.gestures.GestureManifold.GESTURE_SWIPE_RIGHT_AND_HOLD;
import static io.github.aaron_gh.sandfly.utils.gestures.GestureManifold.GESTURE_SWIPE_RIGHT_AND_LEFT_AND_HOLD;
import static io.github.aaron_gh.sandfly.utils.gestures.GestureManifold.GESTURE_SWIPE_RIGHT_AND_UP_AND_HOLD;
import static io.github.aaron_gh.sandfly.utils.gestures.GestureManifold.GESTURE_SWIPE_UP_AND_DOWN_AND_HOLD;
import static io.github.aaron_gh.sandfly.utils.gestures.GestureManifold.GESTURE_SWIPE_UP_AND_HOLD;
import static io.github.aaron_gh.sandfly.utils.gestures.GestureManifold.GESTURE_SWIPE_UP_AND_LEFT_AND_HOLD;
import static io.github.aaron_gh.sandfly.utils.gestures.GestureManifold.GESTURE_SWIPE_UP_AND_RIGHT_AND_HOLD;
import static io.github.aaron_gh.sandfly.utils.gestures.GestureManifold.GESTURE_TAP_HOLD_AND_2ND_FINGER_BACKWARD_DOUBLE_TAP;
import static io.github.aaron_gh.sandfly.utils.gestures.GestureManifold.GESTURE_TAP_HOLD_AND_2ND_FINGER_FORWARD_DOUBLE_TAP;

import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.FingerprintGestureController;
import android.annotation.SuppressLint;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.SharedPreferences.OnSharedPreferenceChangeListener;
import android.content.res.Configuration;
import android.text.TextUtils;
import androidx.annotation.IntDef;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;
import androidx.annotation.VisibleForTesting;
import io.github.aaron_gh.sandfly.screenreader.R;
import io.github.aaron_gh.sandfly.screenreader.backup.SettingsProfiles;
import io.github.aaron_gh.sandfly.screenreader.commands.Commands;
import io.github.aaron_gh.sandfly.screenreader.compositor.GestureShortcutProvider;
import io.github.aaron_gh.sandfly.screenreader.flags.FeatureFlagReader;
import io.github.aaron_gh.sandfly.screenreader.preference.PreferencesActivityUtils;
import io.github.aaron_gh.sandfly.utils.FeatureSupport;
import io.github.aaron_gh.sandfly.utils.FormFactorUtils;
import io.github.aaron_gh.sandfly.utils.Logger;
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils;
import io.github.aaron_gh.sandfly.utils.gestures.GestureConfiguration;
import io.github.aaron_gh.sandfly.utils.gestures.GestureManifold;
import io.github.aaron_gh.sandfly.utils.gestures.HoldGestureIds;
import io.github.aaron_gh.sandfly.utils.gestures.TwoStrokeSwipeIds;
import io.github.aaron_gh.sandfly.libraries.utils.log.LogUtils;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * The class provides gesture and action mappings in TalkBack for quick access. It updates cache
 * mappings whenever preference or screen layout changed.
 */
public class GestureShortcutMapping implements GestureShortcutProvider {
  private static final String TAG = GestureShortcutMapping.class.getSimpleName();

  /**
   * Type of gestures. The value is also used to prioritize gestures if multi-gestures are assigned
   * to one action. Smaller value has higher priority. For example, when creating the usage hint, we
   * prefer to use multi-finger gestures(value 0), then use single finger gestures(value 1) if no
   * multi-finger gestures are found.
   */
  @IntDef({MULTI_FINGER, SINGLE_FINGER, FINGERPRINT})
  @Retention(RetentionPolicy.SOURCE)
  private @interface GestureType {}

  private static final int MULTI_FINGER = 0;
  private static final int SINGLE_FINGER = 1;
  private static final int FINGERPRINT = 2;

  /** Defines how the gesture works with right-to-left screen. */
  @IntDef({RTL_UNRELATED, LTR_GESTURE, RTL_GESTURE})
  @Retention(RetentionPolicy.SOURCE)
  private @interface RTLType {}

  private static final int RTL_UNRELATED = 0;
  private static final int LTR_GESTURE = 1;
  private static final int RTL_GESTURE = 2;

  // The number of gesture sets to be provided.
  private static final int NUMBER_OF_GESTURE_SET = 2;

  /** List all of supported gestures. */
  private enum SandFlyGesture {
    SWIPE_UP(
        AccessibilityService.GESTURE_SWIPE_UP,
        SINGLE_FINGER,
        R.string.pref_shortcut_up_key,
        R.string.pref_shortcut_up_default),
    SWIPE_DOWN(
        AccessibilityService.GESTURE_SWIPE_DOWN,
        SINGLE_FINGER,
        R.string.pref_shortcut_down_key,
        R.string.pref_shortcut_down_default),
    SWIPE_LEFT(
        AccessibilityService.GESTURE_SWIPE_LEFT,
        SINGLE_FINGER,
        LTR_GESTURE,
        R.string.pref_shortcut_left_key,
        R.string.pref_shortcut_left_default),
    SWIPE_LEFT_RTL(
        AccessibilityService.GESTURE_SWIPE_LEFT,
        SINGLE_FINGER,
        RTL_GESTURE,
        R.string.pref_shortcut_right_key,
        R.string.pref_shortcut_right_default),
    SWIPE_RIGHT(
        AccessibilityService.GESTURE_SWIPE_RIGHT,
        SINGLE_FINGER,
        LTR_GESTURE,
        R.string.pref_shortcut_right_key,
        R.string.pref_shortcut_right_default),
    SWIPE_RIGHT_RTL(
        AccessibilityService.GESTURE_SWIPE_RIGHT,
        SINGLE_FINGER,
        RTL_GESTURE,
        R.string.pref_shortcut_left_key,
        R.string.pref_shortcut_left_default),
    SWIPE_UP_AND_DOWN(
        AccessibilityService.GESTURE_SWIPE_UP_AND_DOWN,
        SINGLE_FINGER,
        R.string.pref_shortcut_up_and_down_key,
        R.string.pref_shortcut_up_and_down_default),
    SWIPE_DOWN_AND_UP(
        AccessibilityService.GESTURE_SWIPE_DOWN_AND_UP,
        SINGLE_FINGER,
        R.string.pref_shortcut_down_and_up_key,
        R.string.pref_shortcut_down_and_up_default),
    SWIPE_LEFT_AND_RIGHT(
        AccessibilityService.GESTURE_SWIPE_LEFT_AND_RIGHT,
        SINGLE_FINGER,
        LTR_GESTURE,
        R.string.pref_shortcut_left_and_right_key,
        R.string.pref_shortcut_left_and_right_default),
    SWIPE_LEFT_AND_RIGHT_RTL(
        AccessibilityService.GESTURE_SWIPE_LEFT_AND_RIGHT,
        SINGLE_FINGER,
        RTL_GESTURE,
        R.string.pref_shortcut_right_and_left_key,
        R.string.pref_shortcut_right_and_left_default),
    SWIPE_RIGHT_AND_LEFT(
        AccessibilityService.GESTURE_SWIPE_RIGHT_AND_LEFT,
        SINGLE_FINGER,
        LTR_GESTURE,
        R.string.pref_shortcut_right_and_left_key,
        R.string.pref_shortcut_right_and_left_default),
    SWIPE_RIGHT_AND_LEFT_RTL(
        AccessibilityService.GESTURE_SWIPE_RIGHT_AND_LEFT,
        SINGLE_FINGER,
        RTL_GESTURE,
        R.string.pref_shortcut_left_and_right_key,
        R.string.pref_shortcut_left_and_right_default),
    SWIPE_UP_AND_LEFT(
        AccessibilityService.GESTURE_SWIPE_UP_AND_LEFT,
        SINGLE_FINGER,
        R.string.pref_shortcut_up_and_left_key,
        R.string.pref_shortcut_up_and_left_default),
    SWIPE_UP_AND_RIGHT(
        AccessibilityService.GESTURE_SWIPE_UP_AND_RIGHT,
        SINGLE_FINGER,
        R.string.pref_shortcut_up_and_right_key,
        R.string.pref_shortcut_up_and_right_default),
    SWIPE_DOWN_AND_LEFT(
        AccessibilityService.GESTURE_SWIPE_DOWN_AND_LEFT,
        SINGLE_FINGER,
        R.string.pref_shortcut_down_and_left_key,
        R.string.pref_shortcut_down_and_left_default),
    SWIPE_DOWN_AND_RIGHT(
        AccessibilityService.GESTURE_SWIPE_DOWN_AND_RIGHT,
        SINGLE_FINGER,
        R.string.pref_shortcut_down_and_right_key,
        R.string.pref_shortcut_down_and_right_default),
    SWIPE_RIGHT_AND_DOWN(
        AccessibilityService.GESTURE_SWIPE_RIGHT_AND_DOWN,
        SINGLE_FINGER,
        R.string.pref_shortcut_right_and_down_key,
        R.string.pref_shortcut_right_and_down_default),
    SWIPE_RIGHT_AND_UP(
        AccessibilityService.GESTURE_SWIPE_RIGHT_AND_UP,
        SINGLE_FINGER,
        R.string.pref_shortcut_right_and_up_key,
        R.string.pref_shortcut_right_and_up_default),
    SWIPE_LEFT_AND_DOWN(
        AccessibilityService.GESTURE_SWIPE_LEFT_AND_DOWN,
        SINGLE_FINGER,
        R.string.pref_shortcut_left_and_down_key,
        R.string.pref_shortcut_left_and_down_default),
    SWIPE_LEFT_AND_UP(
        AccessibilityService.GESTURE_SWIPE_LEFT_AND_UP,
        SINGLE_FINGER,
        R.string.pref_shortcut_left_and_up_key,
        R.string.pref_shortcut_left_and_up_default),
    // One-finger swipes that end with the finger resting before it lifts. Only recognized when
    // SandFly detects gestures itself.
    SWIPE_UP_AND_HOLD(
        GESTURE_SWIPE_UP_AND_HOLD,
        SINGLE_FINGER,
        R.string.pref_shortcut_up_and_hold_key,
        R.string.pref_shortcut_up_and_hold_default),
    SWIPE_DOWN_AND_HOLD(
        GESTURE_SWIPE_DOWN_AND_HOLD,
        SINGLE_FINGER,
        R.string.pref_shortcut_down_and_hold_key,
        R.string.pref_shortcut_down_and_hold_default),
    SWIPE_LEFT_AND_HOLD(
        GESTURE_SWIPE_LEFT_AND_HOLD,
        SINGLE_FINGER,
        LTR_GESTURE,
        R.string.pref_shortcut_left_and_hold_key,
        R.string.pref_shortcut_left_and_hold_default),
    SWIPE_LEFT_AND_HOLD_RTL(
        GESTURE_SWIPE_LEFT_AND_HOLD,
        SINGLE_FINGER,
        RTL_GESTURE,
        R.string.pref_shortcut_right_and_hold_key,
        R.string.pref_shortcut_right_and_hold_default),
    SWIPE_RIGHT_AND_HOLD(
        GESTURE_SWIPE_RIGHT_AND_HOLD,
        SINGLE_FINGER,
        LTR_GESTURE,
        R.string.pref_shortcut_right_and_hold_key,
        R.string.pref_shortcut_right_and_hold_default),
    SWIPE_RIGHT_AND_HOLD_RTL(
        GESTURE_SWIPE_RIGHT_AND_HOLD,
        SINGLE_FINGER,
        RTL_GESTURE,
        R.string.pref_shortcut_left_and_hold_key,
        R.string.pref_shortcut_left_and_hold_default),
    SWIPE_UP_AND_DOWN_AND_HOLD(
        GESTURE_SWIPE_UP_AND_DOWN_AND_HOLD,
        SINGLE_FINGER,
        R.string.pref_shortcut_up_and_down_and_hold_key,
        R.string.pref_shortcut_up_and_down_and_hold_default),
    SWIPE_DOWN_AND_UP_AND_HOLD(
        GESTURE_SWIPE_DOWN_AND_UP_AND_HOLD,
        SINGLE_FINGER,
        R.string.pref_shortcut_down_and_up_and_hold_key,
        R.string.pref_shortcut_down_and_up_and_hold_default),
    SWIPE_LEFT_AND_RIGHT_AND_HOLD(
        GESTURE_SWIPE_LEFT_AND_RIGHT_AND_HOLD,
        SINGLE_FINGER,
        LTR_GESTURE,
        R.string.pref_shortcut_left_and_right_and_hold_key,
        R.string.pref_shortcut_left_and_right_and_hold_default),
    SWIPE_LEFT_AND_RIGHT_AND_HOLD_RTL(
        GESTURE_SWIPE_LEFT_AND_RIGHT_AND_HOLD,
        SINGLE_FINGER,
        RTL_GESTURE,
        R.string.pref_shortcut_right_and_left_and_hold_key,
        R.string.pref_shortcut_right_and_left_and_hold_default),
    SWIPE_RIGHT_AND_LEFT_AND_HOLD(
        GESTURE_SWIPE_RIGHT_AND_LEFT_AND_HOLD,
        SINGLE_FINGER,
        LTR_GESTURE,
        R.string.pref_shortcut_right_and_left_and_hold_key,
        R.string.pref_shortcut_right_and_left_and_hold_default),
    SWIPE_RIGHT_AND_LEFT_AND_HOLD_RTL(
        GESTURE_SWIPE_RIGHT_AND_LEFT_AND_HOLD,
        SINGLE_FINGER,
        RTL_GESTURE,
        R.string.pref_shortcut_left_and_right_and_hold_key,
        R.string.pref_shortcut_left_and_right_and_hold_default),
    SWIPE_UP_AND_LEFT_AND_HOLD(
        GESTURE_SWIPE_UP_AND_LEFT_AND_HOLD,
        SINGLE_FINGER,
        R.string.pref_shortcut_up_and_left_and_hold_key,
        R.string.pref_shortcut_up_and_left_and_hold_default),
    SWIPE_UP_AND_RIGHT_AND_HOLD(
        GESTURE_SWIPE_UP_AND_RIGHT_AND_HOLD,
        SINGLE_FINGER,
        R.string.pref_shortcut_up_and_right_and_hold_key,
        R.string.pref_shortcut_up_and_right_and_hold_default),
    SWIPE_DOWN_AND_LEFT_AND_HOLD(
        GESTURE_SWIPE_DOWN_AND_LEFT_AND_HOLD,
        SINGLE_FINGER,
        R.string.pref_shortcut_down_and_left_and_hold_key,
        R.string.pref_shortcut_down_and_left_and_hold_default),
    SWIPE_DOWN_AND_RIGHT_AND_HOLD(
        GESTURE_SWIPE_DOWN_AND_RIGHT_AND_HOLD,
        SINGLE_FINGER,
        R.string.pref_shortcut_down_and_right_and_hold_key,
        R.string.pref_shortcut_down_and_right_and_hold_default),
    SWIPE_LEFT_AND_UP_AND_HOLD(
        GESTURE_SWIPE_LEFT_AND_UP_AND_HOLD,
        SINGLE_FINGER,
        R.string.pref_shortcut_left_and_up_and_hold_key,
        R.string.pref_shortcut_left_and_up_and_hold_default),
    SWIPE_LEFT_AND_DOWN_AND_HOLD(
        GESTURE_SWIPE_LEFT_AND_DOWN_AND_HOLD,
        SINGLE_FINGER,
        R.string.pref_shortcut_left_and_down_and_hold_key,
        R.string.pref_shortcut_left_and_down_and_hold_default),
    SWIPE_RIGHT_AND_UP_AND_HOLD(
        GESTURE_SWIPE_RIGHT_AND_UP_AND_HOLD,
        SINGLE_FINGER,
        R.string.pref_shortcut_right_and_up_and_hold_key,
        R.string.pref_shortcut_right_and_up_and_hold_default),
    SWIPE_RIGHT_AND_DOWN_AND_HOLD(
        GESTURE_SWIPE_RIGHT_AND_DOWN_AND_HOLD,
        SINGLE_FINGER,
        R.string.pref_shortcut_right_and_down_and_hold_key,
        R.string.pref_shortcut_right_and_down_and_hold_default),
    // One-finger Tap
    ONE_FINGER_DOUBLE_TAP(
        AccessibilityService.GESTURE_DOUBLE_TAP,
        MULTI_FINGER,
        R.string.pref_shortcut_1finger_2tap_key,
        R.string.pref_shortcut_1finger_2tap_default),
    ONE_FINGER_DOUBLE_TAP_AND_HOLD(
        AccessibilityService.GESTURE_DOUBLE_TAP_AND_HOLD,
        MULTI_FINGER,
        R.string.pref_shortcut_1finger_2tap_hold_key,
        R.string.pref_shortcut_1finger_2tap_hold_default),
    // Only recognized when SandFly detects gestures itself.
    ONE_FINGER_TRIPLE_TAP(
        GestureManifold.GESTURE_TRIPLE_TAP,
        SINGLE_FINGER,
        R.string.pref_shortcut_1finger_3tap_key,
        R.string.pref_shortcut_1finger_3tap_default),
    ONE_FINGER_QUADRUPLE_TAP(
        GestureManifold.GESTURE_QUADRUPLE_TAP,
        SINGLE_FINGER,
        R.string.pref_shortcut_1finger_4tap_key,
        R.string.pref_shortcut_1finger_4tap_default),
    // Multi-finger Gestures
    TWO_FINGER_SINGLE_TAP(
        AccessibilityService.GESTURE_2_FINGER_SINGLE_TAP,
        MULTI_FINGER,
        R.string.pref_shortcut_2finger_1tap_key,
        R.string.pref_shortcut_2finger_1tap_default),
    TWO_FINGER_SINGLE_TAP_AND_HOLD(
        GESTURE_2_FINGER_SINGLE_TAP_AND_HOLD,
        MULTI_FINGER,
        R.string.pref_shortcut_2finger_1tap_hold_key,
        R.string.pref_shortcut_2finger_1tap_hold_default),
    TWO_FINGER_DOUBLE_TAP(
        AccessibilityService.GESTURE_2_FINGER_DOUBLE_TAP,
        MULTI_FINGER,
        R.string.pref_shortcut_2finger_2tap_key,
        R.string.pref_shortcut_2finger_2tap_default),
    // Only recognized when SandFly detects gestures itself.
    TWO_FINGER_DOUBLE_TAP_TOP_AND_BOTTOM(
        GestureManifold.GESTURE_2_FINGER_DOUBLE_TAP_TOP_AND_BOTTOM,
        MULTI_FINGER,
        R.string.pref_shortcut_2finger_2tap_top_bottom_key,
        R.string.pref_shortcut_2finger_2tap_top_bottom_default),
    TWO_FINGER_TRIPLE_TAP(
        AccessibilityService.GESTURE_2_FINGER_TRIPLE_TAP,
        MULTI_FINGER,
        R.string.pref_shortcut_2finger_3tap_key,
        R.string.pref_shortcut_2finger_3tap_default),
    THREE_FINGER_SINGLE_TAP(
        AccessibilityService.GESTURE_3_FINGER_SINGLE_TAP,
        MULTI_FINGER,
        R.string.pref_shortcut_3finger_1tap_key,
        R.string.pref_shortcut_3finger_1tap_default),
    THREE_FINGER_DOUBLE_TAP(
        AccessibilityService.GESTURE_3_FINGER_DOUBLE_TAP,
        MULTI_FINGER,
        R.string.pref_shortcut_3finger_2tap_key,
        R.string.pref_shortcut_3finger_2tap_default),
    THREE_FINGER_TRIPLE_TAP(
        AccessibilityService.GESTURE_3_FINGER_TRIPLE_TAP,
        MULTI_FINGER,
        R.string.pref_shortcut_3finger_3tap_key,
        R.string.pref_shortcut_3finger_3tap_default),
    // Only recognized when Backtalk detects gestures itself.
    THREE_FINGER_QUADRUPLE_TAP(
        GESTURE_3_FINGER_QUADRUPLE_TAP,
        MULTI_FINGER,
        R.string.pref_shortcut_3finger_4tap_key,
        R.string.pref_shortcut_3finger_4tap_default),
    THREE_FINGER_TRIPLE_TAP_AND_HOLD(
        AccessibilityService.GESTURE_3_FINGER_TRIPLE_TAP_AND_HOLD,
        MULTI_FINGER,
        R.string.pref_shortcut_3finger_3tap_hold_key,
        R.string.pref_shortcut_3finger_3tap_hold_default),
    FOUR_FINGER_SINGLE_TAP(
        AccessibilityService.GESTURE_4_FINGER_SINGLE_TAP,
        MULTI_FINGER,
        R.string.pref_shortcut_4finger_1tap_key,
        R.string.pref_shortcut_4finger_1tap_default),
    // Only recognized when SandFly detects gestures itself.
    FOUR_FINGER_SINGLE_TAP_TOP(
        GESTURE_4_FINGER_SINGLE_TAP_TOP,
        MULTI_FINGER,
        R.string.pref_shortcut_4finger_1tap_top_key,
        R.string.pref_shortcut_4finger_1tap_top_default),
    FOUR_FINGER_SINGLE_TAP_BOTTOM(
        GESTURE_4_FINGER_SINGLE_TAP_BOTTOM,
        MULTI_FINGER,
        R.string.pref_shortcut_4finger_1tap_bottom_key,
        R.string.pref_shortcut_4finger_1tap_bottom_default),
    FOUR_FINGER_DOUBLE_TAP(
        AccessibilityService.GESTURE_4_FINGER_DOUBLE_TAP,
        MULTI_FINGER,
        R.string.pref_shortcut_4finger_2tap_key,
        R.string.pref_shortcut_4finger_2tap_default),
    FOUR_FINGER_TRIPLE_TAP(
        AccessibilityService.GESTURE_4_FINGER_TRIPLE_TAP,
        MULTI_FINGER,
        R.string.pref_shortcut_4finger_3tap_key,
        R.string.pref_shortcut_4finger_3tap_default),
    TWO_FINGER_SWIPE_UP(
        AccessibilityService.GESTURE_2_FINGER_SWIPE_UP,
        MULTI_FINGER,
        R.string.pref_shortcut_2finger_swipe_up_key,
        R.string.pref_shortcut_2finger_swipe_up_default),
    TWO_FINGER_SWIPE_DOWN(
        AccessibilityService.GESTURE_2_FINGER_SWIPE_DOWN,
        MULTI_FINGER,
        R.string.pref_shortcut_2finger_swipe_down_key,
        R.string.pref_shortcut_2finger_swipe_down_default),
    TWO_FINGER_SWIPE_LEFT(
        AccessibilityService.GESTURE_2_FINGER_SWIPE_LEFT,
        MULTI_FINGER,
        R.string.pref_shortcut_2finger_swipe_left_key,
        R.string.pref_shortcut_2finger_swipe_left_default),
    TWO_FINGER_SWIPE_RIGHT(
        AccessibilityService.GESTURE_2_FINGER_SWIPE_RIGHT,
        MULTI_FINGER,
        R.string.pref_shortcut_2finger_swipe_right_key,
        R.string.pref_shortcut_2finger_swipe_right_default),
    THREE_FINGER_SWIPE_UP(
        AccessibilityService.GESTURE_3_FINGER_SWIPE_UP,
        MULTI_FINGER,
        R.string.pref_shortcut_3finger_swipe_up_key,
        R.string.pref_shortcut_3finger_swipe_up_default),
    THREE_FINGER_SWIPE_DOWN(
        AccessibilityService.GESTURE_3_FINGER_SWIPE_DOWN,
        MULTI_FINGER,
        R.string.pref_shortcut_3finger_swipe_down_key,
        R.string.pref_shortcut_3finger_swipe_down_default),
    THREE_FINGER_SWIPE_LEFT(
        AccessibilityService.GESTURE_3_FINGER_SWIPE_LEFT,
        MULTI_FINGER,
        R.string.pref_shortcut_3finger_swipe_left_key,
        R.string.pref_shortcut_3finger_swipe_left_default),
    THREE_FINGER_SWIPE_RIGHT(
        AccessibilityService.GESTURE_3_FINGER_SWIPE_RIGHT,
        MULTI_FINGER,
        R.string.pref_shortcut_3finger_swipe_right_key,
        R.string.pref_shortcut_3finger_swipe_right_default),
    FOUR_FINGER_SWIPE_UP(
        AccessibilityService.GESTURE_4_FINGER_SWIPE_UP,
        MULTI_FINGER,
        R.string.pref_shortcut_4finger_swipe_up_key,
        R.string.pref_shortcut_4finger_swipe_up_default),
    FOUR_FINGER_SWIPE_DOWN(
        AccessibilityService.GESTURE_4_FINGER_SWIPE_DOWN,
        MULTI_FINGER,
        R.string.pref_shortcut_4finger_swipe_down_key,
        R.string.pref_shortcut_4finger_swipe_down_default),
    FOUR_FINGER_SWIPE_LEFT(
        AccessibilityService.GESTURE_4_FINGER_SWIPE_LEFT,
        MULTI_FINGER,
        R.string.pref_shortcut_4finger_swipe_left_key,
        R.string.pref_shortcut_4finger_swipe_left_default),
    FOUR_FINGER_SWIPE_RIGHT(
        AccessibilityService.GESTURE_4_FINGER_SWIPE_RIGHT,
        MULTI_FINGER,
        R.string.pref_shortcut_4finger_swipe_right_key,
        R.string.pref_shortcut_4finger_swipe_right_default),
    TWO_FINGER_DOUBLE_TAP_AND_HOLD(
        AccessibilityService.GESTURE_2_FINGER_DOUBLE_TAP_AND_HOLD,
        MULTI_FINGER,
        R.string.pref_shortcut_2finger_2tap_hold_key,
        R.string.pref_shortcut_2finger_2tap_hold_default),
    THREE_FINGER_TAP_AND_HOLD(
        AccessibilityService.GESTURE_3_FINGER_SINGLE_TAP_AND_HOLD,
        MULTI_FINGER,
        R.string.pref_shortcut_3finger_1tap_hold_key,
        R.string.pref_shortcut_3finger_1tap_hold_default),
    THREE_FINGER_DOUBLE_TAP_AND_HOLD(
        AccessibilityService.GESTURE_3_FINGER_DOUBLE_TAP_AND_HOLD,
        MULTI_FINGER,
        R.string.pref_shortcut_3finger_2tap_hold_key,
        R.string.pref_shortcut_3finger_2tap_hold_default),
    FOUR_FINGER_DOUBLE_TAP_AND_HOLD(
        AccessibilityService.GESTURE_4_FINGER_DOUBLE_TAP_AND_HOLD,
        MULTI_FINGER,
        R.string.pref_shortcut_4finger_2tap_hold_key,
        R.string.pref_shortcut_4finger_2tap_hold_default),
    TWO_FINGER_TRIPLE_TAP_AND_HOLD(
        AccessibilityService.GESTURE_2_FINGER_TRIPLE_TAP_AND_HOLD,
        MULTI_FINGER,
        R.string.pref_shortcut_2finger_3tap_hold_key,
        R.string.pref_shortcut_2finger_3tap_hold_default),
    // Only recognized when TalkBack detects gestures itself.
    TWO_FINGER_ROTATE_CLOCKWISE(
        GESTURE_2_FINGER_ROTATE_CLOCKWISE,
        MULTI_FINGER,
        R.string.pref_shortcut_2finger_rotate_clockwise_key,
        R.string.pref_shortcut_2finger_rotate_clockwise_default),
    TWO_FINGER_ROTATE_COUNTERCLOCKWISE(
        GESTURE_2_FINGER_ROTATE_COUNTERCLOCKWISE,
        MULTI_FINGER,
        R.string.pref_shortcut_2finger_rotate_counterclockwise_key,
        R.string.pref_shortcut_2finger_rotate_counterclockwise_default),
    // Two-finger angle gestures. Only recognized when SandFly detects gestures itself and handles
    // two-finger swipes.
    TWO_FINGER_SWIPE_UP_AND_LEFT(
        GestureManifold.GESTURE_2_FINGER_SWIPE_UP_AND_LEFT,
        MULTI_FINGER,
        R.string.pref_shortcut_2finger_up_and_left_key,
        R.string.pref_shortcut_2finger_up_and_left_default),
    TWO_FINGER_SWIPE_UP_AND_RIGHT(
        GestureManifold.GESTURE_2_FINGER_SWIPE_UP_AND_RIGHT,
        MULTI_FINGER,
        R.string.pref_shortcut_2finger_up_and_right_key,
        R.string.pref_shortcut_2finger_up_and_right_default),
    TWO_FINGER_SWIPE_DOWN_AND_LEFT(
        GestureManifold.GESTURE_2_FINGER_SWIPE_DOWN_AND_LEFT,
        MULTI_FINGER,
        R.string.pref_shortcut_2finger_down_and_left_key,
        R.string.pref_shortcut_2finger_down_and_left_default),
    TWO_FINGER_SWIPE_DOWN_AND_RIGHT(
        GestureManifold.GESTURE_2_FINGER_SWIPE_DOWN_AND_RIGHT,
        MULTI_FINGER,
        R.string.pref_shortcut_2finger_down_and_right_key,
        R.string.pref_shortcut_2finger_down_and_right_default),
    TWO_FINGER_SWIPE_LEFT_AND_UP(
        GestureManifold.GESTURE_2_FINGER_SWIPE_LEFT_AND_UP,
        MULTI_FINGER,
        R.string.pref_shortcut_2finger_left_and_up_key,
        R.string.pref_shortcut_2finger_left_and_up_default),
    TWO_FINGER_SWIPE_LEFT_AND_DOWN(
        GestureManifold.GESTURE_2_FINGER_SWIPE_LEFT_AND_DOWN,
        MULTI_FINGER,
        R.string.pref_shortcut_2finger_left_and_down_key,
        R.string.pref_shortcut_2finger_left_and_down_default),
    TWO_FINGER_SWIPE_RIGHT_AND_UP(
        GestureManifold.GESTURE_2_FINGER_SWIPE_RIGHT_AND_UP,
        MULTI_FINGER,
        R.string.pref_shortcut_2finger_right_and_up_key,
        R.string.pref_shortcut_2finger_right_and_up_default),
    TWO_FINGER_SWIPE_RIGHT_AND_DOWN(
        GestureManifold.GESTURE_2_FINGER_SWIPE_RIGHT_AND_DOWN,
        MULTI_FINGER,
        R.string.pref_shortcut_2finger_right_and_down_key,
        R.string.pref_shortcut_2finger_right_and_down_default),
    TWO_FINGER_SCRUB(
        GESTURE_2_FINGER_SCRUB,
        MULTI_FINGER,
        R.string.pref_shortcut_2finger_scrub_key,
        R.string.pref_shortcut_2finger_scrub_default),
    // Pinches and spreads. Only recognized when Backtalk detects gestures itself.
    TWO_FINGER_PINCH(
        GESTURE_2_FINGER_PINCH,
        MULTI_FINGER,
        R.string.pref_shortcut_2finger_pinch_key,
        R.string.pref_shortcut_2finger_pinch_default),
    TWO_FINGER_SPREAD(
        GESTURE_2_FINGER_SPREAD,
        MULTI_FINGER,
        R.string.pref_shortcut_2finger_spread_key,
        R.string.pref_shortcut_2finger_spread_default),
    THREE_FINGER_PINCH(
        GESTURE_3_FINGER_PINCH,
        MULTI_FINGER,
        R.string.pref_shortcut_3finger_pinch_key,
        R.string.pref_shortcut_3finger_pinch_default),
    THREE_FINGER_SPREAD(
        GESTURE_3_FINGER_SPREAD,
        MULTI_FINGER,
        R.string.pref_shortcut_3finger_spread_key,
        R.string.pref_shortcut_3finger_spread_default),
    FOUR_FINGER_PINCH(
        GESTURE_4_FINGER_PINCH,
        MULTI_FINGER,
        R.string.pref_shortcut_4finger_pinch_key,
        R.string.pref_shortcut_4finger_pinch_default),
    FOUR_FINGER_SPREAD(
        GESTURE_4_FINGER_SPREAD,
        MULTI_FINGER,
        R.string.pref_shortcut_4finger_spread_key,
        R.string.pref_shortcut_4finger_spread_default),
    // Edge gestures. Only recognized when Backtalk detects gestures itself.
    EDGE_SWIPE_UP_FROM_BOTTOM(
        GESTURE_EDGE_SWIPE_UP_FROM_BOTTOM,
        SINGLE_FINGER,
        R.string.pref_shortcut_edge_bottom_up_key,
        R.string.pref_shortcut_edge_bottom_up_default),
    EDGE_LONG_SWIPE_UP_FROM_BOTTOM(
        GESTURE_EDGE_LONG_SWIPE_UP_FROM_BOTTOM,
        SINGLE_FINGER,
        R.string.pref_shortcut_edge_bottom_long_up_key,
        R.string.pref_shortcut_edge_bottom_long_up_default),
    EDGE_SWIPE_DOWN_FROM_TOP_LEFT(
        GESTURE_EDGE_SWIPE_DOWN_FROM_TOP_LEFT,
        SINGLE_FINGER,
        R.string.pref_shortcut_edge_top_left_down_key,
        R.string.pref_shortcut_edge_top_left_down_default),
    EDGE_SWIPE_DOWN_FROM_TOP_RIGHT(
        GESTURE_EDGE_SWIPE_DOWN_FROM_TOP_RIGHT,
        SINGLE_FINGER,
        R.string.pref_shortcut_edge_top_right_down_key,
        R.string.pref_shortcut_edge_top_right_down_default),
    EDGE_LONG_SWIPE_DOWN_FROM_TOP_LEFT(
        GESTURE_EDGE_LONG_SWIPE_DOWN_FROM_TOP_LEFT,
        SINGLE_FINGER,
        R.string.pref_shortcut_edge_top_left_long_down_key,
        R.string.pref_shortcut_edge_top_left_long_down_default),
    EDGE_LONG_SWIPE_DOWN_FROM_TOP_RIGHT(
        GESTURE_EDGE_LONG_SWIPE_DOWN_FROM_TOP_RIGHT,
        SINGLE_FINGER,
        R.string.pref_shortcut_edge_top_right_long_down_key,
        R.string.pref_shortcut_edge_top_right_long_down_default),
    EDGE_SWIPE_RIGHT_FROM_LEFT_TOP(
        GESTURE_EDGE_SWIPE_RIGHT_FROM_LEFT_TOP,
        SINGLE_FINGER,
        R.string.pref_shortcut_edge_left_top_right_key,
        R.string.pref_shortcut_edge_left_top_right_default),
    EDGE_LONG_SWIPE_RIGHT_FROM_LEFT_TOP(
        GESTURE_EDGE_LONG_SWIPE_RIGHT_FROM_LEFT_TOP,
        SINGLE_FINGER,
        R.string.pref_shortcut_edge_left_top_long_right_key,
        R.string.pref_shortcut_edge_left_top_long_right_default),
    EDGE_SWIPE_RIGHT_FROM_LEFT_BOTTOM(
        GESTURE_EDGE_SWIPE_RIGHT_FROM_LEFT_BOTTOM,
        SINGLE_FINGER,
        R.string.pref_shortcut_edge_left_bottom_right_key,
        R.string.pref_shortcut_edge_left_bottom_right_default),
    EDGE_LONG_SWIPE_RIGHT_FROM_LEFT_BOTTOM(
        GESTURE_EDGE_LONG_SWIPE_RIGHT_FROM_LEFT_BOTTOM,
        SINGLE_FINGER,
        R.string.pref_shortcut_edge_left_bottom_long_right_key,
        R.string.pref_shortcut_edge_left_bottom_long_right_default),
    EDGE_SWIPE_LEFT_FROM_RIGHT_TOP(
        GESTURE_EDGE_SWIPE_LEFT_FROM_RIGHT_TOP,
        SINGLE_FINGER,
        R.string.pref_shortcut_edge_right_top_left_key,
        R.string.pref_shortcut_edge_right_top_left_default),
    EDGE_LONG_SWIPE_LEFT_FROM_RIGHT_TOP(
        GESTURE_EDGE_LONG_SWIPE_LEFT_FROM_RIGHT_TOP,
        SINGLE_FINGER,
        R.string.pref_shortcut_edge_right_top_long_left_key,
        R.string.pref_shortcut_edge_right_top_long_left_default),
    EDGE_SWIPE_LEFT_FROM_RIGHT_BOTTOM(
        GESTURE_EDGE_SWIPE_LEFT_FROM_RIGHT_BOTTOM,
        SINGLE_FINGER,
        R.string.pref_shortcut_edge_right_bottom_left_key,
        R.string.pref_shortcut_edge_right_bottom_left_default),
    EDGE_LONG_SWIPE_LEFT_FROM_RIGHT_BOTTOM(
        GESTURE_EDGE_LONG_SWIPE_LEFT_FROM_RIGHT_BOTTOM,
        SINGLE_FINGER,
        R.string.pref_shortcut_edge_right_bottom_long_left_key,
        R.string.pref_shortcut_edge_right_bottom_long_left_default),
    EDGE_SWIPE_UP_ALONG_LEFT(
        GESTURE_EDGE_SWIPE_UP_ALONG_LEFT,
        SINGLE_FINGER,
        R.string.pref_shortcut_edge_along_left_up_key,
        R.string.pref_shortcut_edge_along_left_up_default),
    EDGE_SWIPE_DOWN_ALONG_LEFT(
        GESTURE_EDGE_SWIPE_DOWN_ALONG_LEFT,
        SINGLE_FINGER,
        R.string.pref_shortcut_edge_along_left_down_key,
        R.string.pref_shortcut_edge_along_left_down_default),
    EDGE_SWIPE_UP_ALONG_RIGHT(
        GESTURE_EDGE_SWIPE_UP_ALONG_RIGHT,
        SINGLE_FINGER,
        R.string.pref_shortcut_edge_along_right_up_key,
        R.string.pref_shortcut_edge_along_right_up_default),
    EDGE_SWIPE_DOWN_ALONG_RIGHT(
        GESTURE_EDGE_SWIPE_DOWN_ALONG_RIGHT,
        SINGLE_FINGER,
        R.string.pref_shortcut_edge_along_right_down_key,
        R.string.pref_shortcut_edge_along_right_down_default),
    EDGE_SWIPE_LEFT_ALONG_TOP(
        GESTURE_EDGE_SWIPE_LEFT_ALONG_TOP,
        SINGLE_FINGER,
        R.string.pref_shortcut_edge_along_top_left_key,
        R.string.pref_shortcut_edge_along_top_left_default),
    EDGE_SWIPE_RIGHT_ALONG_TOP(
        GESTURE_EDGE_SWIPE_RIGHT_ALONG_TOP,
        SINGLE_FINGER,
        R.string.pref_shortcut_edge_along_top_right_key,
        R.string.pref_shortcut_edge_along_top_right_default),
    EDGE_SWIPE_LEFT_ALONG_BOTTOM(
        GESTURE_EDGE_SWIPE_LEFT_ALONG_BOTTOM,
        SINGLE_FINGER,
        R.string.pref_shortcut_edge_along_bottom_left_key,
        R.string.pref_shortcut_edge_along_bottom_left_default),
    EDGE_SWIPE_RIGHT_ALONG_BOTTOM(
        GESTURE_EDGE_SWIPE_RIGHT_ALONG_BOTTOM,
        SINGLE_FINGER,
        R.string.pref_shortcut_edge_along_bottom_right_key,
        R.string.pref_shortcut_edge_along_bottom_right_default),
    // Only recognized when SandFly detects gestures itself.
    CORNER_TOP_LEFT_TAP(
        GESTURE_CORNER_TOP_LEFT_TAP,
        SINGLE_FINGER,
        R.string.pref_shortcut_corner_top_left_tap_key,
        R.string.pref_shortcut_corner_top_left_tap_default),
    CORNER_TOP_LEFT_DOUBLE_TAP(
        GESTURE_CORNER_TOP_LEFT_DOUBLE_TAP,
        SINGLE_FINGER,
        R.string.pref_shortcut_corner_top_left_double_tap_key,
        R.string.pref_shortcut_corner_top_left_double_tap_default),
    CORNER_TOP_LEFT_TRIPLE_TAP(
        GESTURE_CORNER_TOP_LEFT_TRIPLE_TAP,
        SINGLE_FINGER,
        R.string.pref_shortcut_corner_top_left_triple_tap_key,
        R.string.pref_shortcut_corner_top_left_triple_tap_default),
    CORNER_TOP_LEFT_DOUBLE_TAP_AND_HOLD(
        GESTURE_CORNER_TOP_LEFT_DOUBLE_TAP_AND_HOLD,
        SINGLE_FINGER,
        R.string.pref_shortcut_corner_top_left_double_tap_hold_key,
        R.string.pref_shortcut_corner_top_left_double_tap_hold_default),
    CORNER_TOP_LEFT_TRIPLE_TAP_AND_HOLD(
        GESTURE_CORNER_TOP_LEFT_TRIPLE_TAP_AND_HOLD,
        SINGLE_FINGER,
        R.string.pref_shortcut_corner_top_left_triple_tap_hold_key,
        R.string.pref_shortcut_corner_top_left_triple_tap_hold_default),
    CORNER_TOP_RIGHT_TAP(
        GESTURE_CORNER_TOP_RIGHT_TAP,
        SINGLE_FINGER,
        R.string.pref_shortcut_corner_top_right_tap_key,
        R.string.pref_shortcut_corner_top_right_tap_default),
    CORNER_TOP_RIGHT_DOUBLE_TAP(
        GESTURE_CORNER_TOP_RIGHT_DOUBLE_TAP,
        SINGLE_FINGER,
        R.string.pref_shortcut_corner_top_right_double_tap_key,
        R.string.pref_shortcut_corner_top_right_double_tap_default),
    CORNER_TOP_RIGHT_TRIPLE_TAP(
        GESTURE_CORNER_TOP_RIGHT_TRIPLE_TAP,
        SINGLE_FINGER,
        R.string.pref_shortcut_corner_top_right_triple_tap_key,
        R.string.pref_shortcut_corner_top_right_triple_tap_default),
    CORNER_TOP_RIGHT_DOUBLE_TAP_AND_HOLD(
        GESTURE_CORNER_TOP_RIGHT_DOUBLE_TAP_AND_HOLD,
        SINGLE_FINGER,
        R.string.pref_shortcut_corner_top_right_double_tap_hold_key,
        R.string.pref_shortcut_corner_top_right_double_tap_hold_default),
    CORNER_TOP_RIGHT_TRIPLE_TAP_AND_HOLD(
        GESTURE_CORNER_TOP_RIGHT_TRIPLE_TAP_AND_HOLD,
        SINGLE_FINGER,
        R.string.pref_shortcut_corner_top_right_triple_tap_hold_key,
        R.string.pref_shortcut_corner_top_right_triple_tap_hold_default),
    CORNER_BOTTOM_LEFT_TAP(
        GESTURE_CORNER_BOTTOM_LEFT_TAP,
        SINGLE_FINGER,
        R.string.pref_shortcut_corner_bottom_left_tap_key,
        R.string.pref_shortcut_corner_bottom_left_tap_default),
    CORNER_BOTTOM_LEFT_DOUBLE_TAP(
        GESTURE_CORNER_BOTTOM_LEFT_DOUBLE_TAP,
        SINGLE_FINGER,
        R.string.pref_shortcut_corner_bottom_left_double_tap_key,
        R.string.pref_shortcut_corner_bottom_left_double_tap_default),
    CORNER_BOTTOM_LEFT_TRIPLE_TAP(
        GESTURE_CORNER_BOTTOM_LEFT_TRIPLE_TAP,
        SINGLE_FINGER,
        R.string.pref_shortcut_corner_bottom_left_triple_tap_key,
        R.string.pref_shortcut_corner_bottom_left_triple_tap_default),
    CORNER_BOTTOM_LEFT_DOUBLE_TAP_AND_HOLD(
        GESTURE_CORNER_BOTTOM_LEFT_DOUBLE_TAP_AND_HOLD,
        SINGLE_FINGER,
        R.string.pref_shortcut_corner_bottom_left_double_tap_hold_key,
        R.string.pref_shortcut_corner_bottom_left_double_tap_hold_default),
    CORNER_BOTTOM_LEFT_TRIPLE_TAP_AND_HOLD(
        GESTURE_CORNER_BOTTOM_LEFT_TRIPLE_TAP_AND_HOLD,
        SINGLE_FINGER,
        R.string.pref_shortcut_corner_bottom_left_triple_tap_hold_key,
        R.string.pref_shortcut_corner_bottom_left_triple_tap_hold_default),
    CORNER_BOTTOM_RIGHT_TAP(
        GESTURE_CORNER_BOTTOM_RIGHT_TAP,
        SINGLE_FINGER,
        R.string.pref_shortcut_corner_bottom_right_tap_key,
        R.string.pref_shortcut_corner_bottom_right_tap_default),
    CORNER_BOTTOM_RIGHT_DOUBLE_TAP(
        GESTURE_CORNER_BOTTOM_RIGHT_DOUBLE_TAP,
        SINGLE_FINGER,
        R.string.pref_shortcut_corner_bottom_right_double_tap_key,
        R.string.pref_shortcut_corner_bottom_right_double_tap_default),
    CORNER_BOTTOM_RIGHT_TRIPLE_TAP(
        GESTURE_CORNER_BOTTOM_RIGHT_TRIPLE_TAP,
        SINGLE_FINGER,
        R.string.pref_shortcut_corner_bottom_right_triple_tap_key,
        R.string.pref_shortcut_corner_bottom_right_triple_tap_default),
    CORNER_BOTTOM_RIGHT_DOUBLE_TAP_AND_HOLD(
        GESTURE_CORNER_BOTTOM_RIGHT_DOUBLE_TAP_AND_HOLD,
        SINGLE_FINGER,
        R.string.pref_shortcut_corner_bottom_right_double_tap_hold_key,
        R.string.pref_shortcut_corner_bottom_right_double_tap_hold_default),
    CORNER_BOTTOM_RIGHT_TRIPLE_TAP_AND_HOLD(
        GESTURE_CORNER_BOTTOM_RIGHT_TRIPLE_TAP_AND_HOLD,
        SINGLE_FINGER,
        R.string.pref_shortcut_corner_bottom_right_triple_tap_hold_key,
        R.string.pref_shortcut_corner_bottom_right_triple_tap_hold_default),
    // Taps, then a swipe. Only recognized when SandFly detects gestures itself.
    TWO_FINGER_SINGLE_TAP_SWIPE_UP(
        GestureManifold.GESTURE_2_FINGER_SINGLE_TAP_SWIPE_UP,
        MULTI_FINGER,
        R.string.pref_shortcut_2finger_1tap_swipe_up_key,
        R.string.pref_shortcut_2finger_1tap_swipe_up_default),
    TWO_FINGER_SINGLE_TAP_SWIPE_DOWN(
        GestureManifold.GESTURE_2_FINGER_SINGLE_TAP_SWIPE_DOWN,
        MULTI_FINGER,
        R.string.pref_shortcut_2finger_1tap_swipe_down_key,
        R.string.pref_shortcut_2finger_1tap_swipe_down_default),
    TWO_FINGER_SINGLE_TAP_SWIPE_LEFT(
        GestureManifold.GESTURE_2_FINGER_SINGLE_TAP_SWIPE_LEFT,
        MULTI_FINGER,
        R.string.pref_shortcut_2finger_1tap_swipe_left_key,
        R.string.pref_shortcut_2finger_1tap_swipe_left_default),
    TWO_FINGER_SINGLE_TAP_SWIPE_RIGHT(
        GestureManifold.GESTURE_2_FINGER_SINGLE_TAP_SWIPE_RIGHT,
        MULTI_FINGER,
        R.string.pref_shortcut_2finger_1tap_swipe_right_key,
        R.string.pref_shortcut_2finger_1tap_swipe_right_default),
    TWO_FINGER_DOUBLE_TAP_SWIPE_UP(
        GestureManifold.GESTURE_2_FINGER_DOUBLE_TAP_SWIPE_UP,
        MULTI_FINGER,
        R.string.pref_shortcut_2finger_2tap_swipe_up_key,
        R.string.pref_shortcut_2finger_2tap_swipe_up_default),
    TWO_FINGER_DOUBLE_TAP_SWIPE_DOWN(
        GestureManifold.GESTURE_2_FINGER_DOUBLE_TAP_SWIPE_DOWN,
        MULTI_FINGER,
        R.string.pref_shortcut_2finger_2tap_swipe_down_key,
        R.string.pref_shortcut_2finger_2tap_swipe_down_default),
    TWO_FINGER_DOUBLE_TAP_SWIPE_LEFT(
        GestureManifold.GESTURE_2_FINGER_DOUBLE_TAP_SWIPE_LEFT,
        MULTI_FINGER,
        R.string.pref_shortcut_2finger_2tap_swipe_left_key,
        R.string.pref_shortcut_2finger_2tap_swipe_left_default),
    TWO_FINGER_DOUBLE_TAP_SWIPE_RIGHT(
        GestureManifold.GESTURE_2_FINGER_DOUBLE_TAP_SWIPE_RIGHT,
        MULTI_FINGER,
        R.string.pref_shortcut_2finger_2tap_swipe_right_key,
        R.string.pref_shortcut_2finger_2tap_swipe_right_default),
    TWO_FINGER_TRIPLE_TAP_SWIPE_UP(
        GestureManifold.GESTURE_2_FINGER_TRIPLE_TAP_SWIPE_UP,
        MULTI_FINGER,
        R.string.pref_shortcut_2finger_3tap_swipe_up_key,
        R.string.pref_shortcut_2finger_3tap_swipe_up_default),
    TWO_FINGER_TRIPLE_TAP_SWIPE_DOWN(
        GestureManifold.GESTURE_2_FINGER_TRIPLE_TAP_SWIPE_DOWN,
        MULTI_FINGER,
        R.string.pref_shortcut_2finger_3tap_swipe_down_key,
        R.string.pref_shortcut_2finger_3tap_swipe_down_default),
    TWO_FINGER_TRIPLE_TAP_SWIPE_LEFT(
        GestureManifold.GESTURE_2_FINGER_TRIPLE_TAP_SWIPE_LEFT,
        MULTI_FINGER,
        R.string.pref_shortcut_2finger_3tap_swipe_left_key,
        R.string.pref_shortcut_2finger_3tap_swipe_left_default),
    TWO_FINGER_TRIPLE_TAP_SWIPE_RIGHT(
        GestureManifold.GESTURE_2_FINGER_TRIPLE_TAP_SWIPE_RIGHT,
        MULTI_FINGER,
        R.string.pref_shortcut_2finger_3tap_swipe_right_key,
        R.string.pref_shortcut_2finger_3tap_swipe_right_default),
    THREE_FINGER_SINGLE_TAP_SWIPE_UP(
        GestureManifold.GESTURE_3_FINGER_SINGLE_TAP_SWIPE_UP,
        MULTI_FINGER,
        R.string.pref_shortcut_3finger_1tap_swipe_up_key,
        R.string.pref_shortcut_3finger_1tap_swipe_up_default),
    THREE_FINGER_SINGLE_TAP_SWIPE_DOWN(
        GestureManifold.GESTURE_3_FINGER_SINGLE_TAP_SWIPE_DOWN,
        MULTI_FINGER,
        R.string.pref_shortcut_3finger_1tap_swipe_down_key,
        R.string.pref_shortcut_3finger_1tap_swipe_down_default),
    THREE_FINGER_SINGLE_TAP_SWIPE_LEFT(
        GestureManifold.GESTURE_3_FINGER_SINGLE_TAP_SWIPE_LEFT,
        MULTI_FINGER,
        R.string.pref_shortcut_3finger_1tap_swipe_left_key,
        R.string.pref_shortcut_3finger_1tap_swipe_left_default),
    THREE_FINGER_SINGLE_TAP_SWIPE_RIGHT(
        GestureManifold.GESTURE_3_FINGER_SINGLE_TAP_SWIPE_RIGHT,
        MULTI_FINGER,
        R.string.pref_shortcut_3finger_1tap_swipe_right_key,
        R.string.pref_shortcut_3finger_1tap_swipe_right_default),
    THREE_FINGER_DOUBLE_TAP_SWIPE_UP(
        GestureManifold.GESTURE_3_FINGER_DOUBLE_TAP_SWIPE_UP,
        MULTI_FINGER,
        R.string.pref_shortcut_3finger_2tap_swipe_up_key,
        R.string.pref_shortcut_3finger_2tap_swipe_up_default),
    THREE_FINGER_DOUBLE_TAP_SWIPE_DOWN(
        GestureManifold.GESTURE_3_FINGER_DOUBLE_TAP_SWIPE_DOWN,
        MULTI_FINGER,
        R.string.pref_shortcut_3finger_2tap_swipe_down_key,
        R.string.pref_shortcut_3finger_2tap_swipe_down_default),
    THREE_FINGER_DOUBLE_TAP_SWIPE_LEFT(
        GestureManifold.GESTURE_3_FINGER_DOUBLE_TAP_SWIPE_LEFT,
        MULTI_FINGER,
        R.string.pref_shortcut_3finger_2tap_swipe_left_key,
        R.string.pref_shortcut_3finger_2tap_swipe_left_default),
    THREE_FINGER_DOUBLE_TAP_SWIPE_RIGHT(
        GestureManifold.GESTURE_3_FINGER_DOUBLE_TAP_SWIPE_RIGHT,
        MULTI_FINGER,
        R.string.pref_shortcut_3finger_2tap_swipe_right_key,
        R.string.pref_shortcut_3finger_2tap_swipe_right_default),
    THREE_FINGER_TRIPLE_TAP_SWIPE_UP(
        GestureManifold.GESTURE_3_FINGER_TRIPLE_TAP_SWIPE_UP,
        MULTI_FINGER,
        R.string.pref_shortcut_3finger_3tap_swipe_up_key,
        R.string.pref_shortcut_3finger_3tap_swipe_up_default),
    THREE_FINGER_TRIPLE_TAP_SWIPE_DOWN(
        GestureManifold.GESTURE_3_FINGER_TRIPLE_TAP_SWIPE_DOWN,
        MULTI_FINGER,
        R.string.pref_shortcut_3finger_3tap_swipe_down_key,
        R.string.pref_shortcut_3finger_3tap_swipe_down_default),
    THREE_FINGER_TRIPLE_TAP_SWIPE_LEFT(
        GestureManifold.GESTURE_3_FINGER_TRIPLE_TAP_SWIPE_LEFT,
        MULTI_FINGER,
        R.string.pref_shortcut_3finger_3tap_swipe_left_key,
        R.string.pref_shortcut_3finger_3tap_swipe_left_default),
    THREE_FINGER_TRIPLE_TAP_SWIPE_RIGHT(
        GestureManifold.GESTURE_3_FINGER_TRIPLE_TAP_SWIPE_RIGHT,
        MULTI_FINGER,
        R.string.pref_shortcut_3finger_3tap_swipe_right_key,
        R.string.pref_shortcut_3finger_3tap_swipe_right_default),
    FOUR_FINGER_SINGLE_TAP_SWIPE_UP(
        GestureManifold.GESTURE_4_FINGER_SINGLE_TAP_SWIPE_UP,
        MULTI_FINGER,
        R.string.pref_shortcut_4finger_1tap_swipe_up_key,
        R.string.pref_shortcut_4finger_1tap_swipe_up_default),
    FOUR_FINGER_SINGLE_TAP_SWIPE_DOWN(
        GestureManifold.GESTURE_4_FINGER_SINGLE_TAP_SWIPE_DOWN,
        MULTI_FINGER,
        R.string.pref_shortcut_4finger_1tap_swipe_down_key,
        R.string.pref_shortcut_4finger_1tap_swipe_down_default),
    FOUR_FINGER_SINGLE_TAP_SWIPE_LEFT(
        GestureManifold.GESTURE_4_FINGER_SINGLE_TAP_SWIPE_LEFT,
        MULTI_FINGER,
        R.string.pref_shortcut_4finger_1tap_swipe_left_key,
        R.string.pref_shortcut_4finger_1tap_swipe_left_default),
    FOUR_FINGER_SINGLE_TAP_SWIPE_RIGHT(
        GestureManifold.GESTURE_4_FINGER_SINGLE_TAP_SWIPE_RIGHT,
        MULTI_FINGER,
        R.string.pref_shortcut_4finger_1tap_swipe_right_key,
        R.string.pref_shortcut_4finger_1tap_swipe_right_default),
    FOUR_FINGER_DOUBLE_TAP_SWIPE_UP(
        GestureManifold.GESTURE_4_FINGER_DOUBLE_TAP_SWIPE_UP,
        MULTI_FINGER,
        R.string.pref_shortcut_4finger_2tap_swipe_up_key,
        R.string.pref_shortcut_4finger_2tap_swipe_up_default),
    FOUR_FINGER_DOUBLE_TAP_SWIPE_DOWN(
        GestureManifold.GESTURE_4_FINGER_DOUBLE_TAP_SWIPE_DOWN,
        MULTI_FINGER,
        R.string.pref_shortcut_4finger_2tap_swipe_down_key,
        R.string.pref_shortcut_4finger_2tap_swipe_down_default),
    FOUR_FINGER_DOUBLE_TAP_SWIPE_LEFT(
        GestureManifold.GESTURE_4_FINGER_DOUBLE_TAP_SWIPE_LEFT,
        MULTI_FINGER,
        R.string.pref_shortcut_4finger_2tap_swipe_left_key,
        R.string.pref_shortcut_4finger_2tap_swipe_left_default),
    FOUR_FINGER_DOUBLE_TAP_SWIPE_RIGHT(
        GestureManifold.GESTURE_4_FINGER_DOUBLE_TAP_SWIPE_RIGHT,
        MULTI_FINGER,
        R.string.pref_shortcut_4finger_2tap_swipe_right_key,
        R.string.pref_shortcut_4finger_2tap_swipe_right_default),
    FOUR_FINGER_TRIPLE_TAP_SWIPE_UP(
        GestureManifold.GESTURE_4_FINGER_TRIPLE_TAP_SWIPE_UP,
        MULTI_FINGER,
        R.string.pref_shortcut_4finger_3tap_swipe_up_key,
        R.string.pref_shortcut_4finger_3tap_swipe_up_default),
    FOUR_FINGER_TRIPLE_TAP_SWIPE_DOWN(
        GestureManifold.GESTURE_4_FINGER_TRIPLE_TAP_SWIPE_DOWN,
        MULTI_FINGER,
        R.string.pref_shortcut_4finger_3tap_swipe_down_key,
        R.string.pref_shortcut_4finger_3tap_swipe_down_default),
    FOUR_FINGER_TRIPLE_TAP_SWIPE_LEFT(
        GestureManifold.GESTURE_4_FINGER_TRIPLE_TAP_SWIPE_LEFT,
        MULTI_FINGER,
        R.string.pref_shortcut_4finger_3tap_swipe_left_key,
        R.string.pref_shortcut_4finger_3tap_swipe_left_default),
    FOUR_FINGER_TRIPLE_TAP_SWIPE_RIGHT(
        GestureManifold.GESTURE_4_FINGER_TRIPLE_TAP_SWIPE_RIGHT,
        MULTI_FINGER,
        R.string.pref_shortcut_4finger_3tap_swipe_right_key,
        R.string.pref_shortcut_4finger_3tap_swipe_right_default),
    TWO_FINGER_SINGLE_TAP_ONE_FINGER_SWIPE_UP(
        GestureManifold.GESTURE_2_FINGER_SINGLE_TAP_1_FINGER_SWIPE_UP,
        MULTI_FINGER,
        R.string.pref_shortcut_2finger_1tap_1finger_swipe_up_key,
        R.string.pref_shortcut_2finger_1tap_1finger_swipe_up_default),
    TWO_FINGER_SINGLE_TAP_ONE_FINGER_SWIPE_DOWN(
        GestureManifold.GESTURE_2_FINGER_SINGLE_TAP_1_FINGER_SWIPE_DOWN,
        MULTI_FINGER,
        R.string.pref_shortcut_2finger_1tap_1finger_swipe_down_key,
        R.string.pref_shortcut_2finger_1tap_1finger_swipe_down_default),
    TWO_FINGER_SINGLE_TAP_ONE_FINGER_SWIPE_LEFT(
        GestureManifold.GESTURE_2_FINGER_SINGLE_TAP_1_FINGER_SWIPE_LEFT,
        MULTI_FINGER,
        R.string.pref_shortcut_2finger_1tap_1finger_swipe_left_key,
        R.string.pref_shortcut_2finger_1tap_1finger_swipe_left_default),
    TWO_FINGER_SINGLE_TAP_ONE_FINGER_SWIPE_RIGHT(
        GestureManifold.GESTURE_2_FINGER_SINGLE_TAP_1_FINGER_SWIPE_RIGHT,
        MULTI_FINGER,
        R.string.pref_shortcut_2finger_1tap_1finger_swipe_right_key,
        R.string.pref_shortcut_2finger_1tap_1finger_swipe_right_default),
    TWO_FINGER_DOUBLE_TAP_ONE_FINGER_SWIPE_UP(
        GestureManifold.GESTURE_2_FINGER_DOUBLE_TAP_1_FINGER_SWIPE_UP,
        MULTI_FINGER,
        R.string.pref_shortcut_2finger_2tap_1finger_swipe_up_key,
        R.string.pref_shortcut_2finger_2tap_1finger_swipe_up_default),
    TWO_FINGER_DOUBLE_TAP_ONE_FINGER_SWIPE_DOWN(
        GestureManifold.GESTURE_2_FINGER_DOUBLE_TAP_1_FINGER_SWIPE_DOWN,
        MULTI_FINGER,
        R.string.pref_shortcut_2finger_2tap_1finger_swipe_down_key,
        R.string.pref_shortcut_2finger_2tap_1finger_swipe_down_default),
    TWO_FINGER_DOUBLE_TAP_ONE_FINGER_SWIPE_LEFT(
        GestureManifold.GESTURE_2_FINGER_DOUBLE_TAP_1_FINGER_SWIPE_LEFT,
        MULTI_FINGER,
        R.string.pref_shortcut_2finger_2tap_1finger_swipe_left_key,
        R.string.pref_shortcut_2finger_2tap_1finger_swipe_left_default),
    TWO_FINGER_DOUBLE_TAP_ONE_FINGER_SWIPE_RIGHT(
        GestureManifold.GESTURE_2_FINGER_DOUBLE_TAP_1_FINGER_SWIPE_RIGHT,
        MULTI_FINGER,
        R.string.pref_shortcut_2finger_2tap_1finger_swipe_right_key,
        R.string.pref_shortcut_2finger_2tap_1finger_swipe_right_default),
    TWO_FINGER_TRIPLE_TAP_ONE_FINGER_SWIPE_UP(
        GestureManifold.GESTURE_2_FINGER_TRIPLE_TAP_1_FINGER_SWIPE_UP,
        MULTI_FINGER,
        R.string.pref_shortcut_2finger_3tap_1finger_swipe_up_key,
        R.string.pref_shortcut_2finger_3tap_1finger_swipe_up_default),
    TWO_FINGER_TRIPLE_TAP_ONE_FINGER_SWIPE_DOWN(
        GestureManifold.GESTURE_2_FINGER_TRIPLE_TAP_1_FINGER_SWIPE_DOWN,
        MULTI_FINGER,
        R.string.pref_shortcut_2finger_3tap_1finger_swipe_down_key,
        R.string.pref_shortcut_2finger_3tap_1finger_swipe_down_default),
    TWO_FINGER_TRIPLE_TAP_ONE_FINGER_SWIPE_LEFT(
        GestureManifold.GESTURE_2_FINGER_TRIPLE_TAP_1_FINGER_SWIPE_LEFT,
        MULTI_FINGER,
        R.string.pref_shortcut_2finger_3tap_1finger_swipe_left_key,
        R.string.pref_shortcut_2finger_3tap_1finger_swipe_left_default),
    TWO_FINGER_TRIPLE_TAP_ONE_FINGER_SWIPE_RIGHT(
        GestureManifold.GESTURE_2_FINGER_TRIPLE_TAP_1_FINGER_SWIPE_RIGHT,
        MULTI_FINGER,
        R.string.pref_shortcut_2finger_3tap_1finger_swipe_right_key,
        R.string.pref_shortcut_2finger_3tap_1finger_swipe_right_default),
    // One-finger swipes in three directions.
    SWIPE_UP_AND_DOWN_AND_UP(
        GestureManifold.GESTURE_SWIPE_UP_AND_DOWN_AND_UP,
        SINGLE_FINGER,
        R.string.pref_shortcut_up_and_down_and_up_key,
        R.string.pref_shortcut_up_and_down_and_up_default),
    SWIPE_UP_AND_DOWN_AND_LEFT(
        GestureManifold.GESTURE_SWIPE_UP_AND_DOWN_AND_LEFT,
        SINGLE_FINGER,
        R.string.pref_shortcut_up_and_down_and_left_key,
        R.string.pref_shortcut_up_and_down_and_left_default),
    SWIPE_UP_AND_DOWN_AND_RIGHT(
        GestureManifold.GESTURE_SWIPE_UP_AND_DOWN_AND_RIGHT,
        SINGLE_FINGER,
        R.string.pref_shortcut_up_and_down_and_right_key,
        R.string.pref_shortcut_up_and_down_and_right_default),
    SWIPE_UP_AND_LEFT_AND_UP(
        GestureManifold.GESTURE_SWIPE_UP_AND_LEFT_AND_UP,
        SINGLE_FINGER,
        R.string.pref_shortcut_up_and_left_and_up_key,
        R.string.pref_shortcut_up_and_left_and_up_default),
    SWIPE_UP_AND_LEFT_AND_DOWN(
        GestureManifold.GESTURE_SWIPE_UP_AND_LEFT_AND_DOWN,
        SINGLE_FINGER,
        R.string.pref_shortcut_up_and_left_and_down_key,
        R.string.pref_shortcut_up_and_left_and_down_default),
    SWIPE_UP_AND_LEFT_AND_RIGHT(
        GestureManifold.GESTURE_SWIPE_UP_AND_LEFT_AND_RIGHT,
        SINGLE_FINGER,
        R.string.pref_shortcut_up_and_left_and_right_key,
        R.string.pref_shortcut_up_and_left_and_right_default),
    SWIPE_UP_AND_RIGHT_AND_UP(
        GestureManifold.GESTURE_SWIPE_UP_AND_RIGHT_AND_UP,
        SINGLE_FINGER,
        R.string.pref_shortcut_up_and_right_and_up_key,
        R.string.pref_shortcut_up_and_right_and_up_default),
    SWIPE_UP_AND_RIGHT_AND_DOWN(
        GestureManifold.GESTURE_SWIPE_UP_AND_RIGHT_AND_DOWN,
        SINGLE_FINGER,
        R.string.pref_shortcut_up_and_right_and_down_key,
        R.string.pref_shortcut_up_and_right_and_down_default),
    SWIPE_UP_AND_RIGHT_AND_LEFT(
        GestureManifold.GESTURE_SWIPE_UP_AND_RIGHT_AND_LEFT,
        SINGLE_FINGER,
        R.string.pref_shortcut_up_and_right_and_left_key,
        R.string.pref_shortcut_up_and_right_and_left_default),
    SWIPE_DOWN_AND_UP_AND_DOWN(
        GestureManifold.GESTURE_SWIPE_DOWN_AND_UP_AND_DOWN,
        SINGLE_FINGER,
        R.string.pref_shortcut_down_and_up_and_down_key,
        R.string.pref_shortcut_down_and_up_and_down_default),
    SWIPE_DOWN_AND_UP_AND_LEFT(
        GestureManifold.GESTURE_SWIPE_DOWN_AND_UP_AND_LEFT,
        SINGLE_FINGER,
        R.string.pref_shortcut_down_and_up_and_left_key,
        R.string.pref_shortcut_down_and_up_and_left_default),
    SWIPE_DOWN_AND_UP_AND_RIGHT(
        GestureManifold.GESTURE_SWIPE_DOWN_AND_UP_AND_RIGHT,
        SINGLE_FINGER,
        R.string.pref_shortcut_down_and_up_and_right_key,
        R.string.pref_shortcut_down_and_up_and_right_default),
    SWIPE_DOWN_AND_LEFT_AND_UP(
        GestureManifold.GESTURE_SWIPE_DOWN_AND_LEFT_AND_UP,
        SINGLE_FINGER,
        R.string.pref_shortcut_down_and_left_and_up_key,
        R.string.pref_shortcut_down_and_left_and_up_default),
    SWIPE_DOWN_AND_LEFT_AND_DOWN(
        GestureManifold.GESTURE_SWIPE_DOWN_AND_LEFT_AND_DOWN,
        SINGLE_FINGER,
        R.string.pref_shortcut_down_and_left_and_down_key,
        R.string.pref_shortcut_down_and_left_and_down_default),
    SWIPE_DOWN_AND_LEFT_AND_RIGHT(
        GestureManifold.GESTURE_SWIPE_DOWN_AND_LEFT_AND_RIGHT,
        SINGLE_FINGER,
        R.string.pref_shortcut_down_and_left_and_right_key,
        R.string.pref_shortcut_down_and_left_and_right_default),
    SWIPE_DOWN_AND_RIGHT_AND_UP(
        GestureManifold.GESTURE_SWIPE_DOWN_AND_RIGHT_AND_UP,
        SINGLE_FINGER,
        R.string.pref_shortcut_down_and_right_and_up_key,
        R.string.pref_shortcut_down_and_right_and_up_default),
    SWIPE_DOWN_AND_RIGHT_AND_DOWN(
        GestureManifold.GESTURE_SWIPE_DOWN_AND_RIGHT_AND_DOWN,
        SINGLE_FINGER,
        R.string.pref_shortcut_down_and_right_and_down_key,
        R.string.pref_shortcut_down_and_right_and_down_default),
    SWIPE_DOWN_AND_RIGHT_AND_LEFT(
        GestureManifold.GESTURE_SWIPE_DOWN_AND_RIGHT_AND_LEFT,
        SINGLE_FINGER,
        R.string.pref_shortcut_down_and_right_and_left_key,
        R.string.pref_shortcut_down_and_right_and_left_default),
    SWIPE_LEFT_AND_UP_AND_DOWN(
        GestureManifold.GESTURE_SWIPE_LEFT_AND_UP_AND_DOWN,
        SINGLE_FINGER,
        R.string.pref_shortcut_left_and_up_and_down_key,
        R.string.pref_shortcut_left_and_up_and_down_default),
    SWIPE_LEFT_AND_UP_AND_LEFT(
        GestureManifold.GESTURE_SWIPE_LEFT_AND_UP_AND_LEFT,
        SINGLE_FINGER,
        R.string.pref_shortcut_left_and_up_and_left_key,
        R.string.pref_shortcut_left_and_up_and_left_default),
    SWIPE_LEFT_AND_UP_AND_RIGHT(
        GestureManifold.GESTURE_SWIPE_LEFT_AND_UP_AND_RIGHT,
        SINGLE_FINGER,
        R.string.pref_shortcut_left_and_up_and_right_key,
        R.string.pref_shortcut_left_and_up_and_right_default),
    SWIPE_LEFT_AND_DOWN_AND_UP(
        GestureManifold.GESTURE_SWIPE_LEFT_AND_DOWN_AND_UP,
        SINGLE_FINGER,
        R.string.pref_shortcut_left_and_down_and_up_key,
        R.string.pref_shortcut_left_and_down_and_up_default),
    SWIPE_LEFT_AND_DOWN_AND_LEFT(
        GestureManifold.GESTURE_SWIPE_LEFT_AND_DOWN_AND_LEFT,
        SINGLE_FINGER,
        R.string.pref_shortcut_left_and_down_and_left_key,
        R.string.pref_shortcut_left_and_down_and_left_default),
    SWIPE_LEFT_AND_DOWN_AND_RIGHT(
        GestureManifold.GESTURE_SWIPE_LEFT_AND_DOWN_AND_RIGHT,
        SINGLE_FINGER,
        R.string.pref_shortcut_left_and_down_and_right_key,
        R.string.pref_shortcut_left_and_down_and_right_default),
    SWIPE_LEFT_AND_RIGHT_AND_UP(
        GestureManifold.GESTURE_SWIPE_LEFT_AND_RIGHT_AND_UP,
        SINGLE_FINGER,
        R.string.pref_shortcut_left_and_right_and_up_key,
        R.string.pref_shortcut_left_and_right_and_up_default),
    SWIPE_LEFT_AND_RIGHT_AND_DOWN(
        GestureManifold.GESTURE_SWIPE_LEFT_AND_RIGHT_AND_DOWN,
        SINGLE_FINGER,
        R.string.pref_shortcut_left_and_right_and_down_key,
        R.string.pref_shortcut_left_and_right_and_down_default),
    SWIPE_LEFT_AND_RIGHT_AND_LEFT(
        GestureManifold.GESTURE_SWIPE_LEFT_AND_RIGHT_AND_LEFT,
        SINGLE_FINGER,
        R.string.pref_shortcut_left_and_right_and_left_key,
        R.string.pref_shortcut_left_and_right_and_left_default),
    SWIPE_RIGHT_AND_UP_AND_DOWN(
        GestureManifold.GESTURE_SWIPE_RIGHT_AND_UP_AND_DOWN,
        SINGLE_FINGER,
        R.string.pref_shortcut_right_and_up_and_down_key,
        R.string.pref_shortcut_right_and_up_and_down_default),
    SWIPE_RIGHT_AND_UP_AND_LEFT(
        GestureManifold.GESTURE_SWIPE_RIGHT_AND_UP_AND_LEFT,
        SINGLE_FINGER,
        R.string.pref_shortcut_right_and_up_and_left_key,
        R.string.pref_shortcut_right_and_up_and_left_default),
    SWIPE_RIGHT_AND_UP_AND_RIGHT(
        GestureManifold.GESTURE_SWIPE_RIGHT_AND_UP_AND_RIGHT,
        SINGLE_FINGER,
        R.string.pref_shortcut_right_and_up_and_right_key,
        R.string.pref_shortcut_right_and_up_and_right_default),
    SWIPE_RIGHT_AND_DOWN_AND_UP(
        GestureManifold.GESTURE_SWIPE_RIGHT_AND_DOWN_AND_UP,
        SINGLE_FINGER,
        R.string.pref_shortcut_right_and_down_and_up_key,
        R.string.pref_shortcut_right_and_down_and_up_default),
    SWIPE_RIGHT_AND_DOWN_AND_LEFT(
        GestureManifold.GESTURE_SWIPE_RIGHT_AND_DOWN_AND_LEFT,
        SINGLE_FINGER,
        R.string.pref_shortcut_right_and_down_and_left_key,
        R.string.pref_shortcut_right_and_down_and_left_default),
    SWIPE_RIGHT_AND_DOWN_AND_RIGHT(
        GestureManifold.GESTURE_SWIPE_RIGHT_AND_DOWN_AND_RIGHT,
        SINGLE_FINGER,
        R.string.pref_shortcut_right_and_down_and_right_key,
        R.string.pref_shortcut_right_and_down_and_right_default),
    SWIPE_RIGHT_AND_LEFT_AND_UP(
        GestureManifold.GESTURE_SWIPE_RIGHT_AND_LEFT_AND_UP,
        SINGLE_FINGER,
        R.string.pref_shortcut_right_and_left_and_up_key,
        R.string.pref_shortcut_right_and_left_and_up_default),
    SWIPE_RIGHT_AND_LEFT_AND_DOWN(
        GestureManifold.GESTURE_SWIPE_RIGHT_AND_LEFT_AND_DOWN,
        SINGLE_FINGER,
        R.string.pref_shortcut_right_and_left_and_down_key,
        R.string.pref_shortcut_right_and_left_and_down_default),
    SWIPE_RIGHT_AND_LEFT_AND_RIGHT(
        GestureManifold.GESTURE_SWIPE_RIGHT_AND_LEFT_AND_RIGHT,
        SINGLE_FINGER,
        R.string.pref_shortcut_right_and_left_and_right_key,
        R.string.pref_shortcut_right_and_left_and_right_default),
    // Two one-finger swipes with the finger lifted between them.
    SWIPE_UP_LIFT_SWIPE_UP(
        GestureManifold.GESTURE_SWIPE_UP_LIFT_SWIPE_UP,
        SINGLE_FINGER,
        R.string.pref_shortcut_up_lift_up_key,
        R.string.pref_shortcut_up_lift_up_default),
    SWIPE_UP_LIFT_SWIPE_DOWN(
        GestureManifold.GESTURE_SWIPE_UP_LIFT_SWIPE_DOWN,
        SINGLE_FINGER,
        R.string.pref_shortcut_up_lift_down_key,
        R.string.pref_shortcut_up_lift_down_default),
    SWIPE_UP_LIFT_SWIPE_LEFT(
        GestureManifold.GESTURE_SWIPE_UP_LIFT_SWIPE_LEFT,
        SINGLE_FINGER,
        R.string.pref_shortcut_up_lift_left_key,
        R.string.pref_shortcut_up_lift_left_default),
    SWIPE_UP_LIFT_SWIPE_RIGHT(
        GestureManifold.GESTURE_SWIPE_UP_LIFT_SWIPE_RIGHT,
        SINGLE_FINGER,
        R.string.pref_shortcut_up_lift_right_key,
        R.string.pref_shortcut_up_lift_right_default),
    SWIPE_DOWN_LIFT_SWIPE_UP(
        GestureManifold.GESTURE_SWIPE_DOWN_LIFT_SWIPE_UP,
        SINGLE_FINGER,
        R.string.pref_shortcut_down_lift_up_key,
        R.string.pref_shortcut_down_lift_up_default),
    SWIPE_DOWN_LIFT_SWIPE_DOWN(
        GestureManifold.GESTURE_SWIPE_DOWN_LIFT_SWIPE_DOWN,
        SINGLE_FINGER,
        R.string.pref_shortcut_down_lift_down_key,
        R.string.pref_shortcut_down_lift_down_default),
    SWIPE_DOWN_LIFT_SWIPE_LEFT(
        GestureManifold.GESTURE_SWIPE_DOWN_LIFT_SWIPE_LEFT,
        SINGLE_FINGER,
        R.string.pref_shortcut_down_lift_left_key,
        R.string.pref_shortcut_down_lift_left_default),
    SWIPE_DOWN_LIFT_SWIPE_RIGHT(
        GestureManifold.GESTURE_SWIPE_DOWN_LIFT_SWIPE_RIGHT,
        SINGLE_FINGER,
        R.string.pref_shortcut_down_lift_right_key,
        R.string.pref_shortcut_down_lift_right_default),
    SWIPE_LEFT_LIFT_SWIPE_UP(
        GestureManifold.GESTURE_SWIPE_LEFT_LIFT_SWIPE_UP,
        SINGLE_FINGER,
        R.string.pref_shortcut_left_lift_up_key,
        R.string.pref_shortcut_left_lift_up_default),
    SWIPE_LEFT_LIFT_SWIPE_DOWN(
        GestureManifold.GESTURE_SWIPE_LEFT_LIFT_SWIPE_DOWN,
        SINGLE_FINGER,
        R.string.pref_shortcut_left_lift_down_key,
        R.string.pref_shortcut_left_lift_down_default),
    SWIPE_LEFT_LIFT_SWIPE_LEFT(
        GestureManifold.GESTURE_SWIPE_LEFT_LIFT_SWIPE_LEFT,
        SINGLE_FINGER,
        R.string.pref_shortcut_left_lift_left_key,
        R.string.pref_shortcut_left_lift_left_default),
    SWIPE_LEFT_LIFT_SWIPE_RIGHT(
        GestureManifold.GESTURE_SWIPE_LEFT_LIFT_SWIPE_RIGHT,
        SINGLE_FINGER,
        R.string.pref_shortcut_left_lift_right_key,
        R.string.pref_shortcut_left_lift_right_default),
    SWIPE_RIGHT_LIFT_SWIPE_UP(
        GestureManifold.GESTURE_SWIPE_RIGHT_LIFT_SWIPE_UP,
        SINGLE_FINGER,
        R.string.pref_shortcut_right_lift_up_key,
        R.string.pref_shortcut_right_lift_up_default),
    SWIPE_RIGHT_LIFT_SWIPE_DOWN(
        GestureManifold.GESTURE_SWIPE_RIGHT_LIFT_SWIPE_DOWN,
        SINGLE_FINGER,
        R.string.pref_shortcut_right_lift_down_key,
        R.string.pref_shortcut_right_lift_down_default),
    SWIPE_RIGHT_LIFT_SWIPE_LEFT(
        GestureManifold.GESTURE_SWIPE_RIGHT_LIFT_SWIPE_LEFT,
        SINGLE_FINGER,
        R.string.pref_shortcut_right_lift_left_key,
        R.string.pref_shortcut_right_lift_left_default),
    SWIPE_RIGHT_LIFT_SWIPE_RIGHT(
        GestureManifold.GESTURE_SWIPE_RIGHT_LIFT_SWIPE_RIGHT,
        SINGLE_FINGER,
        R.string.pref_shortcut_right_lift_right_key,
        R.string.pref_shortcut_right_lift_right_default),
    SWIPE_UP_LIFT_SWIPE_UP_AND_DOWN(
        GestureManifold.GESTURE_SWIPE_UP_LIFT_SWIPE_UP_AND_DOWN,
        SINGLE_FINGER,
        R.string.pref_shortcut_up_lift_up_and_down_key,
        R.string.pref_shortcut_up_lift_up_and_down_default),
    SWIPE_UP_LIFT_SWIPE_DOWN_AND_UP(
        GestureManifold.GESTURE_SWIPE_UP_LIFT_SWIPE_DOWN_AND_UP,
        SINGLE_FINGER,
        R.string.pref_shortcut_up_lift_down_and_up_key,
        R.string.pref_shortcut_up_lift_down_and_up_default),
    SWIPE_UP_LIFT_SWIPE_LEFT_AND_RIGHT(
        GestureManifold.GESTURE_SWIPE_UP_LIFT_SWIPE_LEFT_AND_RIGHT,
        SINGLE_FINGER,
        R.string.pref_shortcut_up_lift_left_and_right_key,
        R.string.pref_shortcut_up_lift_left_and_right_default),
    SWIPE_UP_LIFT_SWIPE_RIGHT_AND_LEFT(
        GestureManifold.GESTURE_SWIPE_UP_LIFT_SWIPE_RIGHT_AND_LEFT,
        SINGLE_FINGER,
        R.string.pref_shortcut_up_lift_right_and_left_key,
        R.string.pref_shortcut_up_lift_right_and_left_default),
    SWIPE_UP_LIFT_SWIPE_UP_AND_LEFT(
        GestureManifold.GESTURE_SWIPE_UP_LIFT_SWIPE_UP_AND_LEFT,
        SINGLE_FINGER,
        R.string.pref_shortcut_up_lift_up_and_left_key,
        R.string.pref_shortcut_up_lift_up_and_left_default),
    SWIPE_UP_LIFT_SWIPE_UP_AND_RIGHT(
        GestureManifold.GESTURE_SWIPE_UP_LIFT_SWIPE_UP_AND_RIGHT,
        SINGLE_FINGER,
        R.string.pref_shortcut_up_lift_up_and_right_key,
        R.string.pref_shortcut_up_lift_up_and_right_default),
    SWIPE_UP_LIFT_SWIPE_DOWN_AND_LEFT(
        GestureManifold.GESTURE_SWIPE_UP_LIFT_SWIPE_DOWN_AND_LEFT,
        SINGLE_FINGER,
        R.string.pref_shortcut_up_lift_down_and_left_key,
        R.string.pref_shortcut_up_lift_down_and_left_default),
    SWIPE_UP_LIFT_SWIPE_DOWN_AND_RIGHT(
        GestureManifold.GESTURE_SWIPE_UP_LIFT_SWIPE_DOWN_AND_RIGHT,
        SINGLE_FINGER,
        R.string.pref_shortcut_up_lift_down_and_right_key,
        R.string.pref_shortcut_up_lift_down_and_right_default),
    SWIPE_UP_LIFT_SWIPE_LEFT_AND_UP(
        GestureManifold.GESTURE_SWIPE_UP_LIFT_SWIPE_LEFT_AND_UP,
        SINGLE_FINGER,
        R.string.pref_shortcut_up_lift_left_and_up_key,
        R.string.pref_shortcut_up_lift_left_and_up_default),
    SWIPE_UP_LIFT_SWIPE_LEFT_AND_DOWN(
        GestureManifold.GESTURE_SWIPE_UP_LIFT_SWIPE_LEFT_AND_DOWN,
        SINGLE_FINGER,
        R.string.pref_shortcut_up_lift_left_and_down_key,
        R.string.pref_shortcut_up_lift_left_and_down_default),
    SWIPE_UP_LIFT_SWIPE_RIGHT_AND_UP(
        GestureManifold.GESTURE_SWIPE_UP_LIFT_SWIPE_RIGHT_AND_UP,
        SINGLE_FINGER,
        R.string.pref_shortcut_up_lift_right_and_up_key,
        R.string.pref_shortcut_up_lift_right_and_up_default),
    SWIPE_UP_LIFT_SWIPE_RIGHT_AND_DOWN(
        GestureManifold.GESTURE_SWIPE_UP_LIFT_SWIPE_RIGHT_AND_DOWN,
        SINGLE_FINGER,
        R.string.pref_shortcut_up_lift_right_and_down_key,
        R.string.pref_shortcut_up_lift_right_and_down_default),
    SWIPE_DOWN_LIFT_SWIPE_UP_AND_DOWN(
        GestureManifold.GESTURE_SWIPE_DOWN_LIFT_SWIPE_UP_AND_DOWN,
        SINGLE_FINGER,
        R.string.pref_shortcut_down_lift_up_and_down_key,
        R.string.pref_shortcut_down_lift_up_and_down_default),
    SWIPE_DOWN_LIFT_SWIPE_DOWN_AND_UP(
        GestureManifold.GESTURE_SWIPE_DOWN_LIFT_SWIPE_DOWN_AND_UP,
        SINGLE_FINGER,
        R.string.pref_shortcut_down_lift_down_and_up_key,
        R.string.pref_shortcut_down_lift_down_and_up_default),
    SWIPE_DOWN_LIFT_SWIPE_LEFT_AND_RIGHT(
        GestureManifold.GESTURE_SWIPE_DOWN_LIFT_SWIPE_LEFT_AND_RIGHT,
        SINGLE_FINGER,
        R.string.pref_shortcut_down_lift_left_and_right_key,
        R.string.pref_shortcut_down_lift_left_and_right_default),
    SWIPE_DOWN_LIFT_SWIPE_RIGHT_AND_LEFT(
        GestureManifold.GESTURE_SWIPE_DOWN_LIFT_SWIPE_RIGHT_AND_LEFT,
        SINGLE_FINGER,
        R.string.pref_shortcut_down_lift_right_and_left_key,
        R.string.pref_shortcut_down_lift_right_and_left_default),
    SWIPE_DOWN_LIFT_SWIPE_UP_AND_LEFT(
        GestureManifold.GESTURE_SWIPE_DOWN_LIFT_SWIPE_UP_AND_LEFT,
        SINGLE_FINGER,
        R.string.pref_shortcut_down_lift_up_and_left_key,
        R.string.pref_shortcut_down_lift_up_and_left_default),
    SWIPE_DOWN_LIFT_SWIPE_UP_AND_RIGHT(
        GestureManifold.GESTURE_SWIPE_DOWN_LIFT_SWIPE_UP_AND_RIGHT,
        SINGLE_FINGER,
        R.string.pref_shortcut_down_lift_up_and_right_key,
        R.string.pref_shortcut_down_lift_up_and_right_default),
    SWIPE_DOWN_LIFT_SWIPE_DOWN_AND_LEFT(
        GestureManifold.GESTURE_SWIPE_DOWN_LIFT_SWIPE_DOWN_AND_LEFT,
        SINGLE_FINGER,
        R.string.pref_shortcut_down_lift_down_and_left_key,
        R.string.pref_shortcut_down_lift_down_and_left_default),
    SWIPE_DOWN_LIFT_SWIPE_DOWN_AND_RIGHT(
        GestureManifold.GESTURE_SWIPE_DOWN_LIFT_SWIPE_DOWN_AND_RIGHT,
        SINGLE_FINGER,
        R.string.pref_shortcut_down_lift_down_and_right_key,
        R.string.pref_shortcut_down_lift_down_and_right_default),
    SWIPE_DOWN_LIFT_SWIPE_LEFT_AND_UP(
        GestureManifold.GESTURE_SWIPE_DOWN_LIFT_SWIPE_LEFT_AND_UP,
        SINGLE_FINGER,
        R.string.pref_shortcut_down_lift_left_and_up_key,
        R.string.pref_shortcut_down_lift_left_and_up_default),
    SWIPE_DOWN_LIFT_SWIPE_LEFT_AND_DOWN(
        GestureManifold.GESTURE_SWIPE_DOWN_LIFT_SWIPE_LEFT_AND_DOWN,
        SINGLE_FINGER,
        R.string.pref_shortcut_down_lift_left_and_down_key,
        R.string.pref_shortcut_down_lift_left_and_down_default),
    SWIPE_DOWN_LIFT_SWIPE_RIGHT_AND_UP(
        GestureManifold.GESTURE_SWIPE_DOWN_LIFT_SWIPE_RIGHT_AND_UP,
        SINGLE_FINGER,
        R.string.pref_shortcut_down_lift_right_and_up_key,
        R.string.pref_shortcut_down_lift_right_and_up_default),
    SWIPE_DOWN_LIFT_SWIPE_RIGHT_AND_DOWN(
        GestureManifold.GESTURE_SWIPE_DOWN_LIFT_SWIPE_RIGHT_AND_DOWN,
        SINGLE_FINGER,
        R.string.pref_shortcut_down_lift_right_and_down_key,
        R.string.pref_shortcut_down_lift_right_and_down_default),
    SWIPE_LEFT_LIFT_SWIPE_UP_AND_DOWN(
        GestureManifold.GESTURE_SWIPE_LEFT_LIFT_SWIPE_UP_AND_DOWN,
        SINGLE_FINGER,
        R.string.pref_shortcut_left_lift_up_and_down_key,
        R.string.pref_shortcut_left_lift_up_and_down_default),
    SWIPE_LEFT_LIFT_SWIPE_DOWN_AND_UP(
        GestureManifold.GESTURE_SWIPE_LEFT_LIFT_SWIPE_DOWN_AND_UP,
        SINGLE_FINGER,
        R.string.pref_shortcut_left_lift_down_and_up_key,
        R.string.pref_shortcut_left_lift_down_and_up_default),
    SWIPE_LEFT_LIFT_SWIPE_LEFT_AND_RIGHT(
        GestureManifold.GESTURE_SWIPE_LEFT_LIFT_SWIPE_LEFT_AND_RIGHT,
        SINGLE_FINGER,
        R.string.pref_shortcut_left_lift_left_and_right_key,
        R.string.pref_shortcut_left_lift_left_and_right_default),
    SWIPE_LEFT_LIFT_SWIPE_RIGHT_AND_LEFT(
        GestureManifold.GESTURE_SWIPE_LEFT_LIFT_SWIPE_RIGHT_AND_LEFT,
        SINGLE_FINGER,
        R.string.pref_shortcut_left_lift_right_and_left_key,
        R.string.pref_shortcut_left_lift_right_and_left_default),
    SWIPE_LEFT_LIFT_SWIPE_UP_AND_LEFT(
        GestureManifold.GESTURE_SWIPE_LEFT_LIFT_SWIPE_UP_AND_LEFT,
        SINGLE_FINGER,
        R.string.pref_shortcut_left_lift_up_and_left_key,
        R.string.pref_shortcut_left_lift_up_and_left_default),
    SWIPE_LEFT_LIFT_SWIPE_UP_AND_RIGHT(
        GestureManifold.GESTURE_SWIPE_LEFT_LIFT_SWIPE_UP_AND_RIGHT,
        SINGLE_FINGER,
        R.string.pref_shortcut_left_lift_up_and_right_key,
        R.string.pref_shortcut_left_lift_up_and_right_default),
    SWIPE_LEFT_LIFT_SWIPE_DOWN_AND_LEFT(
        GestureManifold.GESTURE_SWIPE_LEFT_LIFT_SWIPE_DOWN_AND_LEFT,
        SINGLE_FINGER,
        R.string.pref_shortcut_left_lift_down_and_left_key,
        R.string.pref_shortcut_left_lift_down_and_left_default),
    SWIPE_LEFT_LIFT_SWIPE_DOWN_AND_RIGHT(
        GestureManifold.GESTURE_SWIPE_LEFT_LIFT_SWIPE_DOWN_AND_RIGHT,
        SINGLE_FINGER,
        R.string.pref_shortcut_left_lift_down_and_right_key,
        R.string.pref_shortcut_left_lift_down_and_right_default),
    SWIPE_LEFT_LIFT_SWIPE_LEFT_AND_UP(
        GestureManifold.GESTURE_SWIPE_LEFT_LIFT_SWIPE_LEFT_AND_UP,
        SINGLE_FINGER,
        R.string.pref_shortcut_left_lift_left_and_up_key,
        R.string.pref_shortcut_left_lift_left_and_up_default),
    SWIPE_LEFT_LIFT_SWIPE_LEFT_AND_DOWN(
        GestureManifold.GESTURE_SWIPE_LEFT_LIFT_SWIPE_LEFT_AND_DOWN,
        SINGLE_FINGER,
        R.string.pref_shortcut_left_lift_left_and_down_key,
        R.string.pref_shortcut_left_lift_left_and_down_default),
    SWIPE_LEFT_LIFT_SWIPE_RIGHT_AND_UP(
        GestureManifold.GESTURE_SWIPE_LEFT_LIFT_SWIPE_RIGHT_AND_UP,
        SINGLE_FINGER,
        R.string.pref_shortcut_left_lift_right_and_up_key,
        R.string.pref_shortcut_left_lift_right_and_up_default),
    SWIPE_LEFT_LIFT_SWIPE_RIGHT_AND_DOWN(
        GestureManifold.GESTURE_SWIPE_LEFT_LIFT_SWIPE_RIGHT_AND_DOWN,
        SINGLE_FINGER,
        R.string.pref_shortcut_left_lift_right_and_down_key,
        R.string.pref_shortcut_left_lift_right_and_down_default),
    SWIPE_RIGHT_LIFT_SWIPE_UP_AND_DOWN(
        GestureManifold.GESTURE_SWIPE_RIGHT_LIFT_SWIPE_UP_AND_DOWN,
        SINGLE_FINGER,
        R.string.pref_shortcut_right_lift_up_and_down_key,
        R.string.pref_shortcut_right_lift_up_and_down_default),
    SWIPE_RIGHT_LIFT_SWIPE_DOWN_AND_UP(
        GestureManifold.GESTURE_SWIPE_RIGHT_LIFT_SWIPE_DOWN_AND_UP,
        SINGLE_FINGER,
        R.string.pref_shortcut_right_lift_down_and_up_key,
        R.string.pref_shortcut_right_lift_down_and_up_default),
    SWIPE_RIGHT_LIFT_SWIPE_LEFT_AND_RIGHT(
        GestureManifold.GESTURE_SWIPE_RIGHT_LIFT_SWIPE_LEFT_AND_RIGHT,
        SINGLE_FINGER,
        R.string.pref_shortcut_right_lift_left_and_right_key,
        R.string.pref_shortcut_right_lift_left_and_right_default),
    SWIPE_RIGHT_LIFT_SWIPE_RIGHT_AND_LEFT(
        GestureManifold.GESTURE_SWIPE_RIGHT_LIFT_SWIPE_RIGHT_AND_LEFT,
        SINGLE_FINGER,
        R.string.pref_shortcut_right_lift_right_and_left_key,
        R.string.pref_shortcut_right_lift_right_and_left_default),
    SWIPE_RIGHT_LIFT_SWIPE_UP_AND_LEFT(
        GestureManifold.GESTURE_SWIPE_RIGHT_LIFT_SWIPE_UP_AND_LEFT,
        SINGLE_FINGER,
        R.string.pref_shortcut_right_lift_up_and_left_key,
        R.string.pref_shortcut_right_lift_up_and_left_default),
    SWIPE_RIGHT_LIFT_SWIPE_UP_AND_RIGHT(
        GestureManifold.GESTURE_SWIPE_RIGHT_LIFT_SWIPE_UP_AND_RIGHT,
        SINGLE_FINGER,
        R.string.pref_shortcut_right_lift_up_and_right_key,
        R.string.pref_shortcut_right_lift_up_and_right_default),
    SWIPE_RIGHT_LIFT_SWIPE_DOWN_AND_LEFT(
        GestureManifold.GESTURE_SWIPE_RIGHT_LIFT_SWIPE_DOWN_AND_LEFT,
        SINGLE_FINGER,
        R.string.pref_shortcut_right_lift_down_and_left_key,
        R.string.pref_shortcut_right_lift_down_and_left_default),
    SWIPE_RIGHT_LIFT_SWIPE_DOWN_AND_RIGHT(
        GestureManifold.GESTURE_SWIPE_RIGHT_LIFT_SWIPE_DOWN_AND_RIGHT,
        SINGLE_FINGER,
        R.string.pref_shortcut_right_lift_down_and_right_key,
        R.string.pref_shortcut_right_lift_down_and_right_default),
    SWIPE_RIGHT_LIFT_SWIPE_LEFT_AND_UP(
        GestureManifold.GESTURE_SWIPE_RIGHT_LIFT_SWIPE_LEFT_AND_UP,
        SINGLE_FINGER,
        R.string.pref_shortcut_right_lift_left_and_up_key,
        R.string.pref_shortcut_right_lift_left_and_up_default),
    SWIPE_RIGHT_LIFT_SWIPE_LEFT_AND_DOWN(
        GestureManifold.GESTURE_SWIPE_RIGHT_LIFT_SWIPE_LEFT_AND_DOWN,
        SINGLE_FINGER,
        R.string.pref_shortcut_right_lift_left_and_down_key,
        R.string.pref_shortcut_right_lift_left_and_down_default),
    SWIPE_RIGHT_LIFT_SWIPE_RIGHT_AND_UP(
        GestureManifold.GESTURE_SWIPE_RIGHT_LIFT_SWIPE_RIGHT_AND_UP,
        SINGLE_FINGER,
        R.string.pref_shortcut_right_lift_right_and_up_key,
        R.string.pref_shortcut_right_lift_right_and_up_default),
    SWIPE_RIGHT_LIFT_SWIPE_RIGHT_AND_DOWN(
        GestureManifold.GESTURE_SWIPE_RIGHT_LIFT_SWIPE_RIGHT_AND_DOWN,
        SINGLE_FINGER,
        R.string.pref_shortcut_right_lift_right_and_down_key,
        R.string.pref_shortcut_right_lift_right_and_down_default),
    SWIPE_UP_AND_DOWN_LIFT_SWIPE_UP(
        GestureManifold.GESTURE_SWIPE_UP_AND_DOWN_LIFT_SWIPE_UP,
        SINGLE_FINGER,
        R.string.pref_shortcut_up_and_down_lift_up_key,
        R.string.pref_shortcut_up_and_down_lift_up_default),
    SWIPE_UP_AND_DOWN_LIFT_SWIPE_DOWN(
        GestureManifold.GESTURE_SWIPE_UP_AND_DOWN_LIFT_SWIPE_DOWN,
        SINGLE_FINGER,
        R.string.pref_shortcut_up_and_down_lift_down_key,
        R.string.pref_shortcut_up_and_down_lift_down_default),
    SWIPE_UP_AND_DOWN_LIFT_SWIPE_LEFT(
        GestureManifold.GESTURE_SWIPE_UP_AND_DOWN_LIFT_SWIPE_LEFT,
        SINGLE_FINGER,
        R.string.pref_shortcut_up_and_down_lift_left_key,
        R.string.pref_shortcut_up_and_down_lift_left_default),
    SWIPE_UP_AND_DOWN_LIFT_SWIPE_RIGHT(
        GestureManifold.GESTURE_SWIPE_UP_AND_DOWN_LIFT_SWIPE_RIGHT,
        SINGLE_FINGER,
        R.string.pref_shortcut_up_and_down_lift_right_key,
        R.string.pref_shortcut_up_and_down_lift_right_default),
    SWIPE_UP_AND_DOWN_LIFT_SWIPE_UP_AND_DOWN(
        GestureManifold.GESTURE_SWIPE_UP_AND_DOWN_LIFT_SWIPE_UP_AND_DOWN,
        SINGLE_FINGER,
        R.string.pref_shortcut_up_and_down_lift_up_and_down_key,
        R.string.pref_shortcut_up_and_down_lift_up_and_down_default),
    SWIPE_UP_AND_DOWN_LIFT_SWIPE_DOWN_AND_UP(
        GestureManifold.GESTURE_SWIPE_UP_AND_DOWN_LIFT_SWIPE_DOWN_AND_UP,
        SINGLE_FINGER,
        R.string.pref_shortcut_up_and_down_lift_down_and_up_key,
        R.string.pref_shortcut_up_and_down_lift_down_and_up_default),
    SWIPE_UP_AND_DOWN_LIFT_SWIPE_LEFT_AND_RIGHT(
        GestureManifold.GESTURE_SWIPE_UP_AND_DOWN_LIFT_SWIPE_LEFT_AND_RIGHT,
        SINGLE_FINGER,
        R.string.pref_shortcut_up_and_down_lift_left_and_right_key,
        R.string.pref_shortcut_up_and_down_lift_left_and_right_default),
    SWIPE_UP_AND_DOWN_LIFT_SWIPE_RIGHT_AND_LEFT(
        GestureManifold.GESTURE_SWIPE_UP_AND_DOWN_LIFT_SWIPE_RIGHT_AND_LEFT,
        SINGLE_FINGER,
        R.string.pref_shortcut_up_and_down_lift_right_and_left_key,
        R.string.pref_shortcut_up_and_down_lift_right_and_left_default),
    SWIPE_UP_AND_DOWN_LIFT_SWIPE_UP_AND_LEFT(
        GestureManifold.GESTURE_SWIPE_UP_AND_DOWN_LIFT_SWIPE_UP_AND_LEFT,
        SINGLE_FINGER,
        R.string.pref_shortcut_up_and_down_lift_up_and_left_key,
        R.string.pref_shortcut_up_and_down_lift_up_and_left_default),
    SWIPE_UP_AND_DOWN_LIFT_SWIPE_UP_AND_RIGHT(
        GestureManifold.GESTURE_SWIPE_UP_AND_DOWN_LIFT_SWIPE_UP_AND_RIGHT,
        SINGLE_FINGER,
        R.string.pref_shortcut_up_and_down_lift_up_and_right_key,
        R.string.pref_shortcut_up_and_down_lift_up_and_right_default),
    SWIPE_UP_AND_DOWN_LIFT_SWIPE_DOWN_AND_LEFT(
        GestureManifold.GESTURE_SWIPE_UP_AND_DOWN_LIFT_SWIPE_DOWN_AND_LEFT,
        SINGLE_FINGER,
        R.string.pref_shortcut_up_and_down_lift_down_and_left_key,
        R.string.pref_shortcut_up_and_down_lift_down_and_left_default),
    SWIPE_UP_AND_DOWN_LIFT_SWIPE_DOWN_AND_RIGHT(
        GestureManifold.GESTURE_SWIPE_UP_AND_DOWN_LIFT_SWIPE_DOWN_AND_RIGHT,
        SINGLE_FINGER,
        R.string.pref_shortcut_up_and_down_lift_down_and_right_key,
        R.string.pref_shortcut_up_and_down_lift_down_and_right_default),
    SWIPE_UP_AND_DOWN_LIFT_SWIPE_LEFT_AND_UP(
        GestureManifold.GESTURE_SWIPE_UP_AND_DOWN_LIFT_SWIPE_LEFT_AND_UP,
        SINGLE_FINGER,
        R.string.pref_shortcut_up_and_down_lift_left_and_up_key,
        R.string.pref_shortcut_up_and_down_lift_left_and_up_default),
    SWIPE_UP_AND_DOWN_LIFT_SWIPE_LEFT_AND_DOWN(
        GestureManifold.GESTURE_SWIPE_UP_AND_DOWN_LIFT_SWIPE_LEFT_AND_DOWN,
        SINGLE_FINGER,
        R.string.pref_shortcut_up_and_down_lift_left_and_down_key,
        R.string.pref_shortcut_up_and_down_lift_left_and_down_default),
    SWIPE_UP_AND_DOWN_LIFT_SWIPE_RIGHT_AND_UP(
        GestureManifold.GESTURE_SWIPE_UP_AND_DOWN_LIFT_SWIPE_RIGHT_AND_UP,
        SINGLE_FINGER,
        R.string.pref_shortcut_up_and_down_lift_right_and_up_key,
        R.string.pref_shortcut_up_and_down_lift_right_and_up_default),
    SWIPE_UP_AND_DOWN_LIFT_SWIPE_RIGHT_AND_DOWN(
        GestureManifold.GESTURE_SWIPE_UP_AND_DOWN_LIFT_SWIPE_RIGHT_AND_DOWN,
        SINGLE_FINGER,
        R.string.pref_shortcut_up_and_down_lift_right_and_down_key,
        R.string.pref_shortcut_up_and_down_lift_right_and_down_default),
    SWIPE_DOWN_AND_UP_LIFT_SWIPE_UP(
        GestureManifold.GESTURE_SWIPE_DOWN_AND_UP_LIFT_SWIPE_UP,
        SINGLE_FINGER,
        R.string.pref_shortcut_down_and_up_lift_up_key,
        R.string.pref_shortcut_down_and_up_lift_up_default),
    SWIPE_DOWN_AND_UP_LIFT_SWIPE_DOWN(
        GestureManifold.GESTURE_SWIPE_DOWN_AND_UP_LIFT_SWIPE_DOWN,
        SINGLE_FINGER,
        R.string.pref_shortcut_down_and_up_lift_down_key,
        R.string.pref_shortcut_down_and_up_lift_down_default),
    SWIPE_DOWN_AND_UP_LIFT_SWIPE_LEFT(
        GestureManifold.GESTURE_SWIPE_DOWN_AND_UP_LIFT_SWIPE_LEFT,
        SINGLE_FINGER,
        R.string.pref_shortcut_down_and_up_lift_left_key,
        R.string.pref_shortcut_down_and_up_lift_left_default),
    SWIPE_DOWN_AND_UP_LIFT_SWIPE_RIGHT(
        GestureManifold.GESTURE_SWIPE_DOWN_AND_UP_LIFT_SWIPE_RIGHT,
        SINGLE_FINGER,
        R.string.pref_shortcut_down_and_up_lift_right_key,
        R.string.pref_shortcut_down_and_up_lift_right_default),
    SWIPE_DOWN_AND_UP_LIFT_SWIPE_UP_AND_DOWN(
        GestureManifold.GESTURE_SWIPE_DOWN_AND_UP_LIFT_SWIPE_UP_AND_DOWN,
        SINGLE_FINGER,
        R.string.pref_shortcut_down_and_up_lift_up_and_down_key,
        R.string.pref_shortcut_down_and_up_lift_up_and_down_default),
    SWIPE_DOWN_AND_UP_LIFT_SWIPE_DOWN_AND_UP(
        GestureManifold.GESTURE_SWIPE_DOWN_AND_UP_LIFT_SWIPE_DOWN_AND_UP,
        SINGLE_FINGER,
        R.string.pref_shortcut_down_and_up_lift_down_and_up_key,
        R.string.pref_shortcut_down_and_up_lift_down_and_up_default),
    SWIPE_DOWN_AND_UP_LIFT_SWIPE_LEFT_AND_RIGHT(
        GestureManifold.GESTURE_SWIPE_DOWN_AND_UP_LIFT_SWIPE_LEFT_AND_RIGHT,
        SINGLE_FINGER,
        R.string.pref_shortcut_down_and_up_lift_left_and_right_key,
        R.string.pref_shortcut_down_and_up_lift_left_and_right_default),
    SWIPE_DOWN_AND_UP_LIFT_SWIPE_RIGHT_AND_LEFT(
        GestureManifold.GESTURE_SWIPE_DOWN_AND_UP_LIFT_SWIPE_RIGHT_AND_LEFT,
        SINGLE_FINGER,
        R.string.pref_shortcut_down_and_up_lift_right_and_left_key,
        R.string.pref_shortcut_down_and_up_lift_right_and_left_default),
    SWIPE_DOWN_AND_UP_LIFT_SWIPE_UP_AND_LEFT(
        GestureManifold.GESTURE_SWIPE_DOWN_AND_UP_LIFT_SWIPE_UP_AND_LEFT,
        SINGLE_FINGER,
        R.string.pref_shortcut_down_and_up_lift_up_and_left_key,
        R.string.pref_shortcut_down_and_up_lift_up_and_left_default),
    SWIPE_DOWN_AND_UP_LIFT_SWIPE_UP_AND_RIGHT(
        GestureManifold.GESTURE_SWIPE_DOWN_AND_UP_LIFT_SWIPE_UP_AND_RIGHT,
        SINGLE_FINGER,
        R.string.pref_shortcut_down_and_up_lift_up_and_right_key,
        R.string.pref_shortcut_down_and_up_lift_up_and_right_default),
    SWIPE_DOWN_AND_UP_LIFT_SWIPE_DOWN_AND_LEFT(
        GestureManifold.GESTURE_SWIPE_DOWN_AND_UP_LIFT_SWIPE_DOWN_AND_LEFT,
        SINGLE_FINGER,
        R.string.pref_shortcut_down_and_up_lift_down_and_left_key,
        R.string.pref_shortcut_down_and_up_lift_down_and_left_default),
    SWIPE_DOWN_AND_UP_LIFT_SWIPE_DOWN_AND_RIGHT(
        GestureManifold.GESTURE_SWIPE_DOWN_AND_UP_LIFT_SWIPE_DOWN_AND_RIGHT,
        SINGLE_FINGER,
        R.string.pref_shortcut_down_and_up_lift_down_and_right_key,
        R.string.pref_shortcut_down_and_up_lift_down_and_right_default),
    SWIPE_DOWN_AND_UP_LIFT_SWIPE_LEFT_AND_UP(
        GestureManifold.GESTURE_SWIPE_DOWN_AND_UP_LIFT_SWIPE_LEFT_AND_UP,
        SINGLE_FINGER,
        R.string.pref_shortcut_down_and_up_lift_left_and_up_key,
        R.string.pref_shortcut_down_and_up_lift_left_and_up_default),
    SWIPE_DOWN_AND_UP_LIFT_SWIPE_LEFT_AND_DOWN(
        GestureManifold.GESTURE_SWIPE_DOWN_AND_UP_LIFT_SWIPE_LEFT_AND_DOWN,
        SINGLE_FINGER,
        R.string.pref_shortcut_down_and_up_lift_left_and_down_key,
        R.string.pref_shortcut_down_and_up_lift_left_and_down_default),
    SWIPE_DOWN_AND_UP_LIFT_SWIPE_RIGHT_AND_UP(
        GestureManifold.GESTURE_SWIPE_DOWN_AND_UP_LIFT_SWIPE_RIGHT_AND_UP,
        SINGLE_FINGER,
        R.string.pref_shortcut_down_and_up_lift_right_and_up_key,
        R.string.pref_shortcut_down_and_up_lift_right_and_up_default),
    SWIPE_DOWN_AND_UP_LIFT_SWIPE_RIGHT_AND_DOWN(
        GestureManifold.GESTURE_SWIPE_DOWN_AND_UP_LIFT_SWIPE_RIGHT_AND_DOWN,
        SINGLE_FINGER,
        R.string.pref_shortcut_down_and_up_lift_right_and_down_key,
        R.string.pref_shortcut_down_and_up_lift_right_and_down_default),
    SWIPE_LEFT_AND_RIGHT_LIFT_SWIPE_UP(
        GestureManifold.GESTURE_SWIPE_LEFT_AND_RIGHT_LIFT_SWIPE_UP,
        SINGLE_FINGER,
        R.string.pref_shortcut_left_and_right_lift_up_key,
        R.string.pref_shortcut_left_and_right_lift_up_default),
    SWIPE_LEFT_AND_RIGHT_LIFT_SWIPE_DOWN(
        GestureManifold.GESTURE_SWIPE_LEFT_AND_RIGHT_LIFT_SWIPE_DOWN,
        SINGLE_FINGER,
        R.string.pref_shortcut_left_and_right_lift_down_key,
        R.string.pref_shortcut_left_and_right_lift_down_default),
    SWIPE_LEFT_AND_RIGHT_LIFT_SWIPE_LEFT(
        GestureManifold.GESTURE_SWIPE_LEFT_AND_RIGHT_LIFT_SWIPE_LEFT,
        SINGLE_FINGER,
        R.string.pref_shortcut_left_and_right_lift_left_key,
        R.string.pref_shortcut_left_and_right_lift_left_default),
    SWIPE_LEFT_AND_RIGHT_LIFT_SWIPE_RIGHT(
        GestureManifold.GESTURE_SWIPE_LEFT_AND_RIGHT_LIFT_SWIPE_RIGHT,
        SINGLE_FINGER,
        R.string.pref_shortcut_left_and_right_lift_right_key,
        R.string.pref_shortcut_left_and_right_lift_right_default),
    SWIPE_LEFT_AND_RIGHT_LIFT_SWIPE_UP_AND_DOWN(
        GestureManifold.GESTURE_SWIPE_LEFT_AND_RIGHT_LIFT_SWIPE_UP_AND_DOWN,
        SINGLE_FINGER,
        R.string.pref_shortcut_left_and_right_lift_up_and_down_key,
        R.string.pref_shortcut_left_and_right_lift_up_and_down_default),
    SWIPE_LEFT_AND_RIGHT_LIFT_SWIPE_DOWN_AND_UP(
        GestureManifold.GESTURE_SWIPE_LEFT_AND_RIGHT_LIFT_SWIPE_DOWN_AND_UP,
        SINGLE_FINGER,
        R.string.pref_shortcut_left_and_right_lift_down_and_up_key,
        R.string.pref_shortcut_left_and_right_lift_down_and_up_default),
    SWIPE_LEFT_AND_RIGHT_LIFT_SWIPE_LEFT_AND_RIGHT(
        GestureManifold.GESTURE_SWIPE_LEFT_AND_RIGHT_LIFT_SWIPE_LEFT_AND_RIGHT,
        SINGLE_FINGER,
        R.string.pref_shortcut_left_and_right_lift_left_and_right_key,
        R.string.pref_shortcut_left_and_right_lift_left_and_right_default),
    SWIPE_LEFT_AND_RIGHT_LIFT_SWIPE_RIGHT_AND_LEFT(
        GestureManifold.GESTURE_SWIPE_LEFT_AND_RIGHT_LIFT_SWIPE_RIGHT_AND_LEFT,
        SINGLE_FINGER,
        R.string.pref_shortcut_left_and_right_lift_right_and_left_key,
        R.string.pref_shortcut_left_and_right_lift_right_and_left_default),
    SWIPE_LEFT_AND_RIGHT_LIFT_SWIPE_UP_AND_LEFT(
        GestureManifold.GESTURE_SWIPE_LEFT_AND_RIGHT_LIFT_SWIPE_UP_AND_LEFT,
        SINGLE_FINGER,
        R.string.pref_shortcut_left_and_right_lift_up_and_left_key,
        R.string.pref_shortcut_left_and_right_lift_up_and_left_default),
    SWIPE_LEFT_AND_RIGHT_LIFT_SWIPE_UP_AND_RIGHT(
        GestureManifold.GESTURE_SWIPE_LEFT_AND_RIGHT_LIFT_SWIPE_UP_AND_RIGHT,
        SINGLE_FINGER,
        R.string.pref_shortcut_left_and_right_lift_up_and_right_key,
        R.string.pref_shortcut_left_and_right_lift_up_and_right_default),
    SWIPE_LEFT_AND_RIGHT_LIFT_SWIPE_DOWN_AND_LEFT(
        GestureManifold.GESTURE_SWIPE_LEFT_AND_RIGHT_LIFT_SWIPE_DOWN_AND_LEFT,
        SINGLE_FINGER,
        R.string.pref_shortcut_left_and_right_lift_down_and_left_key,
        R.string.pref_shortcut_left_and_right_lift_down_and_left_default),
    SWIPE_LEFT_AND_RIGHT_LIFT_SWIPE_DOWN_AND_RIGHT(
        GestureManifold.GESTURE_SWIPE_LEFT_AND_RIGHT_LIFT_SWIPE_DOWN_AND_RIGHT,
        SINGLE_FINGER,
        R.string.pref_shortcut_left_and_right_lift_down_and_right_key,
        R.string.pref_shortcut_left_and_right_lift_down_and_right_default),
    SWIPE_LEFT_AND_RIGHT_LIFT_SWIPE_LEFT_AND_UP(
        GestureManifold.GESTURE_SWIPE_LEFT_AND_RIGHT_LIFT_SWIPE_LEFT_AND_UP,
        SINGLE_FINGER,
        R.string.pref_shortcut_left_and_right_lift_left_and_up_key,
        R.string.pref_shortcut_left_and_right_lift_left_and_up_default),
    SWIPE_LEFT_AND_RIGHT_LIFT_SWIPE_LEFT_AND_DOWN(
        GestureManifold.GESTURE_SWIPE_LEFT_AND_RIGHT_LIFT_SWIPE_LEFT_AND_DOWN,
        SINGLE_FINGER,
        R.string.pref_shortcut_left_and_right_lift_left_and_down_key,
        R.string.pref_shortcut_left_and_right_lift_left_and_down_default),
    SWIPE_LEFT_AND_RIGHT_LIFT_SWIPE_RIGHT_AND_UP(
        GestureManifold.GESTURE_SWIPE_LEFT_AND_RIGHT_LIFT_SWIPE_RIGHT_AND_UP,
        SINGLE_FINGER,
        R.string.pref_shortcut_left_and_right_lift_right_and_up_key,
        R.string.pref_shortcut_left_and_right_lift_right_and_up_default),
    SWIPE_LEFT_AND_RIGHT_LIFT_SWIPE_RIGHT_AND_DOWN(
        GestureManifold.GESTURE_SWIPE_LEFT_AND_RIGHT_LIFT_SWIPE_RIGHT_AND_DOWN,
        SINGLE_FINGER,
        R.string.pref_shortcut_left_and_right_lift_right_and_down_key,
        R.string.pref_shortcut_left_and_right_lift_right_and_down_default),
    SWIPE_RIGHT_AND_LEFT_LIFT_SWIPE_UP(
        GestureManifold.GESTURE_SWIPE_RIGHT_AND_LEFT_LIFT_SWIPE_UP,
        SINGLE_FINGER,
        R.string.pref_shortcut_right_and_left_lift_up_key,
        R.string.pref_shortcut_right_and_left_lift_up_default),
    SWIPE_RIGHT_AND_LEFT_LIFT_SWIPE_DOWN(
        GestureManifold.GESTURE_SWIPE_RIGHT_AND_LEFT_LIFT_SWIPE_DOWN,
        SINGLE_FINGER,
        R.string.pref_shortcut_right_and_left_lift_down_key,
        R.string.pref_shortcut_right_and_left_lift_down_default),
    SWIPE_RIGHT_AND_LEFT_LIFT_SWIPE_LEFT(
        GestureManifold.GESTURE_SWIPE_RIGHT_AND_LEFT_LIFT_SWIPE_LEFT,
        SINGLE_FINGER,
        R.string.pref_shortcut_right_and_left_lift_left_key,
        R.string.pref_shortcut_right_and_left_lift_left_default),
    SWIPE_RIGHT_AND_LEFT_LIFT_SWIPE_RIGHT(
        GestureManifold.GESTURE_SWIPE_RIGHT_AND_LEFT_LIFT_SWIPE_RIGHT,
        SINGLE_FINGER,
        R.string.pref_shortcut_right_and_left_lift_right_key,
        R.string.pref_shortcut_right_and_left_lift_right_default),
    SWIPE_RIGHT_AND_LEFT_LIFT_SWIPE_UP_AND_DOWN(
        GestureManifold.GESTURE_SWIPE_RIGHT_AND_LEFT_LIFT_SWIPE_UP_AND_DOWN,
        SINGLE_FINGER,
        R.string.pref_shortcut_right_and_left_lift_up_and_down_key,
        R.string.pref_shortcut_right_and_left_lift_up_and_down_default),
    SWIPE_RIGHT_AND_LEFT_LIFT_SWIPE_DOWN_AND_UP(
        GestureManifold.GESTURE_SWIPE_RIGHT_AND_LEFT_LIFT_SWIPE_DOWN_AND_UP,
        SINGLE_FINGER,
        R.string.pref_shortcut_right_and_left_lift_down_and_up_key,
        R.string.pref_shortcut_right_and_left_lift_down_and_up_default),
    SWIPE_RIGHT_AND_LEFT_LIFT_SWIPE_LEFT_AND_RIGHT(
        GestureManifold.GESTURE_SWIPE_RIGHT_AND_LEFT_LIFT_SWIPE_LEFT_AND_RIGHT,
        SINGLE_FINGER,
        R.string.pref_shortcut_right_and_left_lift_left_and_right_key,
        R.string.pref_shortcut_right_and_left_lift_left_and_right_default),
    SWIPE_RIGHT_AND_LEFT_LIFT_SWIPE_RIGHT_AND_LEFT(
        GestureManifold.GESTURE_SWIPE_RIGHT_AND_LEFT_LIFT_SWIPE_RIGHT_AND_LEFT,
        SINGLE_FINGER,
        R.string.pref_shortcut_right_and_left_lift_right_and_left_key,
        R.string.pref_shortcut_right_and_left_lift_right_and_left_default),
    SWIPE_RIGHT_AND_LEFT_LIFT_SWIPE_UP_AND_LEFT(
        GestureManifold.GESTURE_SWIPE_RIGHT_AND_LEFT_LIFT_SWIPE_UP_AND_LEFT,
        SINGLE_FINGER,
        R.string.pref_shortcut_right_and_left_lift_up_and_left_key,
        R.string.pref_shortcut_right_and_left_lift_up_and_left_default),
    SWIPE_RIGHT_AND_LEFT_LIFT_SWIPE_UP_AND_RIGHT(
        GestureManifold.GESTURE_SWIPE_RIGHT_AND_LEFT_LIFT_SWIPE_UP_AND_RIGHT,
        SINGLE_FINGER,
        R.string.pref_shortcut_right_and_left_lift_up_and_right_key,
        R.string.pref_shortcut_right_and_left_lift_up_and_right_default),
    SWIPE_RIGHT_AND_LEFT_LIFT_SWIPE_DOWN_AND_LEFT(
        GestureManifold.GESTURE_SWIPE_RIGHT_AND_LEFT_LIFT_SWIPE_DOWN_AND_LEFT,
        SINGLE_FINGER,
        R.string.pref_shortcut_right_and_left_lift_down_and_left_key,
        R.string.pref_shortcut_right_and_left_lift_down_and_left_default),
    SWIPE_RIGHT_AND_LEFT_LIFT_SWIPE_DOWN_AND_RIGHT(
        GestureManifold.GESTURE_SWIPE_RIGHT_AND_LEFT_LIFT_SWIPE_DOWN_AND_RIGHT,
        SINGLE_FINGER,
        R.string.pref_shortcut_right_and_left_lift_down_and_right_key,
        R.string.pref_shortcut_right_and_left_lift_down_and_right_default),
    SWIPE_RIGHT_AND_LEFT_LIFT_SWIPE_LEFT_AND_UP(
        GestureManifold.GESTURE_SWIPE_RIGHT_AND_LEFT_LIFT_SWIPE_LEFT_AND_UP,
        SINGLE_FINGER,
        R.string.pref_shortcut_right_and_left_lift_left_and_up_key,
        R.string.pref_shortcut_right_and_left_lift_left_and_up_default),
    SWIPE_RIGHT_AND_LEFT_LIFT_SWIPE_LEFT_AND_DOWN(
        GestureManifold.GESTURE_SWIPE_RIGHT_AND_LEFT_LIFT_SWIPE_LEFT_AND_DOWN,
        SINGLE_FINGER,
        R.string.pref_shortcut_right_and_left_lift_left_and_down_key,
        R.string.pref_shortcut_right_and_left_lift_left_and_down_default),
    SWIPE_RIGHT_AND_LEFT_LIFT_SWIPE_RIGHT_AND_UP(
        GestureManifold.GESTURE_SWIPE_RIGHT_AND_LEFT_LIFT_SWIPE_RIGHT_AND_UP,
        SINGLE_FINGER,
        R.string.pref_shortcut_right_and_left_lift_right_and_up_key,
        R.string.pref_shortcut_right_and_left_lift_right_and_up_default),
    SWIPE_RIGHT_AND_LEFT_LIFT_SWIPE_RIGHT_AND_DOWN(
        GestureManifold.GESTURE_SWIPE_RIGHT_AND_LEFT_LIFT_SWIPE_RIGHT_AND_DOWN,
        SINGLE_FINGER,
        R.string.pref_shortcut_right_and_left_lift_right_and_down_key,
        R.string.pref_shortcut_right_and_left_lift_right_and_down_default),
    SWIPE_UP_AND_LEFT_LIFT_SWIPE_UP(
        GestureManifold.GESTURE_SWIPE_UP_AND_LEFT_LIFT_SWIPE_UP,
        SINGLE_FINGER,
        R.string.pref_shortcut_up_and_left_lift_up_key,
        R.string.pref_shortcut_up_and_left_lift_up_default),
    SWIPE_UP_AND_LEFT_LIFT_SWIPE_DOWN(
        GestureManifold.GESTURE_SWIPE_UP_AND_LEFT_LIFT_SWIPE_DOWN,
        SINGLE_FINGER,
        R.string.pref_shortcut_up_and_left_lift_down_key,
        R.string.pref_shortcut_up_and_left_lift_down_default),
    SWIPE_UP_AND_LEFT_LIFT_SWIPE_LEFT(
        GestureManifold.GESTURE_SWIPE_UP_AND_LEFT_LIFT_SWIPE_LEFT,
        SINGLE_FINGER,
        R.string.pref_shortcut_up_and_left_lift_left_key,
        R.string.pref_shortcut_up_and_left_lift_left_default),
    SWIPE_UP_AND_LEFT_LIFT_SWIPE_RIGHT(
        GestureManifold.GESTURE_SWIPE_UP_AND_LEFT_LIFT_SWIPE_RIGHT,
        SINGLE_FINGER,
        R.string.pref_shortcut_up_and_left_lift_right_key,
        R.string.pref_shortcut_up_and_left_lift_right_default),
    SWIPE_UP_AND_LEFT_LIFT_SWIPE_UP_AND_DOWN(
        GestureManifold.GESTURE_SWIPE_UP_AND_LEFT_LIFT_SWIPE_UP_AND_DOWN,
        SINGLE_FINGER,
        R.string.pref_shortcut_up_and_left_lift_up_and_down_key,
        R.string.pref_shortcut_up_and_left_lift_up_and_down_default),
    SWIPE_UP_AND_LEFT_LIFT_SWIPE_DOWN_AND_UP(
        GestureManifold.GESTURE_SWIPE_UP_AND_LEFT_LIFT_SWIPE_DOWN_AND_UP,
        SINGLE_FINGER,
        R.string.pref_shortcut_up_and_left_lift_down_and_up_key,
        R.string.pref_shortcut_up_and_left_lift_down_and_up_default),
    SWIPE_UP_AND_LEFT_LIFT_SWIPE_LEFT_AND_RIGHT(
        GestureManifold.GESTURE_SWIPE_UP_AND_LEFT_LIFT_SWIPE_LEFT_AND_RIGHT,
        SINGLE_FINGER,
        R.string.pref_shortcut_up_and_left_lift_left_and_right_key,
        R.string.pref_shortcut_up_and_left_lift_left_and_right_default),
    SWIPE_UP_AND_LEFT_LIFT_SWIPE_RIGHT_AND_LEFT(
        GestureManifold.GESTURE_SWIPE_UP_AND_LEFT_LIFT_SWIPE_RIGHT_AND_LEFT,
        SINGLE_FINGER,
        R.string.pref_shortcut_up_and_left_lift_right_and_left_key,
        R.string.pref_shortcut_up_and_left_lift_right_and_left_default),
    SWIPE_UP_AND_LEFT_LIFT_SWIPE_UP_AND_LEFT(
        GestureManifold.GESTURE_SWIPE_UP_AND_LEFT_LIFT_SWIPE_UP_AND_LEFT,
        SINGLE_FINGER,
        R.string.pref_shortcut_up_and_left_lift_up_and_left_key,
        R.string.pref_shortcut_up_and_left_lift_up_and_left_default),
    SWIPE_UP_AND_LEFT_LIFT_SWIPE_UP_AND_RIGHT(
        GestureManifold.GESTURE_SWIPE_UP_AND_LEFT_LIFT_SWIPE_UP_AND_RIGHT,
        SINGLE_FINGER,
        R.string.pref_shortcut_up_and_left_lift_up_and_right_key,
        R.string.pref_shortcut_up_and_left_lift_up_and_right_default),
    SWIPE_UP_AND_LEFT_LIFT_SWIPE_DOWN_AND_LEFT(
        GestureManifold.GESTURE_SWIPE_UP_AND_LEFT_LIFT_SWIPE_DOWN_AND_LEFT,
        SINGLE_FINGER,
        R.string.pref_shortcut_up_and_left_lift_down_and_left_key,
        R.string.pref_shortcut_up_and_left_lift_down_and_left_default),
    SWIPE_UP_AND_LEFT_LIFT_SWIPE_DOWN_AND_RIGHT(
        GestureManifold.GESTURE_SWIPE_UP_AND_LEFT_LIFT_SWIPE_DOWN_AND_RIGHT,
        SINGLE_FINGER,
        R.string.pref_shortcut_up_and_left_lift_down_and_right_key,
        R.string.pref_shortcut_up_and_left_lift_down_and_right_default),
    SWIPE_UP_AND_LEFT_LIFT_SWIPE_LEFT_AND_UP(
        GestureManifold.GESTURE_SWIPE_UP_AND_LEFT_LIFT_SWIPE_LEFT_AND_UP,
        SINGLE_FINGER,
        R.string.pref_shortcut_up_and_left_lift_left_and_up_key,
        R.string.pref_shortcut_up_and_left_lift_left_and_up_default),
    SWIPE_UP_AND_LEFT_LIFT_SWIPE_LEFT_AND_DOWN(
        GestureManifold.GESTURE_SWIPE_UP_AND_LEFT_LIFT_SWIPE_LEFT_AND_DOWN,
        SINGLE_FINGER,
        R.string.pref_shortcut_up_and_left_lift_left_and_down_key,
        R.string.pref_shortcut_up_and_left_lift_left_and_down_default),
    SWIPE_UP_AND_LEFT_LIFT_SWIPE_RIGHT_AND_UP(
        GestureManifold.GESTURE_SWIPE_UP_AND_LEFT_LIFT_SWIPE_RIGHT_AND_UP,
        SINGLE_FINGER,
        R.string.pref_shortcut_up_and_left_lift_right_and_up_key,
        R.string.pref_shortcut_up_and_left_lift_right_and_up_default),
    SWIPE_UP_AND_LEFT_LIFT_SWIPE_RIGHT_AND_DOWN(
        GestureManifold.GESTURE_SWIPE_UP_AND_LEFT_LIFT_SWIPE_RIGHT_AND_DOWN,
        SINGLE_FINGER,
        R.string.pref_shortcut_up_and_left_lift_right_and_down_key,
        R.string.pref_shortcut_up_and_left_lift_right_and_down_default),
    SWIPE_UP_AND_RIGHT_LIFT_SWIPE_UP(
        GestureManifold.GESTURE_SWIPE_UP_AND_RIGHT_LIFT_SWIPE_UP,
        SINGLE_FINGER,
        R.string.pref_shortcut_up_and_right_lift_up_key,
        R.string.pref_shortcut_up_and_right_lift_up_default),
    SWIPE_UP_AND_RIGHT_LIFT_SWIPE_DOWN(
        GestureManifold.GESTURE_SWIPE_UP_AND_RIGHT_LIFT_SWIPE_DOWN,
        SINGLE_FINGER,
        R.string.pref_shortcut_up_and_right_lift_down_key,
        R.string.pref_shortcut_up_and_right_lift_down_default),
    SWIPE_UP_AND_RIGHT_LIFT_SWIPE_LEFT(
        GestureManifold.GESTURE_SWIPE_UP_AND_RIGHT_LIFT_SWIPE_LEFT,
        SINGLE_FINGER,
        R.string.pref_shortcut_up_and_right_lift_left_key,
        R.string.pref_shortcut_up_and_right_lift_left_default),
    SWIPE_UP_AND_RIGHT_LIFT_SWIPE_RIGHT(
        GestureManifold.GESTURE_SWIPE_UP_AND_RIGHT_LIFT_SWIPE_RIGHT,
        SINGLE_FINGER,
        R.string.pref_shortcut_up_and_right_lift_right_key,
        R.string.pref_shortcut_up_and_right_lift_right_default),
    SWIPE_UP_AND_RIGHT_LIFT_SWIPE_UP_AND_DOWN(
        GestureManifold.GESTURE_SWIPE_UP_AND_RIGHT_LIFT_SWIPE_UP_AND_DOWN,
        SINGLE_FINGER,
        R.string.pref_shortcut_up_and_right_lift_up_and_down_key,
        R.string.pref_shortcut_up_and_right_lift_up_and_down_default),
    SWIPE_UP_AND_RIGHT_LIFT_SWIPE_DOWN_AND_UP(
        GestureManifold.GESTURE_SWIPE_UP_AND_RIGHT_LIFT_SWIPE_DOWN_AND_UP,
        SINGLE_FINGER,
        R.string.pref_shortcut_up_and_right_lift_down_and_up_key,
        R.string.pref_shortcut_up_and_right_lift_down_and_up_default),
    SWIPE_UP_AND_RIGHT_LIFT_SWIPE_LEFT_AND_RIGHT(
        GestureManifold.GESTURE_SWIPE_UP_AND_RIGHT_LIFT_SWIPE_LEFT_AND_RIGHT,
        SINGLE_FINGER,
        R.string.pref_shortcut_up_and_right_lift_left_and_right_key,
        R.string.pref_shortcut_up_and_right_lift_left_and_right_default),
    SWIPE_UP_AND_RIGHT_LIFT_SWIPE_RIGHT_AND_LEFT(
        GestureManifold.GESTURE_SWIPE_UP_AND_RIGHT_LIFT_SWIPE_RIGHT_AND_LEFT,
        SINGLE_FINGER,
        R.string.pref_shortcut_up_and_right_lift_right_and_left_key,
        R.string.pref_shortcut_up_and_right_lift_right_and_left_default),
    SWIPE_UP_AND_RIGHT_LIFT_SWIPE_UP_AND_LEFT(
        GestureManifold.GESTURE_SWIPE_UP_AND_RIGHT_LIFT_SWIPE_UP_AND_LEFT,
        SINGLE_FINGER,
        R.string.pref_shortcut_up_and_right_lift_up_and_left_key,
        R.string.pref_shortcut_up_and_right_lift_up_and_left_default),
    SWIPE_UP_AND_RIGHT_LIFT_SWIPE_UP_AND_RIGHT(
        GestureManifold.GESTURE_SWIPE_UP_AND_RIGHT_LIFT_SWIPE_UP_AND_RIGHT,
        SINGLE_FINGER,
        R.string.pref_shortcut_up_and_right_lift_up_and_right_key,
        R.string.pref_shortcut_up_and_right_lift_up_and_right_default),
    SWIPE_UP_AND_RIGHT_LIFT_SWIPE_DOWN_AND_LEFT(
        GestureManifold.GESTURE_SWIPE_UP_AND_RIGHT_LIFT_SWIPE_DOWN_AND_LEFT,
        SINGLE_FINGER,
        R.string.pref_shortcut_up_and_right_lift_down_and_left_key,
        R.string.pref_shortcut_up_and_right_lift_down_and_left_default),
    SWIPE_UP_AND_RIGHT_LIFT_SWIPE_DOWN_AND_RIGHT(
        GestureManifold.GESTURE_SWIPE_UP_AND_RIGHT_LIFT_SWIPE_DOWN_AND_RIGHT,
        SINGLE_FINGER,
        R.string.pref_shortcut_up_and_right_lift_down_and_right_key,
        R.string.pref_shortcut_up_and_right_lift_down_and_right_default),
    SWIPE_UP_AND_RIGHT_LIFT_SWIPE_LEFT_AND_UP(
        GestureManifold.GESTURE_SWIPE_UP_AND_RIGHT_LIFT_SWIPE_LEFT_AND_UP,
        SINGLE_FINGER,
        R.string.pref_shortcut_up_and_right_lift_left_and_up_key,
        R.string.pref_shortcut_up_and_right_lift_left_and_up_default),
    SWIPE_UP_AND_RIGHT_LIFT_SWIPE_LEFT_AND_DOWN(
        GestureManifold.GESTURE_SWIPE_UP_AND_RIGHT_LIFT_SWIPE_LEFT_AND_DOWN,
        SINGLE_FINGER,
        R.string.pref_shortcut_up_and_right_lift_left_and_down_key,
        R.string.pref_shortcut_up_and_right_lift_left_and_down_default),
    SWIPE_UP_AND_RIGHT_LIFT_SWIPE_RIGHT_AND_UP(
        GestureManifold.GESTURE_SWIPE_UP_AND_RIGHT_LIFT_SWIPE_RIGHT_AND_UP,
        SINGLE_FINGER,
        R.string.pref_shortcut_up_and_right_lift_right_and_up_key,
        R.string.pref_shortcut_up_and_right_lift_right_and_up_default),
    SWIPE_UP_AND_RIGHT_LIFT_SWIPE_RIGHT_AND_DOWN(
        GestureManifold.GESTURE_SWIPE_UP_AND_RIGHT_LIFT_SWIPE_RIGHT_AND_DOWN,
        SINGLE_FINGER,
        R.string.pref_shortcut_up_and_right_lift_right_and_down_key,
        R.string.pref_shortcut_up_and_right_lift_right_and_down_default),
    SWIPE_DOWN_AND_LEFT_LIFT_SWIPE_UP(
        GestureManifold.GESTURE_SWIPE_DOWN_AND_LEFT_LIFT_SWIPE_UP,
        SINGLE_FINGER,
        R.string.pref_shortcut_down_and_left_lift_up_key,
        R.string.pref_shortcut_down_and_left_lift_up_default),
    SWIPE_DOWN_AND_LEFT_LIFT_SWIPE_DOWN(
        GestureManifold.GESTURE_SWIPE_DOWN_AND_LEFT_LIFT_SWIPE_DOWN,
        SINGLE_FINGER,
        R.string.pref_shortcut_down_and_left_lift_down_key,
        R.string.pref_shortcut_down_and_left_lift_down_default),
    SWIPE_DOWN_AND_LEFT_LIFT_SWIPE_LEFT(
        GestureManifold.GESTURE_SWIPE_DOWN_AND_LEFT_LIFT_SWIPE_LEFT,
        SINGLE_FINGER,
        R.string.pref_shortcut_down_and_left_lift_left_key,
        R.string.pref_shortcut_down_and_left_lift_left_default),
    SWIPE_DOWN_AND_LEFT_LIFT_SWIPE_RIGHT(
        GestureManifold.GESTURE_SWIPE_DOWN_AND_LEFT_LIFT_SWIPE_RIGHT,
        SINGLE_FINGER,
        R.string.pref_shortcut_down_and_left_lift_right_key,
        R.string.pref_shortcut_down_and_left_lift_right_default),
    SWIPE_DOWN_AND_LEFT_LIFT_SWIPE_UP_AND_DOWN(
        GestureManifold.GESTURE_SWIPE_DOWN_AND_LEFT_LIFT_SWIPE_UP_AND_DOWN,
        SINGLE_FINGER,
        R.string.pref_shortcut_down_and_left_lift_up_and_down_key,
        R.string.pref_shortcut_down_and_left_lift_up_and_down_default),
    SWIPE_DOWN_AND_LEFT_LIFT_SWIPE_DOWN_AND_UP(
        GestureManifold.GESTURE_SWIPE_DOWN_AND_LEFT_LIFT_SWIPE_DOWN_AND_UP,
        SINGLE_FINGER,
        R.string.pref_shortcut_down_and_left_lift_down_and_up_key,
        R.string.pref_shortcut_down_and_left_lift_down_and_up_default),
    SWIPE_DOWN_AND_LEFT_LIFT_SWIPE_LEFT_AND_RIGHT(
        GestureManifold.GESTURE_SWIPE_DOWN_AND_LEFT_LIFT_SWIPE_LEFT_AND_RIGHT,
        SINGLE_FINGER,
        R.string.pref_shortcut_down_and_left_lift_left_and_right_key,
        R.string.pref_shortcut_down_and_left_lift_left_and_right_default),
    SWIPE_DOWN_AND_LEFT_LIFT_SWIPE_RIGHT_AND_LEFT(
        GestureManifold.GESTURE_SWIPE_DOWN_AND_LEFT_LIFT_SWIPE_RIGHT_AND_LEFT,
        SINGLE_FINGER,
        R.string.pref_shortcut_down_and_left_lift_right_and_left_key,
        R.string.pref_shortcut_down_and_left_lift_right_and_left_default),
    SWIPE_DOWN_AND_LEFT_LIFT_SWIPE_UP_AND_LEFT(
        GestureManifold.GESTURE_SWIPE_DOWN_AND_LEFT_LIFT_SWIPE_UP_AND_LEFT,
        SINGLE_FINGER,
        R.string.pref_shortcut_down_and_left_lift_up_and_left_key,
        R.string.pref_shortcut_down_and_left_lift_up_and_left_default),
    SWIPE_DOWN_AND_LEFT_LIFT_SWIPE_UP_AND_RIGHT(
        GestureManifold.GESTURE_SWIPE_DOWN_AND_LEFT_LIFT_SWIPE_UP_AND_RIGHT,
        SINGLE_FINGER,
        R.string.pref_shortcut_down_and_left_lift_up_and_right_key,
        R.string.pref_shortcut_down_and_left_lift_up_and_right_default),
    SWIPE_DOWN_AND_LEFT_LIFT_SWIPE_DOWN_AND_LEFT(
        GestureManifold.GESTURE_SWIPE_DOWN_AND_LEFT_LIFT_SWIPE_DOWN_AND_LEFT,
        SINGLE_FINGER,
        R.string.pref_shortcut_down_and_left_lift_down_and_left_key,
        R.string.pref_shortcut_down_and_left_lift_down_and_left_default),
    SWIPE_DOWN_AND_LEFT_LIFT_SWIPE_DOWN_AND_RIGHT(
        GestureManifold.GESTURE_SWIPE_DOWN_AND_LEFT_LIFT_SWIPE_DOWN_AND_RIGHT,
        SINGLE_FINGER,
        R.string.pref_shortcut_down_and_left_lift_down_and_right_key,
        R.string.pref_shortcut_down_and_left_lift_down_and_right_default),
    SWIPE_DOWN_AND_LEFT_LIFT_SWIPE_LEFT_AND_UP(
        GestureManifold.GESTURE_SWIPE_DOWN_AND_LEFT_LIFT_SWIPE_LEFT_AND_UP,
        SINGLE_FINGER,
        R.string.pref_shortcut_down_and_left_lift_left_and_up_key,
        R.string.pref_shortcut_down_and_left_lift_left_and_up_default),
    SWIPE_DOWN_AND_LEFT_LIFT_SWIPE_LEFT_AND_DOWN(
        GestureManifold.GESTURE_SWIPE_DOWN_AND_LEFT_LIFT_SWIPE_LEFT_AND_DOWN,
        SINGLE_FINGER,
        R.string.pref_shortcut_down_and_left_lift_left_and_down_key,
        R.string.pref_shortcut_down_and_left_lift_left_and_down_default),
    SWIPE_DOWN_AND_LEFT_LIFT_SWIPE_RIGHT_AND_UP(
        GestureManifold.GESTURE_SWIPE_DOWN_AND_LEFT_LIFT_SWIPE_RIGHT_AND_UP,
        SINGLE_FINGER,
        R.string.pref_shortcut_down_and_left_lift_right_and_up_key,
        R.string.pref_shortcut_down_and_left_lift_right_and_up_default),
    SWIPE_DOWN_AND_LEFT_LIFT_SWIPE_RIGHT_AND_DOWN(
        GestureManifold.GESTURE_SWIPE_DOWN_AND_LEFT_LIFT_SWIPE_RIGHT_AND_DOWN,
        SINGLE_FINGER,
        R.string.pref_shortcut_down_and_left_lift_right_and_down_key,
        R.string.pref_shortcut_down_and_left_lift_right_and_down_default),
    SWIPE_DOWN_AND_RIGHT_LIFT_SWIPE_UP(
        GestureManifold.GESTURE_SWIPE_DOWN_AND_RIGHT_LIFT_SWIPE_UP,
        SINGLE_FINGER,
        R.string.pref_shortcut_down_and_right_lift_up_key,
        R.string.pref_shortcut_down_and_right_lift_up_default),
    SWIPE_DOWN_AND_RIGHT_LIFT_SWIPE_DOWN(
        GestureManifold.GESTURE_SWIPE_DOWN_AND_RIGHT_LIFT_SWIPE_DOWN,
        SINGLE_FINGER,
        R.string.pref_shortcut_down_and_right_lift_down_key,
        R.string.pref_shortcut_down_and_right_lift_down_default),
    SWIPE_DOWN_AND_RIGHT_LIFT_SWIPE_LEFT(
        GestureManifold.GESTURE_SWIPE_DOWN_AND_RIGHT_LIFT_SWIPE_LEFT,
        SINGLE_FINGER,
        R.string.pref_shortcut_down_and_right_lift_left_key,
        R.string.pref_shortcut_down_and_right_lift_left_default),
    SWIPE_DOWN_AND_RIGHT_LIFT_SWIPE_RIGHT(
        GestureManifold.GESTURE_SWIPE_DOWN_AND_RIGHT_LIFT_SWIPE_RIGHT,
        SINGLE_FINGER,
        R.string.pref_shortcut_down_and_right_lift_right_key,
        R.string.pref_shortcut_down_and_right_lift_right_default),
    SWIPE_DOWN_AND_RIGHT_LIFT_SWIPE_UP_AND_DOWN(
        GestureManifold.GESTURE_SWIPE_DOWN_AND_RIGHT_LIFT_SWIPE_UP_AND_DOWN,
        SINGLE_FINGER,
        R.string.pref_shortcut_down_and_right_lift_up_and_down_key,
        R.string.pref_shortcut_down_and_right_lift_up_and_down_default),
    SWIPE_DOWN_AND_RIGHT_LIFT_SWIPE_DOWN_AND_UP(
        GestureManifold.GESTURE_SWIPE_DOWN_AND_RIGHT_LIFT_SWIPE_DOWN_AND_UP,
        SINGLE_FINGER,
        R.string.pref_shortcut_down_and_right_lift_down_and_up_key,
        R.string.pref_shortcut_down_and_right_lift_down_and_up_default),
    SWIPE_DOWN_AND_RIGHT_LIFT_SWIPE_LEFT_AND_RIGHT(
        GestureManifold.GESTURE_SWIPE_DOWN_AND_RIGHT_LIFT_SWIPE_LEFT_AND_RIGHT,
        SINGLE_FINGER,
        R.string.pref_shortcut_down_and_right_lift_left_and_right_key,
        R.string.pref_shortcut_down_and_right_lift_left_and_right_default),
    SWIPE_DOWN_AND_RIGHT_LIFT_SWIPE_RIGHT_AND_LEFT(
        GestureManifold.GESTURE_SWIPE_DOWN_AND_RIGHT_LIFT_SWIPE_RIGHT_AND_LEFT,
        SINGLE_FINGER,
        R.string.pref_shortcut_down_and_right_lift_right_and_left_key,
        R.string.pref_shortcut_down_and_right_lift_right_and_left_default),
    SWIPE_DOWN_AND_RIGHT_LIFT_SWIPE_UP_AND_LEFT(
        GestureManifold.GESTURE_SWIPE_DOWN_AND_RIGHT_LIFT_SWIPE_UP_AND_LEFT,
        SINGLE_FINGER,
        R.string.pref_shortcut_down_and_right_lift_up_and_left_key,
        R.string.pref_shortcut_down_and_right_lift_up_and_left_default),
    SWIPE_DOWN_AND_RIGHT_LIFT_SWIPE_UP_AND_RIGHT(
        GestureManifold.GESTURE_SWIPE_DOWN_AND_RIGHT_LIFT_SWIPE_UP_AND_RIGHT,
        SINGLE_FINGER,
        R.string.pref_shortcut_down_and_right_lift_up_and_right_key,
        R.string.pref_shortcut_down_and_right_lift_up_and_right_default),
    SWIPE_DOWN_AND_RIGHT_LIFT_SWIPE_DOWN_AND_LEFT(
        GestureManifold.GESTURE_SWIPE_DOWN_AND_RIGHT_LIFT_SWIPE_DOWN_AND_LEFT,
        SINGLE_FINGER,
        R.string.pref_shortcut_down_and_right_lift_down_and_left_key,
        R.string.pref_shortcut_down_and_right_lift_down_and_left_default),
    SWIPE_DOWN_AND_RIGHT_LIFT_SWIPE_DOWN_AND_RIGHT(
        GestureManifold.GESTURE_SWIPE_DOWN_AND_RIGHT_LIFT_SWIPE_DOWN_AND_RIGHT,
        SINGLE_FINGER,
        R.string.pref_shortcut_down_and_right_lift_down_and_right_key,
        R.string.pref_shortcut_down_and_right_lift_down_and_right_default),
    SWIPE_DOWN_AND_RIGHT_LIFT_SWIPE_LEFT_AND_UP(
        GestureManifold.GESTURE_SWIPE_DOWN_AND_RIGHT_LIFT_SWIPE_LEFT_AND_UP,
        SINGLE_FINGER,
        R.string.pref_shortcut_down_and_right_lift_left_and_up_key,
        R.string.pref_shortcut_down_and_right_lift_left_and_up_default),
    SWIPE_DOWN_AND_RIGHT_LIFT_SWIPE_LEFT_AND_DOWN(
        GestureManifold.GESTURE_SWIPE_DOWN_AND_RIGHT_LIFT_SWIPE_LEFT_AND_DOWN,
        SINGLE_FINGER,
        R.string.pref_shortcut_down_and_right_lift_left_and_down_key,
        R.string.pref_shortcut_down_and_right_lift_left_and_down_default),
    SWIPE_DOWN_AND_RIGHT_LIFT_SWIPE_RIGHT_AND_UP(
        GestureManifold.GESTURE_SWIPE_DOWN_AND_RIGHT_LIFT_SWIPE_RIGHT_AND_UP,
        SINGLE_FINGER,
        R.string.pref_shortcut_down_and_right_lift_right_and_up_key,
        R.string.pref_shortcut_down_and_right_lift_right_and_up_default),
    SWIPE_DOWN_AND_RIGHT_LIFT_SWIPE_RIGHT_AND_DOWN(
        GestureManifold.GESTURE_SWIPE_DOWN_AND_RIGHT_LIFT_SWIPE_RIGHT_AND_DOWN,
        SINGLE_FINGER,
        R.string.pref_shortcut_down_and_right_lift_right_and_down_key,
        R.string.pref_shortcut_down_and_right_lift_right_and_down_default),
    SWIPE_LEFT_AND_UP_LIFT_SWIPE_UP(
        GestureManifold.GESTURE_SWIPE_LEFT_AND_UP_LIFT_SWIPE_UP,
        SINGLE_FINGER,
        R.string.pref_shortcut_left_and_up_lift_up_key,
        R.string.pref_shortcut_left_and_up_lift_up_default),
    SWIPE_LEFT_AND_UP_LIFT_SWIPE_DOWN(
        GestureManifold.GESTURE_SWIPE_LEFT_AND_UP_LIFT_SWIPE_DOWN,
        SINGLE_FINGER,
        R.string.pref_shortcut_left_and_up_lift_down_key,
        R.string.pref_shortcut_left_and_up_lift_down_default),
    SWIPE_LEFT_AND_UP_LIFT_SWIPE_LEFT(
        GestureManifold.GESTURE_SWIPE_LEFT_AND_UP_LIFT_SWIPE_LEFT,
        SINGLE_FINGER,
        R.string.pref_shortcut_left_and_up_lift_left_key,
        R.string.pref_shortcut_left_and_up_lift_left_default),
    SWIPE_LEFT_AND_UP_LIFT_SWIPE_RIGHT(
        GestureManifold.GESTURE_SWIPE_LEFT_AND_UP_LIFT_SWIPE_RIGHT,
        SINGLE_FINGER,
        R.string.pref_shortcut_left_and_up_lift_right_key,
        R.string.pref_shortcut_left_and_up_lift_right_default),
    SWIPE_LEFT_AND_UP_LIFT_SWIPE_UP_AND_DOWN(
        GestureManifold.GESTURE_SWIPE_LEFT_AND_UP_LIFT_SWIPE_UP_AND_DOWN,
        SINGLE_FINGER,
        R.string.pref_shortcut_left_and_up_lift_up_and_down_key,
        R.string.pref_shortcut_left_and_up_lift_up_and_down_default),
    SWIPE_LEFT_AND_UP_LIFT_SWIPE_DOWN_AND_UP(
        GestureManifold.GESTURE_SWIPE_LEFT_AND_UP_LIFT_SWIPE_DOWN_AND_UP,
        SINGLE_FINGER,
        R.string.pref_shortcut_left_and_up_lift_down_and_up_key,
        R.string.pref_shortcut_left_and_up_lift_down_and_up_default),
    SWIPE_LEFT_AND_UP_LIFT_SWIPE_LEFT_AND_RIGHT(
        GestureManifold.GESTURE_SWIPE_LEFT_AND_UP_LIFT_SWIPE_LEFT_AND_RIGHT,
        SINGLE_FINGER,
        R.string.pref_shortcut_left_and_up_lift_left_and_right_key,
        R.string.pref_shortcut_left_and_up_lift_left_and_right_default),
    SWIPE_LEFT_AND_UP_LIFT_SWIPE_RIGHT_AND_LEFT(
        GestureManifold.GESTURE_SWIPE_LEFT_AND_UP_LIFT_SWIPE_RIGHT_AND_LEFT,
        SINGLE_FINGER,
        R.string.pref_shortcut_left_and_up_lift_right_and_left_key,
        R.string.pref_shortcut_left_and_up_lift_right_and_left_default),
    SWIPE_LEFT_AND_UP_LIFT_SWIPE_UP_AND_LEFT(
        GestureManifold.GESTURE_SWIPE_LEFT_AND_UP_LIFT_SWIPE_UP_AND_LEFT,
        SINGLE_FINGER,
        R.string.pref_shortcut_left_and_up_lift_up_and_left_key,
        R.string.pref_shortcut_left_and_up_lift_up_and_left_default),
    SWIPE_LEFT_AND_UP_LIFT_SWIPE_UP_AND_RIGHT(
        GestureManifold.GESTURE_SWIPE_LEFT_AND_UP_LIFT_SWIPE_UP_AND_RIGHT,
        SINGLE_FINGER,
        R.string.pref_shortcut_left_and_up_lift_up_and_right_key,
        R.string.pref_shortcut_left_and_up_lift_up_and_right_default),
    SWIPE_LEFT_AND_UP_LIFT_SWIPE_DOWN_AND_LEFT(
        GestureManifold.GESTURE_SWIPE_LEFT_AND_UP_LIFT_SWIPE_DOWN_AND_LEFT,
        SINGLE_FINGER,
        R.string.pref_shortcut_left_and_up_lift_down_and_left_key,
        R.string.pref_shortcut_left_and_up_lift_down_and_left_default),
    SWIPE_LEFT_AND_UP_LIFT_SWIPE_DOWN_AND_RIGHT(
        GestureManifold.GESTURE_SWIPE_LEFT_AND_UP_LIFT_SWIPE_DOWN_AND_RIGHT,
        SINGLE_FINGER,
        R.string.pref_shortcut_left_and_up_lift_down_and_right_key,
        R.string.pref_shortcut_left_and_up_lift_down_and_right_default),
    SWIPE_LEFT_AND_UP_LIFT_SWIPE_LEFT_AND_UP(
        GestureManifold.GESTURE_SWIPE_LEFT_AND_UP_LIFT_SWIPE_LEFT_AND_UP,
        SINGLE_FINGER,
        R.string.pref_shortcut_left_and_up_lift_left_and_up_key,
        R.string.pref_shortcut_left_and_up_lift_left_and_up_default),
    SWIPE_LEFT_AND_UP_LIFT_SWIPE_LEFT_AND_DOWN(
        GestureManifold.GESTURE_SWIPE_LEFT_AND_UP_LIFT_SWIPE_LEFT_AND_DOWN,
        SINGLE_FINGER,
        R.string.pref_shortcut_left_and_up_lift_left_and_down_key,
        R.string.pref_shortcut_left_and_up_lift_left_and_down_default),
    SWIPE_LEFT_AND_UP_LIFT_SWIPE_RIGHT_AND_UP(
        GestureManifold.GESTURE_SWIPE_LEFT_AND_UP_LIFT_SWIPE_RIGHT_AND_UP,
        SINGLE_FINGER,
        R.string.pref_shortcut_left_and_up_lift_right_and_up_key,
        R.string.pref_shortcut_left_and_up_lift_right_and_up_default),
    SWIPE_LEFT_AND_UP_LIFT_SWIPE_RIGHT_AND_DOWN(
        GestureManifold.GESTURE_SWIPE_LEFT_AND_UP_LIFT_SWIPE_RIGHT_AND_DOWN,
        SINGLE_FINGER,
        R.string.pref_shortcut_left_and_up_lift_right_and_down_key,
        R.string.pref_shortcut_left_and_up_lift_right_and_down_default),
    SWIPE_LEFT_AND_DOWN_LIFT_SWIPE_UP(
        GestureManifold.GESTURE_SWIPE_LEFT_AND_DOWN_LIFT_SWIPE_UP,
        SINGLE_FINGER,
        R.string.pref_shortcut_left_and_down_lift_up_key,
        R.string.pref_shortcut_left_and_down_lift_up_default),
    SWIPE_LEFT_AND_DOWN_LIFT_SWIPE_DOWN(
        GestureManifold.GESTURE_SWIPE_LEFT_AND_DOWN_LIFT_SWIPE_DOWN,
        SINGLE_FINGER,
        R.string.pref_shortcut_left_and_down_lift_down_key,
        R.string.pref_shortcut_left_and_down_lift_down_default),
    SWIPE_LEFT_AND_DOWN_LIFT_SWIPE_LEFT(
        GestureManifold.GESTURE_SWIPE_LEFT_AND_DOWN_LIFT_SWIPE_LEFT,
        SINGLE_FINGER,
        R.string.pref_shortcut_left_and_down_lift_left_key,
        R.string.pref_shortcut_left_and_down_lift_left_default),
    SWIPE_LEFT_AND_DOWN_LIFT_SWIPE_RIGHT(
        GestureManifold.GESTURE_SWIPE_LEFT_AND_DOWN_LIFT_SWIPE_RIGHT,
        SINGLE_FINGER,
        R.string.pref_shortcut_left_and_down_lift_right_key,
        R.string.pref_shortcut_left_and_down_lift_right_default),
    SWIPE_LEFT_AND_DOWN_LIFT_SWIPE_UP_AND_DOWN(
        GestureManifold.GESTURE_SWIPE_LEFT_AND_DOWN_LIFT_SWIPE_UP_AND_DOWN,
        SINGLE_FINGER,
        R.string.pref_shortcut_left_and_down_lift_up_and_down_key,
        R.string.pref_shortcut_left_and_down_lift_up_and_down_default),
    SWIPE_LEFT_AND_DOWN_LIFT_SWIPE_DOWN_AND_UP(
        GestureManifold.GESTURE_SWIPE_LEFT_AND_DOWN_LIFT_SWIPE_DOWN_AND_UP,
        SINGLE_FINGER,
        R.string.pref_shortcut_left_and_down_lift_down_and_up_key,
        R.string.pref_shortcut_left_and_down_lift_down_and_up_default),
    SWIPE_LEFT_AND_DOWN_LIFT_SWIPE_LEFT_AND_RIGHT(
        GestureManifold.GESTURE_SWIPE_LEFT_AND_DOWN_LIFT_SWIPE_LEFT_AND_RIGHT,
        SINGLE_FINGER,
        R.string.pref_shortcut_left_and_down_lift_left_and_right_key,
        R.string.pref_shortcut_left_and_down_lift_left_and_right_default),
    SWIPE_LEFT_AND_DOWN_LIFT_SWIPE_RIGHT_AND_LEFT(
        GestureManifold.GESTURE_SWIPE_LEFT_AND_DOWN_LIFT_SWIPE_RIGHT_AND_LEFT,
        SINGLE_FINGER,
        R.string.pref_shortcut_left_and_down_lift_right_and_left_key,
        R.string.pref_shortcut_left_and_down_lift_right_and_left_default),
    SWIPE_LEFT_AND_DOWN_LIFT_SWIPE_UP_AND_LEFT(
        GestureManifold.GESTURE_SWIPE_LEFT_AND_DOWN_LIFT_SWIPE_UP_AND_LEFT,
        SINGLE_FINGER,
        R.string.pref_shortcut_left_and_down_lift_up_and_left_key,
        R.string.pref_shortcut_left_and_down_lift_up_and_left_default),
    SWIPE_LEFT_AND_DOWN_LIFT_SWIPE_UP_AND_RIGHT(
        GestureManifold.GESTURE_SWIPE_LEFT_AND_DOWN_LIFT_SWIPE_UP_AND_RIGHT,
        SINGLE_FINGER,
        R.string.pref_shortcut_left_and_down_lift_up_and_right_key,
        R.string.pref_shortcut_left_and_down_lift_up_and_right_default),
    SWIPE_LEFT_AND_DOWN_LIFT_SWIPE_DOWN_AND_LEFT(
        GestureManifold.GESTURE_SWIPE_LEFT_AND_DOWN_LIFT_SWIPE_DOWN_AND_LEFT,
        SINGLE_FINGER,
        R.string.pref_shortcut_left_and_down_lift_down_and_left_key,
        R.string.pref_shortcut_left_and_down_lift_down_and_left_default),
    SWIPE_LEFT_AND_DOWN_LIFT_SWIPE_DOWN_AND_RIGHT(
        GestureManifold.GESTURE_SWIPE_LEFT_AND_DOWN_LIFT_SWIPE_DOWN_AND_RIGHT,
        SINGLE_FINGER,
        R.string.pref_shortcut_left_and_down_lift_down_and_right_key,
        R.string.pref_shortcut_left_and_down_lift_down_and_right_default),
    SWIPE_LEFT_AND_DOWN_LIFT_SWIPE_LEFT_AND_UP(
        GestureManifold.GESTURE_SWIPE_LEFT_AND_DOWN_LIFT_SWIPE_LEFT_AND_UP,
        SINGLE_FINGER,
        R.string.pref_shortcut_left_and_down_lift_left_and_up_key,
        R.string.pref_shortcut_left_and_down_lift_left_and_up_default),
    SWIPE_LEFT_AND_DOWN_LIFT_SWIPE_LEFT_AND_DOWN(
        GestureManifold.GESTURE_SWIPE_LEFT_AND_DOWN_LIFT_SWIPE_LEFT_AND_DOWN,
        SINGLE_FINGER,
        R.string.pref_shortcut_left_and_down_lift_left_and_down_key,
        R.string.pref_shortcut_left_and_down_lift_left_and_down_default),
    SWIPE_LEFT_AND_DOWN_LIFT_SWIPE_RIGHT_AND_UP(
        GestureManifold.GESTURE_SWIPE_LEFT_AND_DOWN_LIFT_SWIPE_RIGHT_AND_UP,
        SINGLE_FINGER,
        R.string.pref_shortcut_left_and_down_lift_right_and_up_key,
        R.string.pref_shortcut_left_and_down_lift_right_and_up_default),
    SWIPE_LEFT_AND_DOWN_LIFT_SWIPE_RIGHT_AND_DOWN(
        GestureManifold.GESTURE_SWIPE_LEFT_AND_DOWN_LIFT_SWIPE_RIGHT_AND_DOWN,
        SINGLE_FINGER,
        R.string.pref_shortcut_left_and_down_lift_right_and_down_key,
        R.string.pref_shortcut_left_and_down_lift_right_and_down_default),
    SWIPE_RIGHT_AND_UP_LIFT_SWIPE_UP(
        GestureManifold.GESTURE_SWIPE_RIGHT_AND_UP_LIFT_SWIPE_UP,
        SINGLE_FINGER,
        R.string.pref_shortcut_right_and_up_lift_up_key,
        R.string.pref_shortcut_right_and_up_lift_up_default),
    SWIPE_RIGHT_AND_UP_LIFT_SWIPE_DOWN(
        GestureManifold.GESTURE_SWIPE_RIGHT_AND_UP_LIFT_SWIPE_DOWN,
        SINGLE_FINGER,
        R.string.pref_shortcut_right_and_up_lift_down_key,
        R.string.pref_shortcut_right_and_up_lift_down_default),
    SWIPE_RIGHT_AND_UP_LIFT_SWIPE_LEFT(
        GestureManifold.GESTURE_SWIPE_RIGHT_AND_UP_LIFT_SWIPE_LEFT,
        SINGLE_FINGER,
        R.string.pref_shortcut_right_and_up_lift_left_key,
        R.string.pref_shortcut_right_and_up_lift_left_default),
    SWIPE_RIGHT_AND_UP_LIFT_SWIPE_RIGHT(
        GestureManifold.GESTURE_SWIPE_RIGHT_AND_UP_LIFT_SWIPE_RIGHT,
        SINGLE_FINGER,
        R.string.pref_shortcut_right_and_up_lift_right_key,
        R.string.pref_shortcut_right_and_up_lift_right_default),
    SWIPE_RIGHT_AND_UP_LIFT_SWIPE_UP_AND_DOWN(
        GestureManifold.GESTURE_SWIPE_RIGHT_AND_UP_LIFT_SWIPE_UP_AND_DOWN,
        SINGLE_FINGER,
        R.string.pref_shortcut_right_and_up_lift_up_and_down_key,
        R.string.pref_shortcut_right_and_up_lift_up_and_down_default),
    SWIPE_RIGHT_AND_UP_LIFT_SWIPE_DOWN_AND_UP(
        GestureManifold.GESTURE_SWIPE_RIGHT_AND_UP_LIFT_SWIPE_DOWN_AND_UP,
        SINGLE_FINGER,
        R.string.pref_shortcut_right_and_up_lift_down_and_up_key,
        R.string.pref_shortcut_right_and_up_lift_down_and_up_default),
    SWIPE_RIGHT_AND_UP_LIFT_SWIPE_LEFT_AND_RIGHT(
        GestureManifold.GESTURE_SWIPE_RIGHT_AND_UP_LIFT_SWIPE_LEFT_AND_RIGHT,
        SINGLE_FINGER,
        R.string.pref_shortcut_right_and_up_lift_left_and_right_key,
        R.string.pref_shortcut_right_and_up_lift_left_and_right_default),
    SWIPE_RIGHT_AND_UP_LIFT_SWIPE_RIGHT_AND_LEFT(
        GestureManifold.GESTURE_SWIPE_RIGHT_AND_UP_LIFT_SWIPE_RIGHT_AND_LEFT,
        SINGLE_FINGER,
        R.string.pref_shortcut_right_and_up_lift_right_and_left_key,
        R.string.pref_shortcut_right_and_up_lift_right_and_left_default),
    SWIPE_RIGHT_AND_UP_LIFT_SWIPE_UP_AND_LEFT(
        GestureManifold.GESTURE_SWIPE_RIGHT_AND_UP_LIFT_SWIPE_UP_AND_LEFT,
        SINGLE_FINGER,
        R.string.pref_shortcut_right_and_up_lift_up_and_left_key,
        R.string.pref_shortcut_right_and_up_lift_up_and_left_default),
    SWIPE_RIGHT_AND_UP_LIFT_SWIPE_UP_AND_RIGHT(
        GestureManifold.GESTURE_SWIPE_RIGHT_AND_UP_LIFT_SWIPE_UP_AND_RIGHT,
        SINGLE_FINGER,
        R.string.pref_shortcut_right_and_up_lift_up_and_right_key,
        R.string.pref_shortcut_right_and_up_lift_up_and_right_default),
    SWIPE_RIGHT_AND_UP_LIFT_SWIPE_DOWN_AND_LEFT(
        GestureManifold.GESTURE_SWIPE_RIGHT_AND_UP_LIFT_SWIPE_DOWN_AND_LEFT,
        SINGLE_FINGER,
        R.string.pref_shortcut_right_and_up_lift_down_and_left_key,
        R.string.pref_shortcut_right_and_up_lift_down_and_left_default),
    SWIPE_RIGHT_AND_UP_LIFT_SWIPE_DOWN_AND_RIGHT(
        GestureManifold.GESTURE_SWIPE_RIGHT_AND_UP_LIFT_SWIPE_DOWN_AND_RIGHT,
        SINGLE_FINGER,
        R.string.pref_shortcut_right_and_up_lift_down_and_right_key,
        R.string.pref_shortcut_right_and_up_lift_down_and_right_default),
    SWIPE_RIGHT_AND_UP_LIFT_SWIPE_LEFT_AND_UP(
        GestureManifold.GESTURE_SWIPE_RIGHT_AND_UP_LIFT_SWIPE_LEFT_AND_UP,
        SINGLE_FINGER,
        R.string.pref_shortcut_right_and_up_lift_left_and_up_key,
        R.string.pref_shortcut_right_and_up_lift_left_and_up_default),
    SWIPE_RIGHT_AND_UP_LIFT_SWIPE_LEFT_AND_DOWN(
        GestureManifold.GESTURE_SWIPE_RIGHT_AND_UP_LIFT_SWIPE_LEFT_AND_DOWN,
        SINGLE_FINGER,
        R.string.pref_shortcut_right_and_up_lift_left_and_down_key,
        R.string.pref_shortcut_right_and_up_lift_left_and_down_default),
    SWIPE_RIGHT_AND_UP_LIFT_SWIPE_RIGHT_AND_UP(
        GestureManifold.GESTURE_SWIPE_RIGHT_AND_UP_LIFT_SWIPE_RIGHT_AND_UP,
        SINGLE_FINGER,
        R.string.pref_shortcut_right_and_up_lift_right_and_up_key,
        R.string.pref_shortcut_right_and_up_lift_right_and_up_default),
    SWIPE_RIGHT_AND_UP_LIFT_SWIPE_RIGHT_AND_DOWN(
        GestureManifold.GESTURE_SWIPE_RIGHT_AND_UP_LIFT_SWIPE_RIGHT_AND_DOWN,
        SINGLE_FINGER,
        R.string.pref_shortcut_right_and_up_lift_right_and_down_key,
        R.string.pref_shortcut_right_and_up_lift_right_and_down_default),
    SWIPE_RIGHT_AND_DOWN_LIFT_SWIPE_UP(
        GestureManifold.GESTURE_SWIPE_RIGHT_AND_DOWN_LIFT_SWIPE_UP,
        SINGLE_FINGER,
        R.string.pref_shortcut_right_and_down_lift_up_key,
        R.string.pref_shortcut_right_and_down_lift_up_default),
    SWIPE_RIGHT_AND_DOWN_LIFT_SWIPE_DOWN(
        GestureManifold.GESTURE_SWIPE_RIGHT_AND_DOWN_LIFT_SWIPE_DOWN,
        SINGLE_FINGER,
        R.string.pref_shortcut_right_and_down_lift_down_key,
        R.string.pref_shortcut_right_and_down_lift_down_default),
    SWIPE_RIGHT_AND_DOWN_LIFT_SWIPE_LEFT(
        GestureManifold.GESTURE_SWIPE_RIGHT_AND_DOWN_LIFT_SWIPE_LEFT,
        SINGLE_FINGER,
        R.string.pref_shortcut_right_and_down_lift_left_key,
        R.string.pref_shortcut_right_and_down_lift_left_default),
    SWIPE_RIGHT_AND_DOWN_LIFT_SWIPE_RIGHT(
        GestureManifold.GESTURE_SWIPE_RIGHT_AND_DOWN_LIFT_SWIPE_RIGHT,
        SINGLE_FINGER,
        R.string.pref_shortcut_right_and_down_lift_right_key,
        R.string.pref_shortcut_right_and_down_lift_right_default),
    SWIPE_RIGHT_AND_DOWN_LIFT_SWIPE_UP_AND_DOWN(
        GestureManifold.GESTURE_SWIPE_RIGHT_AND_DOWN_LIFT_SWIPE_UP_AND_DOWN,
        SINGLE_FINGER,
        R.string.pref_shortcut_right_and_down_lift_up_and_down_key,
        R.string.pref_shortcut_right_and_down_lift_up_and_down_default),
    SWIPE_RIGHT_AND_DOWN_LIFT_SWIPE_DOWN_AND_UP(
        GestureManifold.GESTURE_SWIPE_RIGHT_AND_DOWN_LIFT_SWIPE_DOWN_AND_UP,
        SINGLE_FINGER,
        R.string.pref_shortcut_right_and_down_lift_down_and_up_key,
        R.string.pref_shortcut_right_and_down_lift_down_and_up_default),
    SWIPE_RIGHT_AND_DOWN_LIFT_SWIPE_LEFT_AND_RIGHT(
        GestureManifold.GESTURE_SWIPE_RIGHT_AND_DOWN_LIFT_SWIPE_LEFT_AND_RIGHT,
        SINGLE_FINGER,
        R.string.pref_shortcut_right_and_down_lift_left_and_right_key,
        R.string.pref_shortcut_right_and_down_lift_left_and_right_default),
    SWIPE_RIGHT_AND_DOWN_LIFT_SWIPE_RIGHT_AND_LEFT(
        GestureManifold.GESTURE_SWIPE_RIGHT_AND_DOWN_LIFT_SWIPE_RIGHT_AND_LEFT,
        SINGLE_FINGER,
        R.string.pref_shortcut_right_and_down_lift_right_and_left_key,
        R.string.pref_shortcut_right_and_down_lift_right_and_left_default),
    SWIPE_RIGHT_AND_DOWN_LIFT_SWIPE_UP_AND_LEFT(
        GestureManifold.GESTURE_SWIPE_RIGHT_AND_DOWN_LIFT_SWIPE_UP_AND_LEFT,
        SINGLE_FINGER,
        R.string.pref_shortcut_right_and_down_lift_up_and_left_key,
        R.string.pref_shortcut_right_and_down_lift_up_and_left_default),
    SWIPE_RIGHT_AND_DOWN_LIFT_SWIPE_UP_AND_RIGHT(
        GestureManifold.GESTURE_SWIPE_RIGHT_AND_DOWN_LIFT_SWIPE_UP_AND_RIGHT,
        SINGLE_FINGER,
        R.string.pref_shortcut_right_and_down_lift_up_and_right_key,
        R.string.pref_shortcut_right_and_down_lift_up_and_right_default),
    SWIPE_RIGHT_AND_DOWN_LIFT_SWIPE_DOWN_AND_LEFT(
        GestureManifold.GESTURE_SWIPE_RIGHT_AND_DOWN_LIFT_SWIPE_DOWN_AND_LEFT,
        SINGLE_FINGER,
        R.string.pref_shortcut_right_and_down_lift_down_and_left_key,
        R.string.pref_shortcut_right_and_down_lift_down_and_left_default),
    SWIPE_RIGHT_AND_DOWN_LIFT_SWIPE_DOWN_AND_RIGHT(
        GestureManifold.GESTURE_SWIPE_RIGHT_AND_DOWN_LIFT_SWIPE_DOWN_AND_RIGHT,
        SINGLE_FINGER,
        R.string.pref_shortcut_right_and_down_lift_down_and_right_key,
        R.string.pref_shortcut_right_and_down_lift_down_and_right_default),
    SWIPE_RIGHT_AND_DOWN_LIFT_SWIPE_LEFT_AND_UP(
        GestureManifold.GESTURE_SWIPE_RIGHT_AND_DOWN_LIFT_SWIPE_LEFT_AND_UP,
        SINGLE_FINGER,
        R.string.pref_shortcut_right_and_down_lift_left_and_up_key,
        R.string.pref_shortcut_right_and_down_lift_left_and_up_default),
    SWIPE_RIGHT_AND_DOWN_LIFT_SWIPE_LEFT_AND_DOWN(
        GestureManifold.GESTURE_SWIPE_RIGHT_AND_DOWN_LIFT_SWIPE_LEFT_AND_DOWN,
        SINGLE_FINGER,
        R.string.pref_shortcut_right_and_down_lift_left_and_down_key,
        R.string.pref_shortcut_right_and_down_lift_left_and_down_default),
    SWIPE_RIGHT_AND_DOWN_LIFT_SWIPE_RIGHT_AND_UP(
        GestureManifold.GESTURE_SWIPE_RIGHT_AND_DOWN_LIFT_SWIPE_RIGHT_AND_UP,
        SINGLE_FINGER,
        R.string.pref_shortcut_right_and_down_lift_right_and_up_key,
        R.string.pref_shortcut_right_and_down_lift_right_and_up_default),
    SWIPE_RIGHT_AND_DOWN_LIFT_SWIPE_RIGHT_AND_DOWN(
        GestureManifold.GESTURE_SWIPE_RIGHT_AND_DOWN_LIFT_SWIPE_RIGHT_AND_DOWN,
        SINGLE_FINGER,
        R.string.pref_shortcut_right_and_down_lift_right_and_down_key,
        R.string.pref_shortcut_right_and_down_lift_right_and_down_default),

    // One finger held, then a gesture with other fingers.
    HOLD_1_FINGER_TAP(
        GestureManifold.GESTURE_HOLD_1_FINGER_TAP,
        MULTI_FINGER,
        R.string.pref_shortcut_hold_1finger_1tap_key,
        R.string.pref_shortcut_hold_1finger_1tap_default),
    HOLD_1_FINGER_DOUBLE_TAP(
        GestureManifold.GESTURE_HOLD_1_FINGER_DOUBLE_TAP,
        MULTI_FINGER,
        R.string.pref_shortcut_hold_1finger_2tap_key,
        R.string.pref_shortcut_hold_1finger_2tap_default),
    HOLD_1_FINGER_TRIPLE_TAP(
        GestureManifold.GESTURE_HOLD_1_FINGER_TRIPLE_TAP,
        MULTI_FINGER,
        R.string.pref_shortcut_hold_1finger_3tap_key,
        R.string.pref_shortcut_hold_1finger_3tap_default),
    HOLD_1_FINGER_SWIPE_UP(
        GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_UP,
        MULTI_FINGER,
        R.string.pref_shortcut_hold_1finger_swipe_up_key,
        R.string.pref_shortcut_hold_1finger_swipe_up_default),
    HOLD_1_FINGER_SWIPE_DOWN(
        GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_DOWN,
        MULTI_FINGER,
        R.string.pref_shortcut_hold_1finger_swipe_down_key,
        R.string.pref_shortcut_hold_1finger_swipe_down_default),
    HOLD_1_FINGER_SWIPE_LEFT(
        GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_LEFT,
        MULTI_FINGER,
        R.string.pref_shortcut_hold_1finger_swipe_left_key,
        R.string.pref_shortcut_hold_1finger_swipe_left_default),
    HOLD_1_FINGER_SWIPE_RIGHT(
        GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_RIGHT,
        MULTI_FINGER,
        R.string.pref_shortcut_hold_1finger_swipe_right_key,
        R.string.pref_shortcut_hold_1finger_swipe_right_default),
    HOLD_1_FINGER_SWIPE_UP_AND_DOWN(
        GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_UP_AND_DOWN,
        MULTI_FINGER,
        R.string.pref_shortcut_hold_1finger_swipe_up_and_down_key,
        R.string.pref_shortcut_hold_1finger_swipe_up_and_down_default),
    HOLD_1_FINGER_SWIPE_DOWN_AND_UP(
        GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_DOWN_AND_UP,
        MULTI_FINGER,
        R.string.pref_shortcut_hold_1finger_swipe_down_and_up_key,
        R.string.pref_shortcut_hold_1finger_swipe_down_and_up_default),
    HOLD_1_FINGER_SWIPE_LEFT_AND_RIGHT(
        GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_LEFT_AND_RIGHT,
        MULTI_FINGER,
        R.string.pref_shortcut_hold_1finger_swipe_left_and_right_key,
        R.string.pref_shortcut_hold_1finger_swipe_left_and_right_default),
    HOLD_1_FINGER_SWIPE_RIGHT_AND_LEFT(
        GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_RIGHT_AND_LEFT,
        MULTI_FINGER,
        R.string.pref_shortcut_hold_1finger_swipe_right_and_left_key,
        R.string.pref_shortcut_hold_1finger_swipe_right_and_left_default),
    HOLD_1_FINGER_SWIPE_UP_AND_LEFT(
        GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_UP_AND_LEFT,
        MULTI_FINGER,
        R.string.pref_shortcut_hold_1finger_swipe_up_and_left_key,
        R.string.pref_shortcut_hold_1finger_swipe_up_and_left_default),
    HOLD_1_FINGER_SWIPE_UP_AND_RIGHT(
        GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_UP_AND_RIGHT,
        MULTI_FINGER,
        R.string.pref_shortcut_hold_1finger_swipe_up_and_right_key,
        R.string.pref_shortcut_hold_1finger_swipe_up_and_right_default),
    HOLD_1_FINGER_SWIPE_DOWN_AND_LEFT(
        GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_DOWN_AND_LEFT,
        MULTI_FINGER,
        R.string.pref_shortcut_hold_1finger_swipe_down_and_left_key,
        R.string.pref_shortcut_hold_1finger_swipe_down_and_left_default),
    HOLD_1_FINGER_SWIPE_DOWN_AND_RIGHT(
        GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_DOWN_AND_RIGHT,
        MULTI_FINGER,
        R.string.pref_shortcut_hold_1finger_swipe_down_and_right_key,
        R.string.pref_shortcut_hold_1finger_swipe_down_and_right_default),
    HOLD_1_FINGER_SWIPE_LEFT_AND_UP(
        GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_LEFT_AND_UP,
        MULTI_FINGER,
        R.string.pref_shortcut_hold_1finger_swipe_left_and_up_key,
        R.string.pref_shortcut_hold_1finger_swipe_left_and_up_default),
    HOLD_1_FINGER_SWIPE_LEFT_AND_DOWN(
        GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_LEFT_AND_DOWN,
        MULTI_FINGER,
        R.string.pref_shortcut_hold_1finger_swipe_left_and_down_key,
        R.string.pref_shortcut_hold_1finger_swipe_left_and_down_default),
    HOLD_1_FINGER_SWIPE_RIGHT_AND_UP(
        GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_RIGHT_AND_UP,
        MULTI_FINGER,
        R.string.pref_shortcut_hold_1finger_swipe_right_and_up_key,
        R.string.pref_shortcut_hold_1finger_swipe_right_and_up_default),
    HOLD_1_FINGER_SWIPE_RIGHT_AND_DOWN(
        GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_RIGHT_AND_DOWN,
        MULTI_FINGER,
        R.string.pref_shortcut_hold_1finger_swipe_right_and_down_key,
        R.string.pref_shortcut_hold_1finger_swipe_right_and_down_default),
    HOLD_2_FINGER_TAP(
        GestureManifold.GESTURE_HOLD_2_FINGER_TAP,
        MULTI_FINGER,
        R.string.pref_shortcut_hold_2finger_1tap_key,
        R.string.pref_shortcut_hold_2finger_1tap_default),
    HOLD_2_FINGER_DOUBLE_TAP(
        GestureManifold.GESTURE_HOLD_2_FINGER_DOUBLE_TAP,
        MULTI_FINGER,
        R.string.pref_shortcut_hold_2finger_2tap_key,
        R.string.pref_shortcut_hold_2finger_2tap_default),
    HOLD_2_FINGER_TRIPLE_TAP(
        GestureManifold.GESTURE_HOLD_2_FINGER_TRIPLE_TAP,
        MULTI_FINGER,
        R.string.pref_shortcut_hold_2finger_3tap_key,
        R.string.pref_shortcut_hold_2finger_3tap_default),
    HOLD_2_FINGER_SWIPE_UP(
        GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_UP,
        MULTI_FINGER,
        R.string.pref_shortcut_hold_2finger_swipe_up_key,
        R.string.pref_shortcut_hold_2finger_swipe_up_default),
    HOLD_2_FINGER_SWIPE_DOWN(
        GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_DOWN,
        MULTI_FINGER,
        R.string.pref_shortcut_hold_2finger_swipe_down_key,
        R.string.pref_shortcut_hold_2finger_swipe_down_default),
    HOLD_2_FINGER_SWIPE_LEFT(
        GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_LEFT,
        MULTI_FINGER,
        R.string.pref_shortcut_hold_2finger_swipe_left_key,
        R.string.pref_shortcut_hold_2finger_swipe_left_default),
    HOLD_2_FINGER_SWIPE_RIGHT(
        GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_RIGHT,
        MULTI_FINGER,
        R.string.pref_shortcut_hold_2finger_swipe_right_key,
        R.string.pref_shortcut_hold_2finger_swipe_right_default),
    HOLD_2_FINGER_SWIPE_UP_AND_DOWN(
        GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_UP_AND_DOWN,
        MULTI_FINGER,
        R.string.pref_shortcut_hold_2finger_swipe_up_and_down_key,
        R.string.pref_shortcut_hold_2finger_swipe_up_and_down_default),
    HOLD_2_FINGER_SWIPE_DOWN_AND_UP(
        GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_DOWN_AND_UP,
        MULTI_FINGER,
        R.string.pref_shortcut_hold_2finger_swipe_down_and_up_key,
        R.string.pref_shortcut_hold_2finger_swipe_down_and_up_default),
    HOLD_2_FINGER_SWIPE_LEFT_AND_RIGHT(
        GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_LEFT_AND_RIGHT,
        MULTI_FINGER,
        R.string.pref_shortcut_hold_2finger_swipe_left_and_right_key,
        R.string.pref_shortcut_hold_2finger_swipe_left_and_right_default),
    HOLD_2_FINGER_SWIPE_RIGHT_AND_LEFT(
        GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_RIGHT_AND_LEFT,
        MULTI_FINGER,
        R.string.pref_shortcut_hold_2finger_swipe_right_and_left_key,
        R.string.pref_shortcut_hold_2finger_swipe_right_and_left_default),
    HOLD_2_FINGER_SWIPE_UP_AND_LEFT(
        GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_UP_AND_LEFT,
        MULTI_FINGER,
        R.string.pref_shortcut_hold_2finger_swipe_up_and_left_key,
        R.string.pref_shortcut_hold_2finger_swipe_up_and_left_default),
    HOLD_2_FINGER_SWIPE_UP_AND_RIGHT(
        GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_UP_AND_RIGHT,
        MULTI_FINGER,
        R.string.pref_shortcut_hold_2finger_swipe_up_and_right_key,
        R.string.pref_shortcut_hold_2finger_swipe_up_and_right_default),
    HOLD_2_FINGER_SWIPE_DOWN_AND_LEFT(
        GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_DOWN_AND_LEFT,
        MULTI_FINGER,
        R.string.pref_shortcut_hold_2finger_swipe_down_and_left_key,
        R.string.pref_shortcut_hold_2finger_swipe_down_and_left_default),
    HOLD_2_FINGER_SWIPE_DOWN_AND_RIGHT(
        GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_DOWN_AND_RIGHT,
        MULTI_FINGER,
        R.string.pref_shortcut_hold_2finger_swipe_down_and_right_key,
        R.string.pref_shortcut_hold_2finger_swipe_down_and_right_default),
    HOLD_2_FINGER_SWIPE_LEFT_AND_UP(
        GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_LEFT_AND_UP,
        MULTI_FINGER,
        R.string.pref_shortcut_hold_2finger_swipe_left_and_up_key,
        R.string.pref_shortcut_hold_2finger_swipe_left_and_up_default),
    HOLD_2_FINGER_SWIPE_LEFT_AND_DOWN(
        GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_LEFT_AND_DOWN,
        MULTI_FINGER,
        R.string.pref_shortcut_hold_2finger_swipe_left_and_down_key,
        R.string.pref_shortcut_hold_2finger_swipe_left_and_down_default),
    HOLD_2_FINGER_SWIPE_RIGHT_AND_UP(
        GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_RIGHT_AND_UP,
        MULTI_FINGER,
        R.string.pref_shortcut_hold_2finger_swipe_right_and_up_key,
        R.string.pref_shortcut_hold_2finger_swipe_right_and_up_default),
    HOLD_2_FINGER_SWIPE_RIGHT_AND_DOWN(
        GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_RIGHT_AND_DOWN,
        MULTI_FINGER,
        R.string.pref_shortcut_hold_2finger_swipe_right_and_down_key,
        R.string.pref_shortcut_hold_2finger_swipe_right_and_down_default),
    HOLD_3_FINGER_TAP(
        GestureManifold.GESTURE_HOLD_3_FINGER_TAP,
        MULTI_FINGER,
        R.string.pref_shortcut_hold_3finger_1tap_key,
        R.string.pref_shortcut_hold_3finger_1tap_default),
    HOLD_3_FINGER_DOUBLE_TAP(
        GestureManifold.GESTURE_HOLD_3_FINGER_DOUBLE_TAP,
        MULTI_FINGER,
        R.string.pref_shortcut_hold_3finger_2tap_key,
        R.string.pref_shortcut_hold_3finger_2tap_default),
    HOLD_3_FINGER_TRIPLE_TAP(
        GestureManifold.GESTURE_HOLD_3_FINGER_TRIPLE_TAP,
        MULTI_FINGER,
        R.string.pref_shortcut_hold_3finger_3tap_key,
        R.string.pref_shortcut_hold_3finger_3tap_default),
    HOLD_3_FINGER_SWIPE_UP(
        GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_UP,
        MULTI_FINGER,
        R.string.pref_shortcut_hold_3finger_swipe_up_key,
        R.string.pref_shortcut_hold_3finger_swipe_up_default),
    HOLD_3_FINGER_SWIPE_DOWN(
        GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_DOWN,
        MULTI_FINGER,
        R.string.pref_shortcut_hold_3finger_swipe_down_key,
        R.string.pref_shortcut_hold_3finger_swipe_down_default),
    HOLD_3_FINGER_SWIPE_LEFT(
        GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_LEFT,
        MULTI_FINGER,
        R.string.pref_shortcut_hold_3finger_swipe_left_key,
        R.string.pref_shortcut_hold_3finger_swipe_left_default),
    HOLD_3_FINGER_SWIPE_RIGHT(
        GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_RIGHT,
        MULTI_FINGER,
        R.string.pref_shortcut_hold_3finger_swipe_right_key,
        R.string.pref_shortcut_hold_3finger_swipe_right_default),
    HOLD_3_FINGER_SWIPE_UP_AND_DOWN(
        GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_UP_AND_DOWN,
        MULTI_FINGER,
        R.string.pref_shortcut_hold_3finger_swipe_up_and_down_key,
        R.string.pref_shortcut_hold_3finger_swipe_up_and_down_default),
    HOLD_3_FINGER_SWIPE_DOWN_AND_UP(
        GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_DOWN_AND_UP,
        MULTI_FINGER,
        R.string.pref_shortcut_hold_3finger_swipe_down_and_up_key,
        R.string.pref_shortcut_hold_3finger_swipe_down_and_up_default),
    HOLD_3_FINGER_SWIPE_LEFT_AND_RIGHT(
        GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_LEFT_AND_RIGHT,
        MULTI_FINGER,
        R.string.pref_shortcut_hold_3finger_swipe_left_and_right_key,
        R.string.pref_shortcut_hold_3finger_swipe_left_and_right_default),
    HOLD_3_FINGER_SWIPE_RIGHT_AND_LEFT(
        GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_RIGHT_AND_LEFT,
        MULTI_FINGER,
        R.string.pref_shortcut_hold_3finger_swipe_right_and_left_key,
        R.string.pref_shortcut_hold_3finger_swipe_right_and_left_default),
    HOLD_3_FINGER_SWIPE_UP_AND_LEFT(
        GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_UP_AND_LEFT,
        MULTI_FINGER,
        R.string.pref_shortcut_hold_3finger_swipe_up_and_left_key,
        R.string.pref_shortcut_hold_3finger_swipe_up_and_left_default),
    HOLD_3_FINGER_SWIPE_UP_AND_RIGHT(
        GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_UP_AND_RIGHT,
        MULTI_FINGER,
        R.string.pref_shortcut_hold_3finger_swipe_up_and_right_key,
        R.string.pref_shortcut_hold_3finger_swipe_up_and_right_default),
    HOLD_3_FINGER_SWIPE_DOWN_AND_LEFT(
        GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_DOWN_AND_LEFT,
        MULTI_FINGER,
        R.string.pref_shortcut_hold_3finger_swipe_down_and_left_key,
        R.string.pref_shortcut_hold_3finger_swipe_down_and_left_default),
    HOLD_3_FINGER_SWIPE_DOWN_AND_RIGHT(
        GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_DOWN_AND_RIGHT,
        MULTI_FINGER,
        R.string.pref_shortcut_hold_3finger_swipe_down_and_right_key,
        R.string.pref_shortcut_hold_3finger_swipe_down_and_right_default),
    HOLD_3_FINGER_SWIPE_LEFT_AND_UP(
        GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_LEFT_AND_UP,
        MULTI_FINGER,
        R.string.pref_shortcut_hold_3finger_swipe_left_and_up_key,
        R.string.pref_shortcut_hold_3finger_swipe_left_and_up_default),
    HOLD_3_FINGER_SWIPE_LEFT_AND_DOWN(
        GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_LEFT_AND_DOWN,
        MULTI_FINGER,
        R.string.pref_shortcut_hold_3finger_swipe_left_and_down_key,
        R.string.pref_shortcut_hold_3finger_swipe_left_and_down_default),
    HOLD_3_FINGER_SWIPE_RIGHT_AND_UP(
        GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_RIGHT_AND_UP,
        MULTI_FINGER,
        R.string.pref_shortcut_hold_3finger_swipe_right_and_up_key,
        R.string.pref_shortcut_hold_3finger_swipe_right_and_up_default),
    HOLD_3_FINGER_SWIPE_RIGHT_AND_DOWN(
        GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_RIGHT_AND_DOWN,
        MULTI_FINGER,
        R.string.pref_shortcut_hold_3finger_swipe_right_and_down_key,
        R.string.pref_shortcut_hold_3finger_swipe_right_and_down_default),
    HOLD_EDGE_SWIPE_DOWN_FROM_TOP(
        GestureManifold.GESTURE_HOLD_EDGE_SWIPE_DOWN_FROM_TOP,
        MULTI_FINGER,
        R.string.pref_shortcut_hold_edge_top_down_key,
        R.string.pref_shortcut_hold_edge_top_down_default),
    HOLD_EDGE_SWIPE_UP_FROM_BOTTOM(
        GestureManifold.GESTURE_HOLD_EDGE_SWIPE_UP_FROM_BOTTOM,
        MULTI_FINGER,
        R.string.pref_shortcut_hold_edge_bottom_up_key,
        R.string.pref_shortcut_hold_edge_bottom_up_default),
    HOLD_EDGE_SWIPE_RIGHT_FROM_LEFT(
        GestureManifold.GESTURE_HOLD_EDGE_SWIPE_RIGHT_FROM_LEFT,
        MULTI_FINGER,
        R.string.pref_shortcut_hold_edge_left_right_key,
        R.string.pref_shortcut_hold_edge_left_right_default),
    HOLD_EDGE_SWIPE_LEFT_FROM_RIGHT(
        GestureManifold.GESTURE_HOLD_EDGE_SWIPE_LEFT_FROM_RIGHT,
        MULTI_FINGER,
        R.string.pref_shortcut_hold_edge_right_left_key,
        R.string.pref_shortcut_hold_edge_right_left_default),
    HOLD_EDGE_SWIPE_UP_ALONG_LEFT(
        GestureManifold.GESTURE_HOLD_EDGE_SWIPE_UP_ALONG_LEFT,
        MULTI_FINGER,
        R.string.pref_shortcut_hold_edge_along_left_up_key,
        R.string.pref_shortcut_hold_edge_along_left_up_default),
    HOLD_EDGE_SWIPE_DOWN_ALONG_LEFT(
        GestureManifold.GESTURE_HOLD_EDGE_SWIPE_DOWN_ALONG_LEFT,
        MULTI_FINGER,
        R.string.pref_shortcut_hold_edge_along_left_down_key,
        R.string.pref_shortcut_hold_edge_along_left_down_default),
    HOLD_EDGE_SWIPE_UP_ALONG_RIGHT(
        GestureManifold.GESTURE_HOLD_EDGE_SWIPE_UP_ALONG_RIGHT,
        MULTI_FINGER,
        R.string.pref_shortcut_hold_edge_along_right_up_key,
        R.string.pref_shortcut_hold_edge_along_right_up_default),
    HOLD_EDGE_SWIPE_DOWN_ALONG_RIGHT(
        GestureManifold.GESTURE_HOLD_EDGE_SWIPE_DOWN_ALONG_RIGHT,
        MULTI_FINGER,
        R.string.pref_shortcut_hold_edge_along_right_down_key,
        R.string.pref_shortcut_hold_edge_along_right_down_default),
    HOLD_EDGE_SWIPE_LEFT_ALONG_TOP(
        GestureManifold.GESTURE_HOLD_EDGE_SWIPE_LEFT_ALONG_TOP,
        MULTI_FINGER,
        R.string.pref_shortcut_hold_edge_along_top_left_key,
        R.string.pref_shortcut_hold_edge_along_top_left_default),
    HOLD_EDGE_SWIPE_RIGHT_ALONG_TOP(
        GestureManifold.GESTURE_HOLD_EDGE_SWIPE_RIGHT_ALONG_TOP,
        MULTI_FINGER,
        R.string.pref_shortcut_hold_edge_along_top_right_key,
        R.string.pref_shortcut_hold_edge_along_top_right_default),
    HOLD_EDGE_SWIPE_LEFT_ALONG_BOTTOM(
        GestureManifold.GESTURE_HOLD_EDGE_SWIPE_LEFT_ALONG_BOTTOM,
        MULTI_FINGER,
        R.string.pref_shortcut_hold_edge_along_bottom_left_key,
        R.string.pref_shortcut_hold_edge_along_bottom_left_default),
    HOLD_EDGE_SWIPE_RIGHT_ALONG_BOTTOM(
        GestureManifold.GESTURE_HOLD_EDGE_SWIPE_RIGHT_ALONG_BOTTOM,
        MULTI_FINGER,
        R.string.pref_shortcut_hold_edge_along_bottom_right_key,
        R.string.pref_shortcut_hold_edge_along_bottom_right_default),
    HOLD_CORNER_TOP_LEFT_TAP(
        GestureManifold.GESTURE_HOLD_CORNER_TOP_LEFT_TAP,
        MULTI_FINGER,
        R.string.pref_shortcut_hold_corner_top_left_tap_key,
        R.string.pref_shortcut_hold_corner_top_left_tap_default),
    HOLD_CORNER_TOP_LEFT_DOUBLE_TAP(
        GestureManifold.GESTURE_HOLD_CORNER_TOP_LEFT_DOUBLE_TAP,
        MULTI_FINGER,
        R.string.pref_shortcut_hold_corner_top_left_double_tap_key,
        R.string.pref_shortcut_hold_corner_top_left_double_tap_default),
    HOLD_CORNER_TOP_LEFT_TRIPLE_TAP(
        GestureManifold.GESTURE_HOLD_CORNER_TOP_LEFT_TRIPLE_TAP,
        MULTI_FINGER,
        R.string.pref_shortcut_hold_corner_top_left_triple_tap_key,
        R.string.pref_shortcut_hold_corner_top_left_triple_tap_default),
    HOLD_CORNER_TOP_RIGHT_TAP(
        GestureManifold.GESTURE_HOLD_CORNER_TOP_RIGHT_TAP,
        MULTI_FINGER,
        R.string.pref_shortcut_hold_corner_top_right_tap_key,
        R.string.pref_shortcut_hold_corner_top_right_tap_default),
    HOLD_CORNER_TOP_RIGHT_DOUBLE_TAP(
        GestureManifold.GESTURE_HOLD_CORNER_TOP_RIGHT_DOUBLE_TAP,
        MULTI_FINGER,
        R.string.pref_shortcut_hold_corner_top_right_double_tap_key,
        R.string.pref_shortcut_hold_corner_top_right_double_tap_default),
    HOLD_CORNER_TOP_RIGHT_TRIPLE_TAP(
        GestureManifold.GESTURE_HOLD_CORNER_TOP_RIGHT_TRIPLE_TAP,
        MULTI_FINGER,
        R.string.pref_shortcut_hold_corner_top_right_triple_tap_key,
        R.string.pref_shortcut_hold_corner_top_right_triple_tap_default),
    HOLD_CORNER_BOTTOM_LEFT_TAP(
        GestureManifold.GESTURE_HOLD_CORNER_BOTTOM_LEFT_TAP,
        MULTI_FINGER,
        R.string.pref_shortcut_hold_corner_bottom_left_tap_key,
        R.string.pref_shortcut_hold_corner_bottom_left_tap_default),
    HOLD_CORNER_BOTTOM_LEFT_DOUBLE_TAP(
        GestureManifold.GESTURE_HOLD_CORNER_BOTTOM_LEFT_DOUBLE_TAP,
        MULTI_FINGER,
        R.string.pref_shortcut_hold_corner_bottom_left_double_tap_key,
        R.string.pref_shortcut_hold_corner_bottom_left_double_tap_default),
    HOLD_CORNER_BOTTOM_LEFT_TRIPLE_TAP(
        GestureManifold.GESTURE_HOLD_CORNER_BOTTOM_LEFT_TRIPLE_TAP,
        MULTI_FINGER,
        R.string.pref_shortcut_hold_corner_bottom_left_triple_tap_key,
        R.string.pref_shortcut_hold_corner_bottom_left_triple_tap_default),
    HOLD_CORNER_BOTTOM_RIGHT_TAP(
        GestureManifold.GESTURE_HOLD_CORNER_BOTTOM_RIGHT_TAP,
        MULTI_FINGER,
        R.string.pref_shortcut_hold_corner_bottom_right_tap_key,
        R.string.pref_shortcut_hold_corner_bottom_right_tap_default),
    HOLD_CORNER_BOTTOM_RIGHT_DOUBLE_TAP(
        GestureManifold.GESTURE_HOLD_CORNER_BOTTOM_RIGHT_DOUBLE_TAP,
        MULTI_FINGER,
        R.string.pref_shortcut_hold_corner_bottom_right_double_tap_key,
        R.string.pref_shortcut_hold_corner_bottom_right_double_tap_default),
    HOLD_CORNER_BOTTOM_RIGHT_TRIPLE_TAP(
        GestureManifold.GESTURE_HOLD_CORNER_BOTTOM_RIGHT_TRIPLE_TAP,
        MULTI_FINGER,
        R.string.pref_shortcut_hold_corner_bottom_right_triple_tap_key,
        R.string.pref_shortcut_hold_corner_bottom_right_triple_tap_default),
    HOLD_2_FINGER_ROTATE_CLOCKWISE(
        GestureManifold.GESTURE_HOLD_2_FINGER_ROTATE_CLOCKWISE,
        MULTI_FINGER,
        R.string.pref_shortcut_hold_2finger_rotate_clockwise_key,
        R.string.pref_shortcut_hold_2finger_rotate_clockwise_default),
    HOLD_2_FINGER_ROTATE_COUNTERCLOCKWISE(
        GestureManifold.GESTURE_HOLD_2_FINGER_ROTATE_COUNTERCLOCKWISE,
        MULTI_FINGER,
        R.string.pref_shortcut_hold_2finger_rotate_counterclockwise_key,
        R.string.pref_shortcut_hold_2finger_rotate_counterclockwise_default),
    // The same, with the finger held in a half or a quarter of the screen.
    HOLD_TOP_HALF_1_FINGER_TAP(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_HALF, GestureManifold.GESTURE_HOLD_1_FINGER_TAP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_half_1finger_1tap_key,
        R.string.pref_shortcut_hold_top_half_1finger_1tap_default),
    HOLD_TOP_HALF_1_FINGER_DOUBLE_TAP(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_HALF, GestureManifold.GESTURE_HOLD_1_FINGER_DOUBLE_TAP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_half_1finger_2tap_key,
        R.string.pref_shortcut_hold_top_half_1finger_2tap_default),
    HOLD_TOP_HALF_1_FINGER_TRIPLE_TAP(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_HALF, GestureManifold.GESTURE_HOLD_1_FINGER_TRIPLE_TAP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_half_1finger_3tap_key,
        R.string.pref_shortcut_hold_top_half_1finger_3tap_default),
    HOLD_TOP_HALF_1_FINGER_SWIPE_UP(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_HALF, GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_UP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_half_1finger_swipe_up_key,
        R.string.pref_shortcut_hold_top_half_1finger_swipe_up_default),
    HOLD_TOP_HALF_1_FINGER_SWIPE_DOWN(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_HALF, GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_DOWN),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_half_1finger_swipe_down_key,
        R.string.pref_shortcut_hold_top_half_1finger_swipe_down_default),
    HOLD_TOP_HALF_1_FINGER_SWIPE_LEFT(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_HALF, GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_LEFT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_half_1finger_swipe_left_key,
        R.string.pref_shortcut_hold_top_half_1finger_swipe_left_default),
    HOLD_TOP_HALF_1_FINGER_SWIPE_RIGHT(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_HALF, GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_RIGHT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_half_1finger_swipe_right_key,
        R.string.pref_shortcut_hold_top_half_1finger_swipe_right_default),
    HOLD_TOP_HALF_1_FINGER_SWIPE_UP_AND_DOWN(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_HALF, GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_UP_AND_DOWN),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_half_1finger_swipe_up_and_down_key,
        R.string.pref_shortcut_hold_top_half_1finger_swipe_up_and_down_default),
    HOLD_TOP_HALF_1_FINGER_SWIPE_DOWN_AND_UP(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_HALF, GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_DOWN_AND_UP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_half_1finger_swipe_down_and_up_key,
        R.string.pref_shortcut_hold_top_half_1finger_swipe_down_and_up_default),
    HOLD_TOP_HALF_1_FINGER_SWIPE_LEFT_AND_RIGHT(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_HALF, GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_LEFT_AND_RIGHT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_half_1finger_swipe_left_and_right_key,
        R.string.pref_shortcut_hold_top_half_1finger_swipe_left_and_right_default),
    HOLD_TOP_HALF_1_FINGER_SWIPE_RIGHT_AND_LEFT(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_HALF, GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_RIGHT_AND_LEFT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_half_1finger_swipe_right_and_left_key,
        R.string.pref_shortcut_hold_top_half_1finger_swipe_right_and_left_default),
    HOLD_TOP_HALF_1_FINGER_SWIPE_UP_AND_LEFT(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_HALF, GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_UP_AND_LEFT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_half_1finger_swipe_up_and_left_key,
        R.string.pref_shortcut_hold_top_half_1finger_swipe_up_and_left_default),
    HOLD_TOP_HALF_1_FINGER_SWIPE_UP_AND_RIGHT(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_HALF, GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_UP_AND_RIGHT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_half_1finger_swipe_up_and_right_key,
        R.string.pref_shortcut_hold_top_half_1finger_swipe_up_and_right_default),
    HOLD_TOP_HALF_1_FINGER_SWIPE_DOWN_AND_LEFT(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_HALF, GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_DOWN_AND_LEFT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_half_1finger_swipe_down_and_left_key,
        R.string.pref_shortcut_hold_top_half_1finger_swipe_down_and_left_default),
    HOLD_TOP_HALF_1_FINGER_SWIPE_DOWN_AND_RIGHT(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_HALF, GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_DOWN_AND_RIGHT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_half_1finger_swipe_down_and_right_key,
        R.string.pref_shortcut_hold_top_half_1finger_swipe_down_and_right_default),
    HOLD_TOP_HALF_1_FINGER_SWIPE_LEFT_AND_UP(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_HALF, GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_LEFT_AND_UP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_half_1finger_swipe_left_and_up_key,
        R.string.pref_shortcut_hold_top_half_1finger_swipe_left_and_up_default),
    HOLD_TOP_HALF_1_FINGER_SWIPE_LEFT_AND_DOWN(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_HALF, GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_LEFT_AND_DOWN),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_half_1finger_swipe_left_and_down_key,
        R.string.pref_shortcut_hold_top_half_1finger_swipe_left_and_down_default),
    HOLD_TOP_HALF_1_FINGER_SWIPE_RIGHT_AND_UP(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_HALF, GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_RIGHT_AND_UP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_half_1finger_swipe_right_and_up_key,
        R.string.pref_shortcut_hold_top_half_1finger_swipe_right_and_up_default),
    HOLD_TOP_HALF_1_FINGER_SWIPE_RIGHT_AND_DOWN(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_HALF, GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_RIGHT_AND_DOWN),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_half_1finger_swipe_right_and_down_key,
        R.string.pref_shortcut_hold_top_half_1finger_swipe_right_and_down_default),
    HOLD_TOP_HALF_2_FINGER_TAP(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_HALF, GestureManifold.GESTURE_HOLD_2_FINGER_TAP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_half_2finger_1tap_key,
        R.string.pref_shortcut_hold_top_half_2finger_1tap_default),
    HOLD_TOP_HALF_2_FINGER_DOUBLE_TAP(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_HALF, GestureManifold.GESTURE_HOLD_2_FINGER_DOUBLE_TAP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_half_2finger_2tap_key,
        R.string.pref_shortcut_hold_top_half_2finger_2tap_default),
    HOLD_TOP_HALF_2_FINGER_TRIPLE_TAP(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_HALF, GestureManifold.GESTURE_HOLD_2_FINGER_TRIPLE_TAP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_half_2finger_3tap_key,
        R.string.pref_shortcut_hold_top_half_2finger_3tap_default),
    HOLD_TOP_HALF_2_FINGER_SWIPE_UP(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_HALF, GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_UP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_half_2finger_swipe_up_key,
        R.string.pref_shortcut_hold_top_half_2finger_swipe_up_default),
    HOLD_TOP_HALF_2_FINGER_SWIPE_DOWN(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_HALF, GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_DOWN),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_half_2finger_swipe_down_key,
        R.string.pref_shortcut_hold_top_half_2finger_swipe_down_default),
    HOLD_TOP_HALF_2_FINGER_SWIPE_LEFT(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_HALF, GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_LEFT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_half_2finger_swipe_left_key,
        R.string.pref_shortcut_hold_top_half_2finger_swipe_left_default),
    HOLD_TOP_HALF_2_FINGER_SWIPE_RIGHT(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_HALF, GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_RIGHT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_half_2finger_swipe_right_key,
        R.string.pref_shortcut_hold_top_half_2finger_swipe_right_default),
    HOLD_TOP_HALF_2_FINGER_SWIPE_UP_AND_DOWN(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_HALF, GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_UP_AND_DOWN),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_half_2finger_swipe_up_and_down_key,
        R.string.pref_shortcut_hold_top_half_2finger_swipe_up_and_down_default),
    HOLD_TOP_HALF_2_FINGER_SWIPE_DOWN_AND_UP(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_HALF, GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_DOWN_AND_UP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_half_2finger_swipe_down_and_up_key,
        R.string.pref_shortcut_hold_top_half_2finger_swipe_down_and_up_default),
    HOLD_TOP_HALF_2_FINGER_SWIPE_LEFT_AND_RIGHT(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_HALF, GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_LEFT_AND_RIGHT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_half_2finger_swipe_left_and_right_key,
        R.string.pref_shortcut_hold_top_half_2finger_swipe_left_and_right_default),
    HOLD_TOP_HALF_2_FINGER_SWIPE_RIGHT_AND_LEFT(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_HALF, GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_RIGHT_AND_LEFT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_half_2finger_swipe_right_and_left_key,
        R.string.pref_shortcut_hold_top_half_2finger_swipe_right_and_left_default),
    HOLD_TOP_HALF_2_FINGER_SWIPE_UP_AND_LEFT(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_HALF, GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_UP_AND_LEFT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_half_2finger_swipe_up_and_left_key,
        R.string.pref_shortcut_hold_top_half_2finger_swipe_up_and_left_default),
    HOLD_TOP_HALF_2_FINGER_SWIPE_UP_AND_RIGHT(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_HALF, GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_UP_AND_RIGHT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_half_2finger_swipe_up_and_right_key,
        R.string.pref_shortcut_hold_top_half_2finger_swipe_up_and_right_default),
    HOLD_TOP_HALF_2_FINGER_SWIPE_DOWN_AND_LEFT(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_HALF, GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_DOWN_AND_LEFT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_half_2finger_swipe_down_and_left_key,
        R.string.pref_shortcut_hold_top_half_2finger_swipe_down_and_left_default),
    HOLD_TOP_HALF_2_FINGER_SWIPE_DOWN_AND_RIGHT(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_HALF, GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_DOWN_AND_RIGHT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_half_2finger_swipe_down_and_right_key,
        R.string.pref_shortcut_hold_top_half_2finger_swipe_down_and_right_default),
    HOLD_TOP_HALF_2_FINGER_SWIPE_LEFT_AND_UP(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_HALF, GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_LEFT_AND_UP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_half_2finger_swipe_left_and_up_key,
        R.string.pref_shortcut_hold_top_half_2finger_swipe_left_and_up_default),
    HOLD_TOP_HALF_2_FINGER_SWIPE_LEFT_AND_DOWN(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_HALF, GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_LEFT_AND_DOWN),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_half_2finger_swipe_left_and_down_key,
        R.string.pref_shortcut_hold_top_half_2finger_swipe_left_and_down_default),
    HOLD_TOP_HALF_2_FINGER_SWIPE_RIGHT_AND_UP(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_HALF, GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_RIGHT_AND_UP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_half_2finger_swipe_right_and_up_key,
        R.string.pref_shortcut_hold_top_half_2finger_swipe_right_and_up_default),
    HOLD_TOP_HALF_2_FINGER_SWIPE_RIGHT_AND_DOWN(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_HALF, GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_RIGHT_AND_DOWN),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_half_2finger_swipe_right_and_down_key,
        R.string.pref_shortcut_hold_top_half_2finger_swipe_right_and_down_default),
    HOLD_TOP_HALF_3_FINGER_TAP(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_HALF, GestureManifold.GESTURE_HOLD_3_FINGER_TAP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_half_3finger_1tap_key,
        R.string.pref_shortcut_hold_top_half_3finger_1tap_default),
    HOLD_TOP_HALF_3_FINGER_DOUBLE_TAP(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_HALF, GestureManifold.GESTURE_HOLD_3_FINGER_DOUBLE_TAP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_half_3finger_2tap_key,
        R.string.pref_shortcut_hold_top_half_3finger_2tap_default),
    HOLD_TOP_HALF_3_FINGER_TRIPLE_TAP(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_HALF, GestureManifold.GESTURE_HOLD_3_FINGER_TRIPLE_TAP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_half_3finger_3tap_key,
        R.string.pref_shortcut_hold_top_half_3finger_3tap_default),
    HOLD_TOP_HALF_3_FINGER_SWIPE_UP(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_HALF, GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_UP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_half_3finger_swipe_up_key,
        R.string.pref_shortcut_hold_top_half_3finger_swipe_up_default),
    HOLD_TOP_HALF_3_FINGER_SWIPE_DOWN(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_HALF, GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_DOWN),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_half_3finger_swipe_down_key,
        R.string.pref_shortcut_hold_top_half_3finger_swipe_down_default),
    HOLD_TOP_HALF_3_FINGER_SWIPE_LEFT(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_HALF, GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_LEFT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_half_3finger_swipe_left_key,
        R.string.pref_shortcut_hold_top_half_3finger_swipe_left_default),
    HOLD_TOP_HALF_3_FINGER_SWIPE_RIGHT(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_HALF, GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_RIGHT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_half_3finger_swipe_right_key,
        R.string.pref_shortcut_hold_top_half_3finger_swipe_right_default),
    HOLD_TOP_HALF_3_FINGER_SWIPE_UP_AND_DOWN(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_HALF, GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_UP_AND_DOWN),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_half_3finger_swipe_up_and_down_key,
        R.string.pref_shortcut_hold_top_half_3finger_swipe_up_and_down_default),
    HOLD_TOP_HALF_3_FINGER_SWIPE_DOWN_AND_UP(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_HALF, GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_DOWN_AND_UP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_half_3finger_swipe_down_and_up_key,
        R.string.pref_shortcut_hold_top_half_3finger_swipe_down_and_up_default),
    HOLD_TOP_HALF_3_FINGER_SWIPE_LEFT_AND_RIGHT(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_HALF, GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_LEFT_AND_RIGHT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_half_3finger_swipe_left_and_right_key,
        R.string.pref_shortcut_hold_top_half_3finger_swipe_left_and_right_default),
    HOLD_TOP_HALF_3_FINGER_SWIPE_RIGHT_AND_LEFT(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_HALF, GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_RIGHT_AND_LEFT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_half_3finger_swipe_right_and_left_key,
        R.string.pref_shortcut_hold_top_half_3finger_swipe_right_and_left_default),
    HOLD_TOP_HALF_3_FINGER_SWIPE_UP_AND_LEFT(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_HALF, GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_UP_AND_LEFT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_half_3finger_swipe_up_and_left_key,
        R.string.pref_shortcut_hold_top_half_3finger_swipe_up_and_left_default),
    HOLD_TOP_HALF_3_FINGER_SWIPE_UP_AND_RIGHT(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_HALF, GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_UP_AND_RIGHT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_half_3finger_swipe_up_and_right_key,
        R.string.pref_shortcut_hold_top_half_3finger_swipe_up_and_right_default),
    HOLD_TOP_HALF_3_FINGER_SWIPE_DOWN_AND_LEFT(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_HALF, GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_DOWN_AND_LEFT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_half_3finger_swipe_down_and_left_key,
        R.string.pref_shortcut_hold_top_half_3finger_swipe_down_and_left_default),
    HOLD_TOP_HALF_3_FINGER_SWIPE_DOWN_AND_RIGHT(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_HALF, GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_DOWN_AND_RIGHT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_half_3finger_swipe_down_and_right_key,
        R.string.pref_shortcut_hold_top_half_3finger_swipe_down_and_right_default),
    HOLD_TOP_HALF_3_FINGER_SWIPE_LEFT_AND_UP(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_HALF, GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_LEFT_AND_UP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_half_3finger_swipe_left_and_up_key,
        R.string.pref_shortcut_hold_top_half_3finger_swipe_left_and_up_default),
    HOLD_TOP_HALF_3_FINGER_SWIPE_LEFT_AND_DOWN(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_HALF, GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_LEFT_AND_DOWN),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_half_3finger_swipe_left_and_down_key,
        R.string.pref_shortcut_hold_top_half_3finger_swipe_left_and_down_default),
    HOLD_TOP_HALF_3_FINGER_SWIPE_RIGHT_AND_UP(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_HALF, GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_RIGHT_AND_UP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_half_3finger_swipe_right_and_up_key,
        R.string.pref_shortcut_hold_top_half_3finger_swipe_right_and_up_default),
    HOLD_TOP_HALF_3_FINGER_SWIPE_RIGHT_AND_DOWN(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_HALF, GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_RIGHT_AND_DOWN),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_half_3finger_swipe_right_and_down_key,
        R.string.pref_shortcut_hold_top_half_3finger_swipe_right_and_down_default),
    HOLD_TOP_HALF_EDGE_SWIPE_DOWN_FROM_TOP(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_HALF, GestureManifold.GESTURE_HOLD_EDGE_SWIPE_DOWN_FROM_TOP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_half_edge_top_down_key,
        R.string.pref_shortcut_hold_top_half_edge_top_down_default),
    HOLD_TOP_HALF_EDGE_SWIPE_UP_FROM_BOTTOM(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_HALF, GestureManifold.GESTURE_HOLD_EDGE_SWIPE_UP_FROM_BOTTOM),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_half_edge_bottom_up_key,
        R.string.pref_shortcut_hold_top_half_edge_bottom_up_default),
    HOLD_TOP_HALF_EDGE_SWIPE_RIGHT_FROM_LEFT(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_HALF, GestureManifold.GESTURE_HOLD_EDGE_SWIPE_RIGHT_FROM_LEFT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_half_edge_left_right_key,
        R.string.pref_shortcut_hold_top_half_edge_left_right_default),
    HOLD_TOP_HALF_EDGE_SWIPE_LEFT_FROM_RIGHT(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_HALF, GestureManifold.GESTURE_HOLD_EDGE_SWIPE_LEFT_FROM_RIGHT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_half_edge_right_left_key,
        R.string.pref_shortcut_hold_top_half_edge_right_left_default),
    HOLD_TOP_HALF_EDGE_SWIPE_UP_ALONG_LEFT(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_HALF, GestureManifold.GESTURE_HOLD_EDGE_SWIPE_UP_ALONG_LEFT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_half_edge_along_left_up_key,
        R.string.pref_shortcut_hold_top_half_edge_along_left_up_default),
    HOLD_TOP_HALF_EDGE_SWIPE_DOWN_ALONG_LEFT(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_HALF, GestureManifold.GESTURE_HOLD_EDGE_SWIPE_DOWN_ALONG_LEFT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_half_edge_along_left_down_key,
        R.string.pref_shortcut_hold_top_half_edge_along_left_down_default),
    HOLD_TOP_HALF_EDGE_SWIPE_UP_ALONG_RIGHT(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_HALF, GestureManifold.GESTURE_HOLD_EDGE_SWIPE_UP_ALONG_RIGHT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_half_edge_along_right_up_key,
        R.string.pref_shortcut_hold_top_half_edge_along_right_up_default),
    HOLD_TOP_HALF_EDGE_SWIPE_DOWN_ALONG_RIGHT(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_HALF, GestureManifold.GESTURE_HOLD_EDGE_SWIPE_DOWN_ALONG_RIGHT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_half_edge_along_right_down_key,
        R.string.pref_shortcut_hold_top_half_edge_along_right_down_default),
    HOLD_TOP_HALF_EDGE_SWIPE_LEFT_ALONG_TOP(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_HALF, GestureManifold.GESTURE_HOLD_EDGE_SWIPE_LEFT_ALONG_TOP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_half_edge_along_top_left_key,
        R.string.pref_shortcut_hold_top_half_edge_along_top_left_default),
    HOLD_TOP_HALF_EDGE_SWIPE_RIGHT_ALONG_TOP(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_HALF, GestureManifold.GESTURE_HOLD_EDGE_SWIPE_RIGHT_ALONG_TOP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_half_edge_along_top_right_key,
        R.string.pref_shortcut_hold_top_half_edge_along_top_right_default),
    HOLD_TOP_HALF_EDGE_SWIPE_LEFT_ALONG_BOTTOM(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_HALF, GestureManifold.GESTURE_HOLD_EDGE_SWIPE_LEFT_ALONG_BOTTOM),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_half_edge_along_bottom_left_key,
        R.string.pref_shortcut_hold_top_half_edge_along_bottom_left_default),
    HOLD_TOP_HALF_EDGE_SWIPE_RIGHT_ALONG_BOTTOM(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_HALF, GestureManifold.GESTURE_HOLD_EDGE_SWIPE_RIGHT_ALONG_BOTTOM),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_half_edge_along_bottom_right_key,
        R.string.pref_shortcut_hold_top_half_edge_along_bottom_right_default),
    HOLD_TOP_HALF_CORNER_TOP_LEFT_TAP(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_HALF, GestureManifold.GESTURE_HOLD_CORNER_TOP_LEFT_TAP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_half_corner_top_left_tap_key,
        R.string.pref_shortcut_hold_top_half_corner_top_left_tap_default),
    HOLD_TOP_HALF_CORNER_TOP_LEFT_DOUBLE_TAP(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_HALF, GestureManifold.GESTURE_HOLD_CORNER_TOP_LEFT_DOUBLE_TAP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_half_corner_top_left_double_tap_key,
        R.string.pref_shortcut_hold_top_half_corner_top_left_double_tap_default),
    HOLD_TOP_HALF_CORNER_TOP_LEFT_TRIPLE_TAP(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_HALF, GestureManifold.GESTURE_HOLD_CORNER_TOP_LEFT_TRIPLE_TAP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_half_corner_top_left_triple_tap_key,
        R.string.pref_shortcut_hold_top_half_corner_top_left_triple_tap_default),
    HOLD_TOP_HALF_CORNER_TOP_RIGHT_TAP(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_HALF, GestureManifold.GESTURE_HOLD_CORNER_TOP_RIGHT_TAP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_half_corner_top_right_tap_key,
        R.string.pref_shortcut_hold_top_half_corner_top_right_tap_default),
    HOLD_TOP_HALF_CORNER_TOP_RIGHT_DOUBLE_TAP(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_HALF, GestureManifold.GESTURE_HOLD_CORNER_TOP_RIGHT_DOUBLE_TAP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_half_corner_top_right_double_tap_key,
        R.string.pref_shortcut_hold_top_half_corner_top_right_double_tap_default),
    HOLD_TOP_HALF_CORNER_TOP_RIGHT_TRIPLE_TAP(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_HALF, GestureManifold.GESTURE_HOLD_CORNER_TOP_RIGHT_TRIPLE_TAP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_half_corner_top_right_triple_tap_key,
        R.string.pref_shortcut_hold_top_half_corner_top_right_triple_tap_default),
    HOLD_TOP_HALF_CORNER_BOTTOM_LEFT_TAP(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_HALF, GestureManifold.GESTURE_HOLD_CORNER_BOTTOM_LEFT_TAP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_half_corner_bottom_left_tap_key,
        R.string.pref_shortcut_hold_top_half_corner_bottom_left_tap_default),
    HOLD_TOP_HALF_CORNER_BOTTOM_LEFT_DOUBLE_TAP(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_HALF, GestureManifold.GESTURE_HOLD_CORNER_BOTTOM_LEFT_DOUBLE_TAP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_half_corner_bottom_left_double_tap_key,
        R.string.pref_shortcut_hold_top_half_corner_bottom_left_double_tap_default),
    HOLD_TOP_HALF_CORNER_BOTTOM_LEFT_TRIPLE_TAP(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_HALF, GestureManifold.GESTURE_HOLD_CORNER_BOTTOM_LEFT_TRIPLE_TAP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_half_corner_bottom_left_triple_tap_key,
        R.string.pref_shortcut_hold_top_half_corner_bottom_left_triple_tap_default),
    HOLD_TOP_HALF_CORNER_BOTTOM_RIGHT_TAP(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_HALF, GestureManifold.GESTURE_HOLD_CORNER_BOTTOM_RIGHT_TAP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_half_corner_bottom_right_tap_key,
        R.string.pref_shortcut_hold_top_half_corner_bottom_right_tap_default),
    HOLD_TOP_HALF_CORNER_BOTTOM_RIGHT_DOUBLE_TAP(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_HALF, GestureManifold.GESTURE_HOLD_CORNER_BOTTOM_RIGHT_DOUBLE_TAP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_half_corner_bottom_right_double_tap_key,
        R.string.pref_shortcut_hold_top_half_corner_bottom_right_double_tap_default),
    HOLD_TOP_HALF_CORNER_BOTTOM_RIGHT_TRIPLE_TAP(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_HALF, GestureManifold.GESTURE_HOLD_CORNER_BOTTOM_RIGHT_TRIPLE_TAP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_half_corner_bottom_right_triple_tap_key,
        R.string.pref_shortcut_hold_top_half_corner_bottom_right_triple_tap_default),
    HOLD_TOP_HALF_2_FINGER_ROTATE_CLOCKWISE(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_HALF, GestureManifold.GESTURE_HOLD_2_FINGER_ROTATE_CLOCKWISE),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_half_2finger_rotate_clockwise_key,
        R.string.pref_shortcut_hold_top_half_2finger_rotate_clockwise_default),
    HOLD_TOP_HALF_2_FINGER_ROTATE_COUNTERCLOCKWISE(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_HALF, GestureManifold.GESTURE_HOLD_2_FINGER_ROTATE_COUNTERCLOCKWISE),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_half_2finger_rotate_counterclockwise_key,
        R.string.pref_shortcut_hold_top_half_2finger_rotate_counterclockwise_default),
    HOLD_BOTTOM_HALF_1_FINGER_TAP(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_HALF, GestureManifold.GESTURE_HOLD_1_FINGER_TAP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_half_1finger_1tap_key,
        R.string.pref_shortcut_hold_bottom_half_1finger_1tap_default),
    HOLD_BOTTOM_HALF_1_FINGER_DOUBLE_TAP(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_HALF, GestureManifold.GESTURE_HOLD_1_FINGER_DOUBLE_TAP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_half_1finger_2tap_key,
        R.string.pref_shortcut_hold_bottom_half_1finger_2tap_default),
    HOLD_BOTTOM_HALF_1_FINGER_TRIPLE_TAP(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_HALF, GestureManifold.GESTURE_HOLD_1_FINGER_TRIPLE_TAP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_half_1finger_3tap_key,
        R.string.pref_shortcut_hold_bottom_half_1finger_3tap_default),
    HOLD_BOTTOM_HALF_1_FINGER_SWIPE_UP(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_HALF, GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_UP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_half_1finger_swipe_up_key,
        R.string.pref_shortcut_hold_bottom_half_1finger_swipe_up_default),
    HOLD_BOTTOM_HALF_1_FINGER_SWIPE_DOWN(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_HALF, GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_DOWN),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_half_1finger_swipe_down_key,
        R.string.pref_shortcut_hold_bottom_half_1finger_swipe_down_default),
    HOLD_BOTTOM_HALF_1_FINGER_SWIPE_LEFT(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_HALF, GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_LEFT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_half_1finger_swipe_left_key,
        R.string.pref_shortcut_hold_bottom_half_1finger_swipe_left_default),
    HOLD_BOTTOM_HALF_1_FINGER_SWIPE_RIGHT(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_HALF, GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_RIGHT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_half_1finger_swipe_right_key,
        R.string.pref_shortcut_hold_bottom_half_1finger_swipe_right_default),
    HOLD_BOTTOM_HALF_1_FINGER_SWIPE_UP_AND_DOWN(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_HALF, GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_UP_AND_DOWN),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_half_1finger_swipe_up_and_down_key,
        R.string.pref_shortcut_hold_bottom_half_1finger_swipe_up_and_down_default),
    HOLD_BOTTOM_HALF_1_FINGER_SWIPE_DOWN_AND_UP(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_HALF, GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_DOWN_AND_UP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_half_1finger_swipe_down_and_up_key,
        R.string.pref_shortcut_hold_bottom_half_1finger_swipe_down_and_up_default),
    HOLD_BOTTOM_HALF_1_FINGER_SWIPE_LEFT_AND_RIGHT(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_HALF, GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_LEFT_AND_RIGHT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_half_1finger_swipe_left_and_right_key,
        R.string.pref_shortcut_hold_bottom_half_1finger_swipe_left_and_right_default),
    HOLD_BOTTOM_HALF_1_FINGER_SWIPE_RIGHT_AND_LEFT(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_HALF, GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_RIGHT_AND_LEFT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_half_1finger_swipe_right_and_left_key,
        R.string.pref_shortcut_hold_bottom_half_1finger_swipe_right_and_left_default),
    HOLD_BOTTOM_HALF_1_FINGER_SWIPE_UP_AND_LEFT(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_HALF, GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_UP_AND_LEFT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_half_1finger_swipe_up_and_left_key,
        R.string.pref_shortcut_hold_bottom_half_1finger_swipe_up_and_left_default),
    HOLD_BOTTOM_HALF_1_FINGER_SWIPE_UP_AND_RIGHT(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_HALF, GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_UP_AND_RIGHT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_half_1finger_swipe_up_and_right_key,
        R.string.pref_shortcut_hold_bottom_half_1finger_swipe_up_and_right_default),
    HOLD_BOTTOM_HALF_1_FINGER_SWIPE_DOWN_AND_LEFT(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_HALF, GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_DOWN_AND_LEFT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_half_1finger_swipe_down_and_left_key,
        R.string.pref_shortcut_hold_bottom_half_1finger_swipe_down_and_left_default),
    HOLD_BOTTOM_HALF_1_FINGER_SWIPE_DOWN_AND_RIGHT(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_HALF, GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_DOWN_AND_RIGHT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_half_1finger_swipe_down_and_right_key,
        R.string.pref_shortcut_hold_bottom_half_1finger_swipe_down_and_right_default),
    HOLD_BOTTOM_HALF_1_FINGER_SWIPE_LEFT_AND_UP(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_HALF, GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_LEFT_AND_UP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_half_1finger_swipe_left_and_up_key,
        R.string.pref_shortcut_hold_bottom_half_1finger_swipe_left_and_up_default),
    HOLD_BOTTOM_HALF_1_FINGER_SWIPE_LEFT_AND_DOWN(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_HALF, GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_LEFT_AND_DOWN),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_half_1finger_swipe_left_and_down_key,
        R.string.pref_shortcut_hold_bottom_half_1finger_swipe_left_and_down_default),
    HOLD_BOTTOM_HALF_1_FINGER_SWIPE_RIGHT_AND_UP(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_HALF, GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_RIGHT_AND_UP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_half_1finger_swipe_right_and_up_key,
        R.string.pref_shortcut_hold_bottom_half_1finger_swipe_right_and_up_default),
    HOLD_BOTTOM_HALF_1_FINGER_SWIPE_RIGHT_AND_DOWN(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_HALF, GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_RIGHT_AND_DOWN),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_half_1finger_swipe_right_and_down_key,
        R.string.pref_shortcut_hold_bottom_half_1finger_swipe_right_and_down_default),
    HOLD_BOTTOM_HALF_2_FINGER_TAP(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_HALF, GestureManifold.GESTURE_HOLD_2_FINGER_TAP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_half_2finger_1tap_key,
        R.string.pref_shortcut_hold_bottom_half_2finger_1tap_default),
    HOLD_BOTTOM_HALF_2_FINGER_DOUBLE_TAP(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_HALF, GestureManifold.GESTURE_HOLD_2_FINGER_DOUBLE_TAP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_half_2finger_2tap_key,
        R.string.pref_shortcut_hold_bottom_half_2finger_2tap_default),
    HOLD_BOTTOM_HALF_2_FINGER_TRIPLE_TAP(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_HALF, GestureManifold.GESTURE_HOLD_2_FINGER_TRIPLE_TAP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_half_2finger_3tap_key,
        R.string.pref_shortcut_hold_bottom_half_2finger_3tap_default),
    HOLD_BOTTOM_HALF_2_FINGER_SWIPE_UP(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_HALF, GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_UP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_half_2finger_swipe_up_key,
        R.string.pref_shortcut_hold_bottom_half_2finger_swipe_up_default),
    HOLD_BOTTOM_HALF_2_FINGER_SWIPE_DOWN(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_HALF, GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_DOWN),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_half_2finger_swipe_down_key,
        R.string.pref_shortcut_hold_bottom_half_2finger_swipe_down_default),
    HOLD_BOTTOM_HALF_2_FINGER_SWIPE_LEFT(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_HALF, GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_LEFT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_half_2finger_swipe_left_key,
        R.string.pref_shortcut_hold_bottom_half_2finger_swipe_left_default),
    HOLD_BOTTOM_HALF_2_FINGER_SWIPE_RIGHT(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_HALF, GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_RIGHT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_half_2finger_swipe_right_key,
        R.string.pref_shortcut_hold_bottom_half_2finger_swipe_right_default),
    HOLD_BOTTOM_HALF_2_FINGER_SWIPE_UP_AND_DOWN(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_HALF, GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_UP_AND_DOWN),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_half_2finger_swipe_up_and_down_key,
        R.string.pref_shortcut_hold_bottom_half_2finger_swipe_up_and_down_default),
    HOLD_BOTTOM_HALF_2_FINGER_SWIPE_DOWN_AND_UP(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_HALF, GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_DOWN_AND_UP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_half_2finger_swipe_down_and_up_key,
        R.string.pref_shortcut_hold_bottom_half_2finger_swipe_down_and_up_default),
    HOLD_BOTTOM_HALF_2_FINGER_SWIPE_LEFT_AND_RIGHT(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_HALF, GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_LEFT_AND_RIGHT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_half_2finger_swipe_left_and_right_key,
        R.string.pref_shortcut_hold_bottom_half_2finger_swipe_left_and_right_default),
    HOLD_BOTTOM_HALF_2_FINGER_SWIPE_RIGHT_AND_LEFT(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_HALF, GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_RIGHT_AND_LEFT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_half_2finger_swipe_right_and_left_key,
        R.string.pref_shortcut_hold_bottom_half_2finger_swipe_right_and_left_default),
    HOLD_BOTTOM_HALF_2_FINGER_SWIPE_UP_AND_LEFT(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_HALF, GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_UP_AND_LEFT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_half_2finger_swipe_up_and_left_key,
        R.string.pref_shortcut_hold_bottom_half_2finger_swipe_up_and_left_default),
    HOLD_BOTTOM_HALF_2_FINGER_SWIPE_UP_AND_RIGHT(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_HALF, GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_UP_AND_RIGHT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_half_2finger_swipe_up_and_right_key,
        R.string.pref_shortcut_hold_bottom_half_2finger_swipe_up_and_right_default),
    HOLD_BOTTOM_HALF_2_FINGER_SWIPE_DOWN_AND_LEFT(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_HALF, GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_DOWN_AND_LEFT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_half_2finger_swipe_down_and_left_key,
        R.string.pref_shortcut_hold_bottom_half_2finger_swipe_down_and_left_default),
    HOLD_BOTTOM_HALF_2_FINGER_SWIPE_DOWN_AND_RIGHT(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_HALF, GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_DOWN_AND_RIGHT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_half_2finger_swipe_down_and_right_key,
        R.string.pref_shortcut_hold_bottom_half_2finger_swipe_down_and_right_default),
    HOLD_BOTTOM_HALF_2_FINGER_SWIPE_LEFT_AND_UP(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_HALF, GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_LEFT_AND_UP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_half_2finger_swipe_left_and_up_key,
        R.string.pref_shortcut_hold_bottom_half_2finger_swipe_left_and_up_default),
    HOLD_BOTTOM_HALF_2_FINGER_SWIPE_LEFT_AND_DOWN(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_HALF, GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_LEFT_AND_DOWN),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_half_2finger_swipe_left_and_down_key,
        R.string.pref_shortcut_hold_bottom_half_2finger_swipe_left_and_down_default),
    HOLD_BOTTOM_HALF_2_FINGER_SWIPE_RIGHT_AND_UP(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_HALF, GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_RIGHT_AND_UP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_half_2finger_swipe_right_and_up_key,
        R.string.pref_shortcut_hold_bottom_half_2finger_swipe_right_and_up_default),
    HOLD_BOTTOM_HALF_2_FINGER_SWIPE_RIGHT_AND_DOWN(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_HALF, GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_RIGHT_AND_DOWN),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_half_2finger_swipe_right_and_down_key,
        R.string.pref_shortcut_hold_bottom_half_2finger_swipe_right_and_down_default),
    HOLD_BOTTOM_HALF_3_FINGER_TAP(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_HALF, GestureManifold.GESTURE_HOLD_3_FINGER_TAP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_half_3finger_1tap_key,
        R.string.pref_shortcut_hold_bottom_half_3finger_1tap_default),
    HOLD_BOTTOM_HALF_3_FINGER_DOUBLE_TAP(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_HALF, GestureManifold.GESTURE_HOLD_3_FINGER_DOUBLE_TAP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_half_3finger_2tap_key,
        R.string.pref_shortcut_hold_bottom_half_3finger_2tap_default),
    HOLD_BOTTOM_HALF_3_FINGER_TRIPLE_TAP(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_HALF, GestureManifold.GESTURE_HOLD_3_FINGER_TRIPLE_TAP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_half_3finger_3tap_key,
        R.string.pref_shortcut_hold_bottom_half_3finger_3tap_default),
    HOLD_BOTTOM_HALF_3_FINGER_SWIPE_UP(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_HALF, GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_UP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_half_3finger_swipe_up_key,
        R.string.pref_shortcut_hold_bottom_half_3finger_swipe_up_default),
    HOLD_BOTTOM_HALF_3_FINGER_SWIPE_DOWN(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_HALF, GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_DOWN),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_half_3finger_swipe_down_key,
        R.string.pref_shortcut_hold_bottom_half_3finger_swipe_down_default),
    HOLD_BOTTOM_HALF_3_FINGER_SWIPE_LEFT(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_HALF, GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_LEFT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_half_3finger_swipe_left_key,
        R.string.pref_shortcut_hold_bottom_half_3finger_swipe_left_default),
    HOLD_BOTTOM_HALF_3_FINGER_SWIPE_RIGHT(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_HALF, GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_RIGHT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_half_3finger_swipe_right_key,
        R.string.pref_shortcut_hold_bottom_half_3finger_swipe_right_default),
    HOLD_BOTTOM_HALF_3_FINGER_SWIPE_UP_AND_DOWN(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_HALF, GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_UP_AND_DOWN),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_half_3finger_swipe_up_and_down_key,
        R.string.pref_shortcut_hold_bottom_half_3finger_swipe_up_and_down_default),
    HOLD_BOTTOM_HALF_3_FINGER_SWIPE_DOWN_AND_UP(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_HALF, GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_DOWN_AND_UP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_half_3finger_swipe_down_and_up_key,
        R.string.pref_shortcut_hold_bottom_half_3finger_swipe_down_and_up_default),
    HOLD_BOTTOM_HALF_3_FINGER_SWIPE_LEFT_AND_RIGHT(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_HALF, GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_LEFT_AND_RIGHT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_half_3finger_swipe_left_and_right_key,
        R.string.pref_shortcut_hold_bottom_half_3finger_swipe_left_and_right_default),
    HOLD_BOTTOM_HALF_3_FINGER_SWIPE_RIGHT_AND_LEFT(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_HALF, GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_RIGHT_AND_LEFT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_half_3finger_swipe_right_and_left_key,
        R.string.pref_shortcut_hold_bottom_half_3finger_swipe_right_and_left_default),
    HOLD_BOTTOM_HALF_3_FINGER_SWIPE_UP_AND_LEFT(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_HALF, GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_UP_AND_LEFT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_half_3finger_swipe_up_and_left_key,
        R.string.pref_shortcut_hold_bottom_half_3finger_swipe_up_and_left_default),
    HOLD_BOTTOM_HALF_3_FINGER_SWIPE_UP_AND_RIGHT(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_HALF, GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_UP_AND_RIGHT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_half_3finger_swipe_up_and_right_key,
        R.string.pref_shortcut_hold_bottom_half_3finger_swipe_up_and_right_default),
    HOLD_BOTTOM_HALF_3_FINGER_SWIPE_DOWN_AND_LEFT(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_HALF, GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_DOWN_AND_LEFT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_half_3finger_swipe_down_and_left_key,
        R.string.pref_shortcut_hold_bottom_half_3finger_swipe_down_and_left_default),
    HOLD_BOTTOM_HALF_3_FINGER_SWIPE_DOWN_AND_RIGHT(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_HALF, GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_DOWN_AND_RIGHT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_half_3finger_swipe_down_and_right_key,
        R.string.pref_shortcut_hold_bottom_half_3finger_swipe_down_and_right_default),
    HOLD_BOTTOM_HALF_3_FINGER_SWIPE_LEFT_AND_UP(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_HALF, GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_LEFT_AND_UP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_half_3finger_swipe_left_and_up_key,
        R.string.pref_shortcut_hold_bottom_half_3finger_swipe_left_and_up_default),
    HOLD_BOTTOM_HALF_3_FINGER_SWIPE_LEFT_AND_DOWN(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_HALF, GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_LEFT_AND_DOWN),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_half_3finger_swipe_left_and_down_key,
        R.string.pref_shortcut_hold_bottom_half_3finger_swipe_left_and_down_default),
    HOLD_BOTTOM_HALF_3_FINGER_SWIPE_RIGHT_AND_UP(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_HALF, GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_RIGHT_AND_UP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_half_3finger_swipe_right_and_up_key,
        R.string.pref_shortcut_hold_bottom_half_3finger_swipe_right_and_up_default),
    HOLD_BOTTOM_HALF_3_FINGER_SWIPE_RIGHT_AND_DOWN(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_HALF, GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_RIGHT_AND_DOWN),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_half_3finger_swipe_right_and_down_key,
        R.string.pref_shortcut_hold_bottom_half_3finger_swipe_right_and_down_default),
    HOLD_BOTTOM_HALF_EDGE_SWIPE_DOWN_FROM_TOP(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_HALF, GestureManifold.GESTURE_HOLD_EDGE_SWIPE_DOWN_FROM_TOP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_half_edge_top_down_key,
        R.string.pref_shortcut_hold_bottom_half_edge_top_down_default),
    HOLD_BOTTOM_HALF_EDGE_SWIPE_UP_FROM_BOTTOM(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_HALF, GestureManifold.GESTURE_HOLD_EDGE_SWIPE_UP_FROM_BOTTOM),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_half_edge_bottom_up_key,
        R.string.pref_shortcut_hold_bottom_half_edge_bottom_up_default),
    HOLD_BOTTOM_HALF_EDGE_SWIPE_RIGHT_FROM_LEFT(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_HALF, GestureManifold.GESTURE_HOLD_EDGE_SWIPE_RIGHT_FROM_LEFT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_half_edge_left_right_key,
        R.string.pref_shortcut_hold_bottom_half_edge_left_right_default),
    HOLD_BOTTOM_HALF_EDGE_SWIPE_LEFT_FROM_RIGHT(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_HALF, GestureManifold.GESTURE_HOLD_EDGE_SWIPE_LEFT_FROM_RIGHT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_half_edge_right_left_key,
        R.string.pref_shortcut_hold_bottom_half_edge_right_left_default),
    HOLD_BOTTOM_HALF_EDGE_SWIPE_UP_ALONG_LEFT(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_HALF, GestureManifold.GESTURE_HOLD_EDGE_SWIPE_UP_ALONG_LEFT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_half_edge_along_left_up_key,
        R.string.pref_shortcut_hold_bottom_half_edge_along_left_up_default),
    HOLD_BOTTOM_HALF_EDGE_SWIPE_DOWN_ALONG_LEFT(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_HALF, GestureManifold.GESTURE_HOLD_EDGE_SWIPE_DOWN_ALONG_LEFT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_half_edge_along_left_down_key,
        R.string.pref_shortcut_hold_bottom_half_edge_along_left_down_default),
    HOLD_BOTTOM_HALF_EDGE_SWIPE_UP_ALONG_RIGHT(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_HALF, GestureManifold.GESTURE_HOLD_EDGE_SWIPE_UP_ALONG_RIGHT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_half_edge_along_right_up_key,
        R.string.pref_shortcut_hold_bottom_half_edge_along_right_up_default),
    HOLD_BOTTOM_HALF_EDGE_SWIPE_DOWN_ALONG_RIGHT(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_HALF, GestureManifold.GESTURE_HOLD_EDGE_SWIPE_DOWN_ALONG_RIGHT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_half_edge_along_right_down_key,
        R.string.pref_shortcut_hold_bottom_half_edge_along_right_down_default),
    HOLD_BOTTOM_HALF_EDGE_SWIPE_LEFT_ALONG_TOP(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_HALF, GestureManifold.GESTURE_HOLD_EDGE_SWIPE_LEFT_ALONG_TOP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_half_edge_along_top_left_key,
        R.string.pref_shortcut_hold_bottom_half_edge_along_top_left_default),
    HOLD_BOTTOM_HALF_EDGE_SWIPE_RIGHT_ALONG_TOP(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_HALF, GestureManifold.GESTURE_HOLD_EDGE_SWIPE_RIGHT_ALONG_TOP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_half_edge_along_top_right_key,
        R.string.pref_shortcut_hold_bottom_half_edge_along_top_right_default),
    HOLD_BOTTOM_HALF_EDGE_SWIPE_LEFT_ALONG_BOTTOM(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_HALF, GestureManifold.GESTURE_HOLD_EDGE_SWIPE_LEFT_ALONG_BOTTOM),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_half_edge_along_bottom_left_key,
        R.string.pref_shortcut_hold_bottom_half_edge_along_bottom_left_default),
    HOLD_BOTTOM_HALF_EDGE_SWIPE_RIGHT_ALONG_BOTTOM(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_HALF, GestureManifold.GESTURE_HOLD_EDGE_SWIPE_RIGHT_ALONG_BOTTOM),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_half_edge_along_bottom_right_key,
        R.string.pref_shortcut_hold_bottom_half_edge_along_bottom_right_default),
    HOLD_BOTTOM_HALF_CORNER_TOP_LEFT_TAP(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_HALF, GestureManifold.GESTURE_HOLD_CORNER_TOP_LEFT_TAP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_half_corner_top_left_tap_key,
        R.string.pref_shortcut_hold_bottom_half_corner_top_left_tap_default),
    HOLD_BOTTOM_HALF_CORNER_TOP_LEFT_DOUBLE_TAP(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_HALF, GestureManifold.GESTURE_HOLD_CORNER_TOP_LEFT_DOUBLE_TAP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_half_corner_top_left_double_tap_key,
        R.string.pref_shortcut_hold_bottom_half_corner_top_left_double_tap_default),
    HOLD_BOTTOM_HALF_CORNER_TOP_LEFT_TRIPLE_TAP(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_HALF, GestureManifold.GESTURE_HOLD_CORNER_TOP_LEFT_TRIPLE_TAP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_half_corner_top_left_triple_tap_key,
        R.string.pref_shortcut_hold_bottom_half_corner_top_left_triple_tap_default),
    HOLD_BOTTOM_HALF_CORNER_TOP_RIGHT_TAP(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_HALF, GestureManifold.GESTURE_HOLD_CORNER_TOP_RIGHT_TAP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_half_corner_top_right_tap_key,
        R.string.pref_shortcut_hold_bottom_half_corner_top_right_tap_default),
    HOLD_BOTTOM_HALF_CORNER_TOP_RIGHT_DOUBLE_TAP(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_HALF, GestureManifold.GESTURE_HOLD_CORNER_TOP_RIGHT_DOUBLE_TAP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_half_corner_top_right_double_tap_key,
        R.string.pref_shortcut_hold_bottom_half_corner_top_right_double_tap_default),
    HOLD_BOTTOM_HALF_CORNER_TOP_RIGHT_TRIPLE_TAP(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_HALF, GestureManifold.GESTURE_HOLD_CORNER_TOP_RIGHT_TRIPLE_TAP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_half_corner_top_right_triple_tap_key,
        R.string.pref_shortcut_hold_bottom_half_corner_top_right_triple_tap_default),
    HOLD_BOTTOM_HALF_CORNER_BOTTOM_LEFT_TAP(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_HALF, GestureManifold.GESTURE_HOLD_CORNER_BOTTOM_LEFT_TAP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_half_corner_bottom_left_tap_key,
        R.string.pref_shortcut_hold_bottom_half_corner_bottom_left_tap_default),
    HOLD_BOTTOM_HALF_CORNER_BOTTOM_LEFT_DOUBLE_TAP(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_HALF, GestureManifold.GESTURE_HOLD_CORNER_BOTTOM_LEFT_DOUBLE_TAP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_half_corner_bottom_left_double_tap_key,
        R.string.pref_shortcut_hold_bottom_half_corner_bottom_left_double_tap_default),
    HOLD_BOTTOM_HALF_CORNER_BOTTOM_LEFT_TRIPLE_TAP(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_HALF, GestureManifold.GESTURE_HOLD_CORNER_BOTTOM_LEFT_TRIPLE_TAP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_half_corner_bottom_left_triple_tap_key,
        R.string.pref_shortcut_hold_bottom_half_corner_bottom_left_triple_tap_default),
    HOLD_BOTTOM_HALF_CORNER_BOTTOM_RIGHT_TAP(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_HALF, GestureManifold.GESTURE_HOLD_CORNER_BOTTOM_RIGHT_TAP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_half_corner_bottom_right_tap_key,
        R.string.pref_shortcut_hold_bottom_half_corner_bottom_right_tap_default),
    HOLD_BOTTOM_HALF_CORNER_BOTTOM_RIGHT_DOUBLE_TAP(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_HALF, GestureManifold.GESTURE_HOLD_CORNER_BOTTOM_RIGHT_DOUBLE_TAP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_half_corner_bottom_right_double_tap_key,
        R.string.pref_shortcut_hold_bottom_half_corner_bottom_right_double_tap_default),
    HOLD_BOTTOM_HALF_CORNER_BOTTOM_RIGHT_TRIPLE_TAP(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_HALF, GestureManifold.GESTURE_HOLD_CORNER_BOTTOM_RIGHT_TRIPLE_TAP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_half_corner_bottom_right_triple_tap_key,
        R.string.pref_shortcut_hold_bottom_half_corner_bottom_right_triple_tap_default),
    HOLD_BOTTOM_HALF_2_FINGER_ROTATE_CLOCKWISE(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_HALF, GestureManifold.GESTURE_HOLD_2_FINGER_ROTATE_CLOCKWISE),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_half_2finger_rotate_clockwise_key,
        R.string.pref_shortcut_hold_bottom_half_2finger_rotate_clockwise_default),
    HOLD_BOTTOM_HALF_2_FINGER_ROTATE_COUNTERCLOCKWISE(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_HALF, GestureManifold.GESTURE_HOLD_2_FINGER_ROTATE_COUNTERCLOCKWISE),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_half_2finger_rotate_counterclockwise_key,
        R.string.pref_shortcut_hold_bottom_half_2finger_rotate_counterclockwise_default),
    HOLD_LEFT_HALF_1_FINGER_TAP(
        HoldGestureIds.inZone(
            HoldGestureIds.LEFT_HALF, GestureManifold.GESTURE_HOLD_1_FINGER_TAP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_left_half_1finger_1tap_key,
        R.string.pref_shortcut_hold_left_half_1finger_1tap_default),
    HOLD_LEFT_HALF_1_FINGER_DOUBLE_TAP(
        HoldGestureIds.inZone(
            HoldGestureIds.LEFT_HALF, GestureManifold.GESTURE_HOLD_1_FINGER_DOUBLE_TAP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_left_half_1finger_2tap_key,
        R.string.pref_shortcut_hold_left_half_1finger_2tap_default),
    HOLD_LEFT_HALF_1_FINGER_TRIPLE_TAP(
        HoldGestureIds.inZone(
            HoldGestureIds.LEFT_HALF, GestureManifold.GESTURE_HOLD_1_FINGER_TRIPLE_TAP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_left_half_1finger_3tap_key,
        R.string.pref_shortcut_hold_left_half_1finger_3tap_default),
    HOLD_LEFT_HALF_1_FINGER_SWIPE_UP(
        HoldGestureIds.inZone(
            HoldGestureIds.LEFT_HALF, GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_UP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_left_half_1finger_swipe_up_key,
        R.string.pref_shortcut_hold_left_half_1finger_swipe_up_default),
    HOLD_LEFT_HALF_1_FINGER_SWIPE_DOWN(
        HoldGestureIds.inZone(
            HoldGestureIds.LEFT_HALF, GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_DOWN),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_left_half_1finger_swipe_down_key,
        R.string.pref_shortcut_hold_left_half_1finger_swipe_down_default),
    HOLD_LEFT_HALF_1_FINGER_SWIPE_LEFT(
        HoldGestureIds.inZone(
            HoldGestureIds.LEFT_HALF, GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_LEFT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_left_half_1finger_swipe_left_key,
        R.string.pref_shortcut_hold_left_half_1finger_swipe_left_default),
    HOLD_LEFT_HALF_1_FINGER_SWIPE_RIGHT(
        HoldGestureIds.inZone(
            HoldGestureIds.LEFT_HALF, GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_RIGHT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_left_half_1finger_swipe_right_key,
        R.string.pref_shortcut_hold_left_half_1finger_swipe_right_default),
    HOLD_LEFT_HALF_1_FINGER_SWIPE_UP_AND_DOWN(
        HoldGestureIds.inZone(
            HoldGestureIds.LEFT_HALF, GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_UP_AND_DOWN),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_left_half_1finger_swipe_up_and_down_key,
        R.string.pref_shortcut_hold_left_half_1finger_swipe_up_and_down_default),
    HOLD_LEFT_HALF_1_FINGER_SWIPE_DOWN_AND_UP(
        HoldGestureIds.inZone(
            HoldGestureIds.LEFT_HALF, GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_DOWN_AND_UP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_left_half_1finger_swipe_down_and_up_key,
        R.string.pref_shortcut_hold_left_half_1finger_swipe_down_and_up_default),
    HOLD_LEFT_HALF_1_FINGER_SWIPE_LEFT_AND_RIGHT(
        HoldGestureIds.inZone(
            HoldGestureIds.LEFT_HALF, GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_LEFT_AND_RIGHT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_left_half_1finger_swipe_left_and_right_key,
        R.string.pref_shortcut_hold_left_half_1finger_swipe_left_and_right_default),
    HOLD_LEFT_HALF_1_FINGER_SWIPE_RIGHT_AND_LEFT(
        HoldGestureIds.inZone(
            HoldGestureIds.LEFT_HALF, GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_RIGHT_AND_LEFT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_left_half_1finger_swipe_right_and_left_key,
        R.string.pref_shortcut_hold_left_half_1finger_swipe_right_and_left_default),
    HOLD_LEFT_HALF_1_FINGER_SWIPE_UP_AND_LEFT(
        HoldGestureIds.inZone(
            HoldGestureIds.LEFT_HALF, GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_UP_AND_LEFT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_left_half_1finger_swipe_up_and_left_key,
        R.string.pref_shortcut_hold_left_half_1finger_swipe_up_and_left_default),
    HOLD_LEFT_HALF_1_FINGER_SWIPE_UP_AND_RIGHT(
        HoldGestureIds.inZone(
            HoldGestureIds.LEFT_HALF, GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_UP_AND_RIGHT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_left_half_1finger_swipe_up_and_right_key,
        R.string.pref_shortcut_hold_left_half_1finger_swipe_up_and_right_default),
    HOLD_LEFT_HALF_1_FINGER_SWIPE_DOWN_AND_LEFT(
        HoldGestureIds.inZone(
            HoldGestureIds.LEFT_HALF, GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_DOWN_AND_LEFT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_left_half_1finger_swipe_down_and_left_key,
        R.string.pref_shortcut_hold_left_half_1finger_swipe_down_and_left_default),
    HOLD_LEFT_HALF_1_FINGER_SWIPE_DOWN_AND_RIGHT(
        HoldGestureIds.inZone(
            HoldGestureIds.LEFT_HALF, GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_DOWN_AND_RIGHT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_left_half_1finger_swipe_down_and_right_key,
        R.string.pref_shortcut_hold_left_half_1finger_swipe_down_and_right_default),
    HOLD_LEFT_HALF_1_FINGER_SWIPE_LEFT_AND_UP(
        HoldGestureIds.inZone(
            HoldGestureIds.LEFT_HALF, GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_LEFT_AND_UP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_left_half_1finger_swipe_left_and_up_key,
        R.string.pref_shortcut_hold_left_half_1finger_swipe_left_and_up_default),
    HOLD_LEFT_HALF_1_FINGER_SWIPE_LEFT_AND_DOWN(
        HoldGestureIds.inZone(
            HoldGestureIds.LEFT_HALF, GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_LEFT_AND_DOWN),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_left_half_1finger_swipe_left_and_down_key,
        R.string.pref_shortcut_hold_left_half_1finger_swipe_left_and_down_default),
    HOLD_LEFT_HALF_1_FINGER_SWIPE_RIGHT_AND_UP(
        HoldGestureIds.inZone(
            HoldGestureIds.LEFT_HALF, GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_RIGHT_AND_UP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_left_half_1finger_swipe_right_and_up_key,
        R.string.pref_shortcut_hold_left_half_1finger_swipe_right_and_up_default),
    HOLD_LEFT_HALF_1_FINGER_SWIPE_RIGHT_AND_DOWN(
        HoldGestureIds.inZone(
            HoldGestureIds.LEFT_HALF, GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_RIGHT_AND_DOWN),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_left_half_1finger_swipe_right_and_down_key,
        R.string.pref_shortcut_hold_left_half_1finger_swipe_right_and_down_default),
    HOLD_LEFT_HALF_2_FINGER_TAP(
        HoldGestureIds.inZone(
            HoldGestureIds.LEFT_HALF, GestureManifold.GESTURE_HOLD_2_FINGER_TAP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_left_half_2finger_1tap_key,
        R.string.pref_shortcut_hold_left_half_2finger_1tap_default),
    HOLD_LEFT_HALF_2_FINGER_DOUBLE_TAP(
        HoldGestureIds.inZone(
            HoldGestureIds.LEFT_HALF, GestureManifold.GESTURE_HOLD_2_FINGER_DOUBLE_TAP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_left_half_2finger_2tap_key,
        R.string.pref_shortcut_hold_left_half_2finger_2tap_default),
    HOLD_LEFT_HALF_2_FINGER_TRIPLE_TAP(
        HoldGestureIds.inZone(
            HoldGestureIds.LEFT_HALF, GestureManifold.GESTURE_HOLD_2_FINGER_TRIPLE_TAP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_left_half_2finger_3tap_key,
        R.string.pref_shortcut_hold_left_half_2finger_3tap_default),
    HOLD_LEFT_HALF_2_FINGER_SWIPE_UP(
        HoldGestureIds.inZone(
            HoldGestureIds.LEFT_HALF, GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_UP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_left_half_2finger_swipe_up_key,
        R.string.pref_shortcut_hold_left_half_2finger_swipe_up_default),
    HOLD_LEFT_HALF_2_FINGER_SWIPE_DOWN(
        HoldGestureIds.inZone(
            HoldGestureIds.LEFT_HALF, GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_DOWN),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_left_half_2finger_swipe_down_key,
        R.string.pref_shortcut_hold_left_half_2finger_swipe_down_default),
    HOLD_LEFT_HALF_2_FINGER_SWIPE_LEFT(
        HoldGestureIds.inZone(
            HoldGestureIds.LEFT_HALF, GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_LEFT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_left_half_2finger_swipe_left_key,
        R.string.pref_shortcut_hold_left_half_2finger_swipe_left_default),
    HOLD_LEFT_HALF_2_FINGER_SWIPE_RIGHT(
        HoldGestureIds.inZone(
            HoldGestureIds.LEFT_HALF, GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_RIGHT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_left_half_2finger_swipe_right_key,
        R.string.pref_shortcut_hold_left_half_2finger_swipe_right_default),
    HOLD_LEFT_HALF_2_FINGER_SWIPE_UP_AND_DOWN(
        HoldGestureIds.inZone(
            HoldGestureIds.LEFT_HALF, GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_UP_AND_DOWN),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_left_half_2finger_swipe_up_and_down_key,
        R.string.pref_shortcut_hold_left_half_2finger_swipe_up_and_down_default),
    HOLD_LEFT_HALF_2_FINGER_SWIPE_DOWN_AND_UP(
        HoldGestureIds.inZone(
            HoldGestureIds.LEFT_HALF, GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_DOWN_AND_UP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_left_half_2finger_swipe_down_and_up_key,
        R.string.pref_shortcut_hold_left_half_2finger_swipe_down_and_up_default),
    HOLD_LEFT_HALF_2_FINGER_SWIPE_LEFT_AND_RIGHT(
        HoldGestureIds.inZone(
            HoldGestureIds.LEFT_HALF, GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_LEFT_AND_RIGHT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_left_half_2finger_swipe_left_and_right_key,
        R.string.pref_shortcut_hold_left_half_2finger_swipe_left_and_right_default),
    HOLD_LEFT_HALF_2_FINGER_SWIPE_RIGHT_AND_LEFT(
        HoldGestureIds.inZone(
            HoldGestureIds.LEFT_HALF, GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_RIGHT_AND_LEFT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_left_half_2finger_swipe_right_and_left_key,
        R.string.pref_shortcut_hold_left_half_2finger_swipe_right_and_left_default),
    HOLD_LEFT_HALF_2_FINGER_SWIPE_UP_AND_LEFT(
        HoldGestureIds.inZone(
            HoldGestureIds.LEFT_HALF, GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_UP_AND_LEFT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_left_half_2finger_swipe_up_and_left_key,
        R.string.pref_shortcut_hold_left_half_2finger_swipe_up_and_left_default),
    HOLD_LEFT_HALF_2_FINGER_SWIPE_UP_AND_RIGHT(
        HoldGestureIds.inZone(
            HoldGestureIds.LEFT_HALF, GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_UP_AND_RIGHT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_left_half_2finger_swipe_up_and_right_key,
        R.string.pref_shortcut_hold_left_half_2finger_swipe_up_and_right_default),
    HOLD_LEFT_HALF_2_FINGER_SWIPE_DOWN_AND_LEFT(
        HoldGestureIds.inZone(
            HoldGestureIds.LEFT_HALF, GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_DOWN_AND_LEFT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_left_half_2finger_swipe_down_and_left_key,
        R.string.pref_shortcut_hold_left_half_2finger_swipe_down_and_left_default),
    HOLD_LEFT_HALF_2_FINGER_SWIPE_DOWN_AND_RIGHT(
        HoldGestureIds.inZone(
            HoldGestureIds.LEFT_HALF, GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_DOWN_AND_RIGHT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_left_half_2finger_swipe_down_and_right_key,
        R.string.pref_shortcut_hold_left_half_2finger_swipe_down_and_right_default),
    HOLD_LEFT_HALF_2_FINGER_SWIPE_LEFT_AND_UP(
        HoldGestureIds.inZone(
            HoldGestureIds.LEFT_HALF, GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_LEFT_AND_UP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_left_half_2finger_swipe_left_and_up_key,
        R.string.pref_shortcut_hold_left_half_2finger_swipe_left_and_up_default),
    HOLD_LEFT_HALF_2_FINGER_SWIPE_LEFT_AND_DOWN(
        HoldGestureIds.inZone(
            HoldGestureIds.LEFT_HALF, GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_LEFT_AND_DOWN),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_left_half_2finger_swipe_left_and_down_key,
        R.string.pref_shortcut_hold_left_half_2finger_swipe_left_and_down_default),
    HOLD_LEFT_HALF_2_FINGER_SWIPE_RIGHT_AND_UP(
        HoldGestureIds.inZone(
            HoldGestureIds.LEFT_HALF, GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_RIGHT_AND_UP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_left_half_2finger_swipe_right_and_up_key,
        R.string.pref_shortcut_hold_left_half_2finger_swipe_right_and_up_default),
    HOLD_LEFT_HALF_2_FINGER_SWIPE_RIGHT_AND_DOWN(
        HoldGestureIds.inZone(
            HoldGestureIds.LEFT_HALF, GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_RIGHT_AND_DOWN),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_left_half_2finger_swipe_right_and_down_key,
        R.string.pref_shortcut_hold_left_half_2finger_swipe_right_and_down_default),
    HOLD_LEFT_HALF_3_FINGER_TAP(
        HoldGestureIds.inZone(
            HoldGestureIds.LEFT_HALF, GestureManifold.GESTURE_HOLD_3_FINGER_TAP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_left_half_3finger_1tap_key,
        R.string.pref_shortcut_hold_left_half_3finger_1tap_default),
    HOLD_LEFT_HALF_3_FINGER_DOUBLE_TAP(
        HoldGestureIds.inZone(
            HoldGestureIds.LEFT_HALF, GestureManifold.GESTURE_HOLD_3_FINGER_DOUBLE_TAP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_left_half_3finger_2tap_key,
        R.string.pref_shortcut_hold_left_half_3finger_2tap_default),
    HOLD_LEFT_HALF_3_FINGER_TRIPLE_TAP(
        HoldGestureIds.inZone(
            HoldGestureIds.LEFT_HALF, GestureManifold.GESTURE_HOLD_3_FINGER_TRIPLE_TAP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_left_half_3finger_3tap_key,
        R.string.pref_shortcut_hold_left_half_3finger_3tap_default),
    HOLD_LEFT_HALF_3_FINGER_SWIPE_UP(
        HoldGestureIds.inZone(
            HoldGestureIds.LEFT_HALF, GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_UP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_left_half_3finger_swipe_up_key,
        R.string.pref_shortcut_hold_left_half_3finger_swipe_up_default),
    HOLD_LEFT_HALF_3_FINGER_SWIPE_DOWN(
        HoldGestureIds.inZone(
            HoldGestureIds.LEFT_HALF, GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_DOWN),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_left_half_3finger_swipe_down_key,
        R.string.pref_shortcut_hold_left_half_3finger_swipe_down_default),
    HOLD_LEFT_HALF_3_FINGER_SWIPE_LEFT(
        HoldGestureIds.inZone(
            HoldGestureIds.LEFT_HALF, GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_LEFT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_left_half_3finger_swipe_left_key,
        R.string.pref_shortcut_hold_left_half_3finger_swipe_left_default),
    HOLD_LEFT_HALF_3_FINGER_SWIPE_RIGHT(
        HoldGestureIds.inZone(
            HoldGestureIds.LEFT_HALF, GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_RIGHT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_left_half_3finger_swipe_right_key,
        R.string.pref_shortcut_hold_left_half_3finger_swipe_right_default),
    HOLD_LEFT_HALF_3_FINGER_SWIPE_UP_AND_DOWN(
        HoldGestureIds.inZone(
            HoldGestureIds.LEFT_HALF, GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_UP_AND_DOWN),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_left_half_3finger_swipe_up_and_down_key,
        R.string.pref_shortcut_hold_left_half_3finger_swipe_up_and_down_default),
    HOLD_LEFT_HALF_3_FINGER_SWIPE_DOWN_AND_UP(
        HoldGestureIds.inZone(
            HoldGestureIds.LEFT_HALF, GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_DOWN_AND_UP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_left_half_3finger_swipe_down_and_up_key,
        R.string.pref_shortcut_hold_left_half_3finger_swipe_down_and_up_default),
    HOLD_LEFT_HALF_3_FINGER_SWIPE_LEFT_AND_RIGHT(
        HoldGestureIds.inZone(
            HoldGestureIds.LEFT_HALF, GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_LEFT_AND_RIGHT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_left_half_3finger_swipe_left_and_right_key,
        R.string.pref_shortcut_hold_left_half_3finger_swipe_left_and_right_default),
    HOLD_LEFT_HALF_3_FINGER_SWIPE_RIGHT_AND_LEFT(
        HoldGestureIds.inZone(
            HoldGestureIds.LEFT_HALF, GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_RIGHT_AND_LEFT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_left_half_3finger_swipe_right_and_left_key,
        R.string.pref_shortcut_hold_left_half_3finger_swipe_right_and_left_default),
    HOLD_LEFT_HALF_3_FINGER_SWIPE_UP_AND_LEFT(
        HoldGestureIds.inZone(
            HoldGestureIds.LEFT_HALF, GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_UP_AND_LEFT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_left_half_3finger_swipe_up_and_left_key,
        R.string.pref_shortcut_hold_left_half_3finger_swipe_up_and_left_default),
    HOLD_LEFT_HALF_3_FINGER_SWIPE_UP_AND_RIGHT(
        HoldGestureIds.inZone(
            HoldGestureIds.LEFT_HALF, GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_UP_AND_RIGHT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_left_half_3finger_swipe_up_and_right_key,
        R.string.pref_shortcut_hold_left_half_3finger_swipe_up_and_right_default),
    HOLD_LEFT_HALF_3_FINGER_SWIPE_DOWN_AND_LEFT(
        HoldGestureIds.inZone(
            HoldGestureIds.LEFT_HALF, GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_DOWN_AND_LEFT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_left_half_3finger_swipe_down_and_left_key,
        R.string.pref_shortcut_hold_left_half_3finger_swipe_down_and_left_default),
    HOLD_LEFT_HALF_3_FINGER_SWIPE_DOWN_AND_RIGHT(
        HoldGestureIds.inZone(
            HoldGestureIds.LEFT_HALF, GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_DOWN_AND_RIGHT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_left_half_3finger_swipe_down_and_right_key,
        R.string.pref_shortcut_hold_left_half_3finger_swipe_down_and_right_default),
    HOLD_LEFT_HALF_3_FINGER_SWIPE_LEFT_AND_UP(
        HoldGestureIds.inZone(
            HoldGestureIds.LEFT_HALF, GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_LEFT_AND_UP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_left_half_3finger_swipe_left_and_up_key,
        R.string.pref_shortcut_hold_left_half_3finger_swipe_left_and_up_default),
    HOLD_LEFT_HALF_3_FINGER_SWIPE_LEFT_AND_DOWN(
        HoldGestureIds.inZone(
            HoldGestureIds.LEFT_HALF, GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_LEFT_AND_DOWN),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_left_half_3finger_swipe_left_and_down_key,
        R.string.pref_shortcut_hold_left_half_3finger_swipe_left_and_down_default),
    HOLD_LEFT_HALF_3_FINGER_SWIPE_RIGHT_AND_UP(
        HoldGestureIds.inZone(
            HoldGestureIds.LEFT_HALF, GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_RIGHT_AND_UP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_left_half_3finger_swipe_right_and_up_key,
        R.string.pref_shortcut_hold_left_half_3finger_swipe_right_and_up_default),
    HOLD_LEFT_HALF_3_FINGER_SWIPE_RIGHT_AND_DOWN(
        HoldGestureIds.inZone(
            HoldGestureIds.LEFT_HALF, GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_RIGHT_AND_DOWN),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_left_half_3finger_swipe_right_and_down_key,
        R.string.pref_shortcut_hold_left_half_3finger_swipe_right_and_down_default),
    HOLD_LEFT_HALF_EDGE_SWIPE_DOWN_FROM_TOP(
        HoldGestureIds.inZone(
            HoldGestureIds.LEFT_HALF, GestureManifold.GESTURE_HOLD_EDGE_SWIPE_DOWN_FROM_TOP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_left_half_edge_top_down_key,
        R.string.pref_shortcut_hold_left_half_edge_top_down_default),
    HOLD_LEFT_HALF_EDGE_SWIPE_UP_FROM_BOTTOM(
        HoldGestureIds.inZone(
            HoldGestureIds.LEFT_HALF, GestureManifold.GESTURE_HOLD_EDGE_SWIPE_UP_FROM_BOTTOM),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_left_half_edge_bottom_up_key,
        R.string.pref_shortcut_hold_left_half_edge_bottom_up_default),
    HOLD_LEFT_HALF_EDGE_SWIPE_RIGHT_FROM_LEFT(
        HoldGestureIds.inZone(
            HoldGestureIds.LEFT_HALF, GestureManifold.GESTURE_HOLD_EDGE_SWIPE_RIGHT_FROM_LEFT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_left_half_edge_left_right_key,
        R.string.pref_shortcut_hold_left_half_edge_left_right_default),
    HOLD_LEFT_HALF_EDGE_SWIPE_LEFT_FROM_RIGHT(
        HoldGestureIds.inZone(
            HoldGestureIds.LEFT_HALF, GestureManifold.GESTURE_HOLD_EDGE_SWIPE_LEFT_FROM_RIGHT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_left_half_edge_right_left_key,
        R.string.pref_shortcut_hold_left_half_edge_right_left_default),
    HOLD_LEFT_HALF_EDGE_SWIPE_UP_ALONG_LEFT(
        HoldGestureIds.inZone(
            HoldGestureIds.LEFT_HALF, GestureManifold.GESTURE_HOLD_EDGE_SWIPE_UP_ALONG_LEFT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_left_half_edge_along_left_up_key,
        R.string.pref_shortcut_hold_left_half_edge_along_left_up_default),
    HOLD_LEFT_HALF_EDGE_SWIPE_DOWN_ALONG_LEFT(
        HoldGestureIds.inZone(
            HoldGestureIds.LEFT_HALF, GestureManifold.GESTURE_HOLD_EDGE_SWIPE_DOWN_ALONG_LEFT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_left_half_edge_along_left_down_key,
        R.string.pref_shortcut_hold_left_half_edge_along_left_down_default),
    HOLD_LEFT_HALF_EDGE_SWIPE_UP_ALONG_RIGHT(
        HoldGestureIds.inZone(
            HoldGestureIds.LEFT_HALF, GestureManifold.GESTURE_HOLD_EDGE_SWIPE_UP_ALONG_RIGHT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_left_half_edge_along_right_up_key,
        R.string.pref_shortcut_hold_left_half_edge_along_right_up_default),
    HOLD_LEFT_HALF_EDGE_SWIPE_DOWN_ALONG_RIGHT(
        HoldGestureIds.inZone(
            HoldGestureIds.LEFT_HALF, GestureManifold.GESTURE_HOLD_EDGE_SWIPE_DOWN_ALONG_RIGHT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_left_half_edge_along_right_down_key,
        R.string.pref_shortcut_hold_left_half_edge_along_right_down_default),
    HOLD_LEFT_HALF_EDGE_SWIPE_LEFT_ALONG_TOP(
        HoldGestureIds.inZone(
            HoldGestureIds.LEFT_HALF, GestureManifold.GESTURE_HOLD_EDGE_SWIPE_LEFT_ALONG_TOP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_left_half_edge_along_top_left_key,
        R.string.pref_shortcut_hold_left_half_edge_along_top_left_default),
    HOLD_LEFT_HALF_EDGE_SWIPE_RIGHT_ALONG_TOP(
        HoldGestureIds.inZone(
            HoldGestureIds.LEFT_HALF, GestureManifold.GESTURE_HOLD_EDGE_SWIPE_RIGHT_ALONG_TOP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_left_half_edge_along_top_right_key,
        R.string.pref_shortcut_hold_left_half_edge_along_top_right_default),
    HOLD_LEFT_HALF_EDGE_SWIPE_LEFT_ALONG_BOTTOM(
        HoldGestureIds.inZone(
            HoldGestureIds.LEFT_HALF, GestureManifold.GESTURE_HOLD_EDGE_SWIPE_LEFT_ALONG_BOTTOM),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_left_half_edge_along_bottom_left_key,
        R.string.pref_shortcut_hold_left_half_edge_along_bottom_left_default),
    HOLD_LEFT_HALF_EDGE_SWIPE_RIGHT_ALONG_BOTTOM(
        HoldGestureIds.inZone(
            HoldGestureIds.LEFT_HALF, GestureManifold.GESTURE_HOLD_EDGE_SWIPE_RIGHT_ALONG_BOTTOM),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_left_half_edge_along_bottom_right_key,
        R.string.pref_shortcut_hold_left_half_edge_along_bottom_right_default),
    HOLD_LEFT_HALF_CORNER_TOP_LEFT_TAP(
        HoldGestureIds.inZone(
            HoldGestureIds.LEFT_HALF, GestureManifold.GESTURE_HOLD_CORNER_TOP_LEFT_TAP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_left_half_corner_top_left_tap_key,
        R.string.pref_shortcut_hold_left_half_corner_top_left_tap_default),
    HOLD_LEFT_HALF_CORNER_TOP_LEFT_DOUBLE_TAP(
        HoldGestureIds.inZone(
            HoldGestureIds.LEFT_HALF, GestureManifold.GESTURE_HOLD_CORNER_TOP_LEFT_DOUBLE_TAP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_left_half_corner_top_left_double_tap_key,
        R.string.pref_shortcut_hold_left_half_corner_top_left_double_tap_default),
    HOLD_LEFT_HALF_CORNER_TOP_LEFT_TRIPLE_TAP(
        HoldGestureIds.inZone(
            HoldGestureIds.LEFT_HALF, GestureManifold.GESTURE_HOLD_CORNER_TOP_LEFT_TRIPLE_TAP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_left_half_corner_top_left_triple_tap_key,
        R.string.pref_shortcut_hold_left_half_corner_top_left_triple_tap_default),
    HOLD_LEFT_HALF_CORNER_TOP_RIGHT_TAP(
        HoldGestureIds.inZone(
            HoldGestureIds.LEFT_HALF, GestureManifold.GESTURE_HOLD_CORNER_TOP_RIGHT_TAP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_left_half_corner_top_right_tap_key,
        R.string.pref_shortcut_hold_left_half_corner_top_right_tap_default),
    HOLD_LEFT_HALF_CORNER_TOP_RIGHT_DOUBLE_TAP(
        HoldGestureIds.inZone(
            HoldGestureIds.LEFT_HALF, GestureManifold.GESTURE_HOLD_CORNER_TOP_RIGHT_DOUBLE_TAP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_left_half_corner_top_right_double_tap_key,
        R.string.pref_shortcut_hold_left_half_corner_top_right_double_tap_default),
    HOLD_LEFT_HALF_CORNER_TOP_RIGHT_TRIPLE_TAP(
        HoldGestureIds.inZone(
            HoldGestureIds.LEFT_HALF, GestureManifold.GESTURE_HOLD_CORNER_TOP_RIGHT_TRIPLE_TAP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_left_half_corner_top_right_triple_tap_key,
        R.string.pref_shortcut_hold_left_half_corner_top_right_triple_tap_default),
    HOLD_LEFT_HALF_CORNER_BOTTOM_LEFT_TAP(
        HoldGestureIds.inZone(
            HoldGestureIds.LEFT_HALF, GestureManifold.GESTURE_HOLD_CORNER_BOTTOM_LEFT_TAP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_left_half_corner_bottom_left_tap_key,
        R.string.pref_shortcut_hold_left_half_corner_bottom_left_tap_default),
    HOLD_LEFT_HALF_CORNER_BOTTOM_LEFT_DOUBLE_TAP(
        HoldGestureIds.inZone(
            HoldGestureIds.LEFT_HALF, GestureManifold.GESTURE_HOLD_CORNER_BOTTOM_LEFT_DOUBLE_TAP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_left_half_corner_bottom_left_double_tap_key,
        R.string.pref_shortcut_hold_left_half_corner_bottom_left_double_tap_default),
    HOLD_LEFT_HALF_CORNER_BOTTOM_LEFT_TRIPLE_TAP(
        HoldGestureIds.inZone(
            HoldGestureIds.LEFT_HALF, GestureManifold.GESTURE_HOLD_CORNER_BOTTOM_LEFT_TRIPLE_TAP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_left_half_corner_bottom_left_triple_tap_key,
        R.string.pref_shortcut_hold_left_half_corner_bottom_left_triple_tap_default),
    HOLD_LEFT_HALF_CORNER_BOTTOM_RIGHT_TAP(
        HoldGestureIds.inZone(
            HoldGestureIds.LEFT_HALF, GestureManifold.GESTURE_HOLD_CORNER_BOTTOM_RIGHT_TAP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_left_half_corner_bottom_right_tap_key,
        R.string.pref_shortcut_hold_left_half_corner_bottom_right_tap_default),
    HOLD_LEFT_HALF_CORNER_BOTTOM_RIGHT_DOUBLE_TAP(
        HoldGestureIds.inZone(
            HoldGestureIds.LEFT_HALF, GestureManifold.GESTURE_HOLD_CORNER_BOTTOM_RIGHT_DOUBLE_TAP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_left_half_corner_bottom_right_double_tap_key,
        R.string.pref_shortcut_hold_left_half_corner_bottom_right_double_tap_default),
    HOLD_LEFT_HALF_CORNER_BOTTOM_RIGHT_TRIPLE_TAP(
        HoldGestureIds.inZone(
            HoldGestureIds.LEFT_HALF, GestureManifold.GESTURE_HOLD_CORNER_BOTTOM_RIGHT_TRIPLE_TAP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_left_half_corner_bottom_right_triple_tap_key,
        R.string.pref_shortcut_hold_left_half_corner_bottom_right_triple_tap_default),
    HOLD_LEFT_HALF_2_FINGER_ROTATE_CLOCKWISE(
        HoldGestureIds.inZone(
            HoldGestureIds.LEFT_HALF, GestureManifold.GESTURE_HOLD_2_FINGER_ROTATE_CLOCKWISE),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_left_half_2finger_rotate_clockwise_key,
        R.string.pref_shortcut_hold_left_half_2finger_rotate_clockwise_default),
    HOLD_LEFT_HALF_2_FINGER_ROTATE_COUNTERCLOCKWISE(
        HoldGestureIds.inZone(
            HoldGestureIds.LEFT_HALF, GestureManifold.GESTURE_HOLD_2_FINGER_ROTATE_COUNTERCLOCKWISE),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_left_half_2finger_rotate_counterclockwise_key,
        R.string.pref_shortcut_hold_left_half_2finger_rotate_counterclockwise_default),
    HOLD_RIGHT_HALF_1_FINGER_TAP(
        HoldGestureIds.inZone(
            HoldGestureIds.RIGHT_HALF, GestureManifold.GESTURE_HOLD_1_FINGER_TAP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_right_half_1finger_1tap_key,
        R.string.pref_shortcut_hold_right_half_1finger_1tap_default),
    HOLD_RIGHT_HALF_1_FINGER_DOUBLE_TAP(
        HoldGestureIds.inZone(
            HoldGestureIds.RIGHT_HALF, GestureManifold.GESTURE_HOLD_1_FINGER_DOUBLE_TAP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_right_half_1finger_2tap_key,
        R.string.pref_shortcut_hold_right_half_1finger_2tap_default),
    HOLD_RIGHT_HALF_1_FINGER_TRIPLE_TAP(
        HoldGestureIds.inZone(
            HoldGestureIds.RIGHT_HALF, GestureManifold.GESTURE_HOLD_1_FINGER_TRIPLE_TAP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_right_half_1finger_3tap_key,
        R.string.pref_shortcut_hold_right_half_1finger_3tap_default),
    HOLD_RIGHT_HALF_1_FINGER_SWIPE_UP(
        HoldGestureIds.inZone(
            HoldGestureIds.RIGHT_HALF, GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_UP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_right_half_1finger_swipe_up_key,
        R.string.pref_shortcut_hold_right_half_1finger_swipe_up_default),
    HOLD_RIGHT_HALF_1_FINGER_SWIPE_DOWN(
        HoldGestureIds.inZone(
            HoldGestureIds.RIGHT_HALF, GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_DOWN),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_right_half_1finger_swipe_down_key,
        R.string.pref_shortcut_hold_right_half_1finger_swipe_down_default),
    HOLD_RIGHT_HALF_1_FINGER_SWIPE_LEFT(
        HoldGestureIds.inZone(
            HoldGestureIds.RIGHT_HALF, GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_LEFT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_right_half_1finger_swipe_left_key,
        R.string.pref_shortcut_hold_right_half_1finger_swipe_left_default),
    HOLD_RIGHT_HALF_1_FINGER_SWIPE_RIGHT(
        HoldGestureIds.inZone(
            HoldGestureIds.RIGHT_HALF, GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_RIGHT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_right_half_1finger_swipe_right_key,
        R.string.pref_shortcut_hold_right_half_1finger_swipe_right_default),
    HOLD_RIGHT_HALF_1_FINGER_SWIPE_UP_AND_DOWN(
        HoldGestureIds.inZone(
            HoldGestureIds.RIGHT_HALF, GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_UP_AND_DOWN),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_right_half_1finger_swipe_up_and_down_key,
        R.string.pref_shortcut_hold_right_half_1finger_swipe_up_and_down_default),
    HOLD_RIGHT_HALF_1_FINGER_SWIPE_DOWN_AND_UP(
        HoldGestureIds.inZone(
            HoldGestureIds.RIGHT_HALF, GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_DOWN_AND_UP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_right_half_1finger_swipe_down_and_up_key,
        R.string.pref_shortcut_hold_right_half_1finger_swipe_down_and_up_default),
    HOLD_RIGHT_HALF_1_FINGER_SWIPE_LEFT_AND_RIGHT(
        HoldGestureIds.inZone(
            HoldGestureIds.RIGHT_HALF, GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_LEFT_AND_RIGHT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_right_half_1finger_swipe_left_and_right_key,
        R.string.pref_shortcut_hold_right_half_1finger_swipe_left_and_right_default),
    HOLD_RIGHT_HALF_1_FINGER_SWIPE_RIGHT_AND_LEFT(
        HoldGestureIds.inZone(
            HoldGestureIds.RIGHT_HALF, GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_RIGHT_AND_LEFT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_right_half_1finger_swipe_right_and_left_key,
        R.string.pref_shortcut_hold_right_half_1finger_swipe_right_and_left_default),
    HOLD_RIGHT_HALF_1_FINGER_SWIPE_UP_AND_LEFT(
        HoldGestureIds.inZone(
            HoldGestureIds.RIGHT_HALF, GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_UP_AND_LEFT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_right_half_1finger_swipe_up_and_left_key,
        R.string.pref_shortcut_hold_right_half_1finger_swipe_up_and_left_default),
    HOLD_RIGHT_HALF_1_FINGER_SWIPE_UP_AND_RIGHT(
        HoldGestureIds.inZone(
            HoldGestureIds.RIGHT_HALF, GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_UP_AND_RIGHT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_right_half_1finger_swipe_up_and_right_key,
        R.string.pref_shortcut_hold_right_half_1finger_swipe_up_and_right_default),
    HOLD_RIGHT_HALF_1_FINGER_SWIPE_DOWN_AND_LEFT(
        HoldGestureIds.inZone(
            HoldGestureIds.RIGHT_HALF, GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_DOWN_AND_LEFT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_right_half_1finger_swipe_down_and_left_key,
        R.string.pref_shortcut_hold_right_half_1finger_swipe_down_and_left_default),
    HOLD_RIGHT_HALF_1_FINGER_SWIPE_DOWN_AND_RIGHT(
        HoldGestureIds.inZone(
            HoldGestureIds.RIGHT_HALF, GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_DOWN_AND_RIGHT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_right_half_1finger_swipe_down_and_right_key,
        R.string.pref_shortcut_hold_right_half_1finger_swipe_down_and_right_default),
    HOLD_RIGHT_HALF_1_FINGER_SWIPE_LEFT_AND_UP(
        HoldGestureIds.inZone(
            HoldGestureIds.RIGHT_HALF, GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_LEFT_AND_UP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_right_half_1finger_swipe_left_and_up_key,
        R.string.pref_shortcut_hold_right_half_1finger_swipe_left_and_up_default),
    HOLD_RIGHT_HALF_1_FINGER_SWIPE_LEFT_AND_DOWN(
        HoldGestureIds.inZone(
            HoldGestureIds.RIGHT_HALF, GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_LEFT_AND_DOWN),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_right_half_1finger_swipe_left_and_down_key,
        R.string.pref_shortcut_hold_right_half_1finger_swipe_left_and_down_default),
    HOLD_RIGHT_HALF_1_FINGER_SWIPE_RIGHT_AND_UP(
        HoldGestureIds.inZone(
            HoldGestureIds.RIGHT_HALF, GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_RIGHT_AND_UP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_right_half_1finger_swipe_right_and_up_key,
        R.string.pref_shortcut_hold_right_half_1finger_swipe_right_and_up_default),
    HOLD_RIGHT_HALF_1_FINGER_SWIPE_RIGHT_AND_DOWN(
        HoldGestureIds.inZone(
            HoldGestureIds.RIGHT_HALF, GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_RIGHT_AND_DOWN),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_right_half_1finger_swipe_right_and_down_key,
        R.string.pref_shortcut_hold_right_half_1finger_swipe_right_and_down_default),
    HOLD_RIGHT_HALF_2_FINGER_TAP(
        HoldGestureIds.inZone(
            HoldGestureIds.RIGHT_HALF, GestureManifold.GESTURE_HOLD_2_FINGER_TAP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_right_half_2finger_1tap_key,
        R.string.pref_shortcut_hold_right_half_2finger_1tap_default),
    HOLD_RIGHT_HALF_2_FINGER_DOUBLE_TAP(
        HoldGestureIds.inZone(
            HoldGestureIds.RIGHT_HALF, GestureManifold.GESTURE_HOLD_2_FINGER_DOUBLE_TAP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_right_half_2finger_2tap_key,
        R.string.pref_shortcut_hold_right_half_2finger_2tap_default),
    HOLD_RIGHT_HALF_2_FINGER_TRIPLE_TAP(
        HoldGestureIds.inZone(
            HoldGestureIds.RIGHT_HALF, GestureManifold.GESTURE_HOLD_2_FINGER_TRIPLE_TAP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_right_half_2finger_3tap_key,
        R.string.pref_shortcut_hold_right_half_2finger_3tap_default),
    HOLD_RIGHT_HALF_2_FINGER_SWIPE_UP(
        HoldGestureIds.inZone(
            HoldGestureIds.RIGHT_HALF, GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_UP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_right_half_2finger_swipe_up_key,
        R.string.pref_shortcut_hold_right_half_2finger_swipe_up_default),
    HOLD_RIGHT_HALF_2_FINGER_SWIPE_DOWN(
        HoldGestureIds.inZone(
            HoldGestureIds.RIGHT_HALF, GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_DOWN),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_right_half_2finger_swipe_down_key,
        R.string.pref_shortcut_hold_right_half_2finger_swipe_down_default),
    HOLD_RIGHT_HALF_2_FINGER_SWIPE_LEFT(
        HoldGestureIds.inZone(
            HoldGestureIds.RIGHT_HALF, GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_LEFT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_right_half_2finger_swipe_left_key,
        R.string.pref_shortcut_hold_right_half_2finger_swipe_left_default),
    HOLD_RIGHT_HALF_2_FINGER_SWIPE_RIGHT(
        HoldGestureIds.inZone(
            HoldGestureIds.RIGHT_HALF, GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_RIGHT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_right_half_2finger_swipe_right_key,
        R.string.pref_shortcut_hold_right_half_2finger_swipe_right_default),
    HOLD_RIGHT_HALF_2_FINGER_SWIPE_UP_AND_DOWN(
        HoldGestureIds.inZone(
            HoldGestureIds.RIGHT_HALF, GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_UP_AND_DOWN),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_right_half_2finger_swipe_up_and_down_key,
        R.string.pref_shortcut_hold_right_half_2finger_swipe_up_and_down_default),
    HOLD_RIGHT_HALF_2_FINGER_SWIPE_DOWN_AND_UP(
        HoldGestureIds.inZone(
            HoldGestureIds.RIGHT_HALF, GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_DOWN_AND_UP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_right_half_2finger_swipe_down_and_up_key,
        R.string.pref_shortcut_hold_right_half_2finger_swipe_down_and_up_default),
    HOLD_RIGHT_HALF_2_FINGER_SWIPE_LEFT_AND_RIGHT(
        HoldGestureIds.inZone(
            HoldGestureIds.RIGHT_HALF, GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_LEFT_AND_RIGHT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_right_half_2finger_swipe_left_and_right_key,
        R.string.pref_shortcut_hold_right_half_2finger_swipe_left_and_right_default),
    HOLD_RIGHT_HALF_2_FINGER_SWIPE_RIGHT_AND_LEFT(
        HoldGestureIds.inZone(
            HoldGestureIds.RIGHT_HALF, GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_RIGHT_AND_LEFT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_right_half_2finger_swipe_right_and_left_key,
        R.string.pref_shortcut_hold_right_half_2finger_swipe_right_and_left_default),
    HOLD_RIGHT_HALF_2_FINGER_SWIPE_UP_AND_LEFT(
        HoldGestureIds.inZone(
            HoldGestureIds.RIGHT_HALF, GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_UP_AND_LEFT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_right_half_2finger_swipe_up_and_left_key,
        R.string.pref_shortcut_hold_right_half_2finger_swipe_up_and_left_default),
    HOLD_RIGHT_HALF_2_FINGER_SWIPE_UP_AND_RIGHT(
        HoldGestureIds.inZone(
            HoldGestureIds.RIGHT_HALF, GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_UP_AND_RIGHT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_right_half_2finger_swipe_up_and_right_key,
        R.string.pref_shortcut_hold_right_half_2finger_swipe_up_and_right_default),
    HOLD_RIGHT_HALF_2_FINGER_SWIPE_DOWN_AND_LEFT(
        HoldGestureIds.inZone(
            HoldGestureIds.RIGHT_HALF, GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_DOWN_AND_LEFT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_right_half_2finger_swipe_down_and_left_key,
        R.string.pref_shortcut_hold_right_half_2finger_swipe_down_and_left_default),
    HOLD_RIGHT_HALF_2_FINGER_SWIPE_DOWN_AND_RIGHT(
        HoldGestureIds.inZone(
            HoldGestureIds.RIGHT_HALF, GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_DOWN_AND_RIGHT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_right_half_2finger_swipe_down_and_right_key,
        R.string.pref_shortcut_hold_right_half_2finger_swipe_down_and_right_default),
    HOLD_RIGHT_HALF_2_FINGER_SWIPE_LEFT_AND_UP(
        HoldGestureIds.inZone(
            HoldGestureIds.RIGHT_HALF, GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_LEFT_AND_UP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_right_half_2finger_swipe_left_and_up_key,
        R.string.pref_shortcut_hold_right_half_2finger_swipe_left_and_up_default),
    HOLD_RIGHT_HALF_2_FINGER_SWIPE_LEFT_AND_DOWN(
        HoldGestureIds.inZone(
            HoldGestureIds.RIGHT_HALF, GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_LEFT_AND_DOWN),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_right_half_2finger_swipe_left_and_down_key,
        R.string.pref_shortcut_hold_right_half_2finger_swipe_left_and_down_default),
    HOLD_RIGHT_HALF_2_FINGER_SWIPE_RIGHT_AND_UP(
        HoldGestureIds.inZone(
            HoldGestureIds.RIGHT_HALF, GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_RIGHT_AND_UP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_right_half_2finger_swipe_right_and_up_key,
        R.string.pref_shortcut_hold_right_half_2finger_swipe_right_and_up_default),
    HOLD_RIGHT_HALF_2_FINGER_SWIPE_RIGHT_AND_DOWN(
        HoldGestureIds.inZone(
            HoldGestureIds.RIGHT_HALF, GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_RIGHT_AND_DOWN),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_right_half_2finger_swipe_right_and_down_key,
        R.string.pref_shortcut_hold_right_half_2finger_swipe_right_and_down_default),
    HOLD_RIGHT_HALF_3_FINGER_TAP(
        HoldGestureIds.inZone(
            HoldGestureIds.RIGHT_HALF, GestureManifold.GESTURE_HOLD_3_FINGER_TAP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_right_half_3finger_1tap_key,
        R.string.pref_shortcut_hold_right_half_3finger_1tap_default),
    HOLD_RIGHT_HALF_3_FINGER_DOUBLE_TAP(
        HoldGestureIds.inZone(
            HoldGestureIds.RIGHT_HALF, GestureManifold.GESTURE_HOLD_3_FINGER_DOUBLE_TAP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_right_half_3finger_2tap_key,
        R.string.pref_shortcut_hold_right_half_3finger_2tap_default),
    HOLD_RIGHT_HALF_3_FINGER_TRIPLE_TAP(
        HoldGestureIds.inZone(
            HoldGestureIds.RIGHT_HALF, GestureManifold.GESTURE_HOLD_3_FINGER_TRIPLE_TAP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_right_half_3finger_3tap_key,
        R.string.pref_shortcut_hold_right_half_3finger_3tap_default),
    HOLD_RIGHT_HALF_3_FINGER_SWIPE_UP(
        HoldGestureIds.inZone(
            HoldGestureIds.RIGHT_HALF, GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_UP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_right_half_3finger_swipe_up_key,
        R.string.pref_shortcut_hold_right_half_3finger_swipe_up_default),
    HOLD_RIGHT_HALF_3_FINGER_SWIPE_DOWN(
        HoldGestureIds.inZone(
            HoldGestureIds.RIGHT_HALF, GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_DOWN),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_right_half_3finger_swipe_down_key,
        R.string.pref_shortcut_hold_right_half_3finger_swipe_down_default),
    HOLD_RIGHT_HALF_3_FINGER_SWIPE_LEFT(
        HoldGestureIds.inZone(
            HoldGestureIds.RIGHT_HALF, GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_LEFT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_right_half_3finger_swipe_left_key,
        R.string.pref_shortcut_hold_right_half_3finger_swipe_left_default),
    HOLD_RIGHT_HALF_3_FINGER_SWIPE_RIGHT(
        HoldGestureIds.inZone(
            HoldGestureIds.RIGHT_HALF, GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_RIGHT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_right_half_3finger_swipe_right_key,
        R.string.pref_shortcut_hold_right_half_3finger_swipe_right_default),
    HOLD_RIGHT_HALF_3_FINGER_SWIPE_UP_AND_DOWN(
        HoldGestureIds.inZone(
            HoldGestureIds.RIGHT_HALF, GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_UP_AND_DOWN),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_right_half_3finger_swipe_up_and_down_key,
        R.string.pref_shortcut_hold_right_half_3finger_swipe_up_and_down_default),
    HOLD_RIGHT_HALF_3_FINGER_SWIPE_DOWN_AND_UP(
        HoldGestureIds.inZone(
            HoldGestureIds.RIGHT_HALF, GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_DOWN_AND_UP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_right_half_3finger_swipe_down_and_up_key,
        R.string.pref_shortcut_hold_right_half_3finger_swipe_down_and_up_default),
    HOLD_RIGHT_HALF_3_FINGER_SWIPE_LEFT_AND_RIGHT(
        HoldGestureIds.inZone(
            HoldGestureIds.RIGHT_HALF, GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_LEFT_AND_RIGHT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_right_half_3finger_swipe_left_and_right_key,
        R.string.pref_shortcut_hold_right_half_3finger_swipe_left_and_right_default),
    HOLD_RIGHT_HALF_3_FINGER_SWIPE_RIGHT_AND_LEFT(
        HoldGestureIds.inZone(
            HoldGestureIds.RIGHT_HALF, GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_RIGHT_AND_LEFT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_right_half_3finger_swipe_right_and_left_key,
        R.string.pref_shortcut_hold_right_half_3finger_swipe_right_and_left_default),
    HOLD_RIGHT_HALF_3_FINGER_SWIPE_UP_AND_LEFT(
        HoldGestureIds.inZone(
            HoldGestureIds.RIGHT_HALF, GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_UP_AND_LEFT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_right_half_3finger_swipe_up_and_left_key,
        R.string.pref_shortcut_hold_right_half_3finger_swipe_up_and_left_default),
    HOLD_RIGHT_HALF_3_FINGER_SWIPE_UP_AND_RIGHT(
        HoldGestureIds.inZone(
            HoldGestureIds.RIGHT_HALF, GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_UP_AND_RIGHT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_right_half_3finger_swipe_up_and_right_key,
        R.string.pref_shortcut_hold_right_half_3finger_swipe_up_and_right_default),
    HOLD_RIGHT_HALF_3_FINGER_SWIPE_DOWN_AND_LEFT(
        HoldGestureIds.inZone(
            HoldGestureIds.RIGHT_HALF, GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_DOWN_AND_LEFT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_right_half_3finger_swipe_down_and_left_key,
        R.string.pref_shortcut_hold_right_half_3finger_swipe_down_and_left_default),
    HOLD_RIGHT_HALF_3_FINGER_SWIPE_DOWN_AND_RIGHT(
        HoldGestureIds.inZone(
            HoldGestureIds.RIGHT_HALF, GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_DOWN_AND_RIGHT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_right_half_3finger_swipe_down_and_right_key,
        R.string.pref_shortcut_hold_right_half_3finger_swipe_down_and_right_default),
    HOLD_RIGHT_HALF_3_FINGER_SWIPE_LEFT_AND_UP(
        HoldGestureIds.inZone(
            HoldGestureIds.RIGHT_HALF, GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_LEFT_AND_UP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_right_half_3finger_swipe_left_and_up_key,
        R.string.pref_shortcut_hold_right_half_3finger_swipe_left_and_up_default),
    HOLD_RIGHT_HALF_3_FINGER_SWIPE_LEFT_AND_DOWN(
        HoldGestureIds.inZone(
            HoldGestureIds.RIGHT_HALF, GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_LEFT_AND_DOWN),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_right_half_3finger_swipe_left_and_down_key,
        R.string.pref_shortcut_hold_right_half_3finger_swipe_left_and_down_default),
    HOLD_RIGHT_HALF_3_FINGER_SWIPE_RIGHT_AND_UP(
        HoldGestureIds.inZone(
            HoldGestureIds.RIGHT_HALF, GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_RIGHT_AND_UP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_right_half_3finger_swipe_right_and_up_key,
        R.string.pref_shortcut_hold_right_half_3finger_swipe_right_and_up_default),
    HOLD_RIGHT_HALF_3_FINGER_SWIPE_RIGHT_AND_DOWN(
        HoldGestureIds.inZone(
            HoldGestureIds.RIGHT_HALF, GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_RIGHT_AND_DOWN),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_right_half_3finger_swipe_right_and_down_key,
        R.string.pref_shortcut_hold_right_half_3finger_swipe_right_and_down_default),
    HOLD_RIGHT_HALF_EDGE_SWIPE_DOWN_FROM_TOP(
        HoldGestureIds.inZone(
            HoldGestureIds.RIGHT_HALF, GestureManifold.GESTURE_HOLD_EDGE_SWIPE_DOWN_FROM_TOP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_right_half_edge_top_down_key,
        R.string.pref_shortcut_hold_right_half_edge_top_down_default),
    HOLD_RIGHT_HALF_EDGE_SWIPE_UP_FROM_BOTTOM(
        HoldGestureIds.inZone(
            HoldGestureIds.RIGHT_HALF, GestureManifold.GESTURE_HOLD_EDGE_SWIPE_UP_FROM_BOTTOM),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_right_half_edge_bottom_up_key,
        R.string.pref_shortcut_hold_right_half_edge_bottom_up_default),
    HOLD_RIGHT_HALF_EDGE_SWIPE_RIGHT_FROM_LEFT(
        HoldGestureIds.inZone(
            HoldGestureIds.RIGHT_HALF, GestureManifold.GESTURE_HOLD_EDGE_SWIPE_RIGHT_FROM_LEFT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_right_half_edge_left_right_key,
        R.string.pref_shortcut_hold_right_half_edge_left_right_default),
    HOLD_RIGHT_HALF_EDGE_SWIPE_LEFT_FROM_RIGHT(
        HoldGestureIds.inZone(
            HoldGestureIds.RIGHT_HALF, GestureManifold.GESTURE_HOLD_EDGE_SWIPE_LEFT_FROM_RIGHT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_right_half_edge_right_left_key,
        R.string.pref_shortcut_hold_right_half_edge_right_left_default),
    HOLD_RIGHT_HALF_EDGE_SWIPE_UP_ALONG_LEFT(
        HoldGestureIds.inZone(
            HoldGestureIds.RIGHT_HALF, GestureManifold.GESTURE_HOLD_EDGE_SWIPE_UP_ALONG_LEFT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_right_half_edge_along_left_up_key,
        R.string.pref_shortcut_hold_right_half_edge_along_left_up_default),
    HOLD_RIGHT_HALF_EDGE_SWIPE_DOWN_ALONG_LEFT(
        HoldGestureIds.inZone(
            HoldGestureIds.RIGHT_HALF, GestureManifold.GESTURE_HOLD_EDGE_SWIPE_DOWN_ALONG_LEFT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_right_half_edge_along_left_down_key,
        R.string.pref_shortcut_hold_right_half_edge_along_left_down_default),
    HOLD_RIGHT_HALF_EDGE_SWIPE_UP_ALONG_RIGHT(
        HoldGestureIds.inZone(
            HoldGestureIds.RIGHT_HALF, GestureManifold.GESTURE_HOLD_EDGE_SWIPE_UP_ALONG_RIGHT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_right_half_edge_along_right_up_key,
        R.string.pref_shortcut_hold_right_half_edge_along_right_up_default),
    HOLD_RIGHT_HALF_EDGE_SWIPE_DOWN_ALONG_RIGHT(
        HoldGestureIds.inZone(
            HoldGestureIds.RIGHT_HALF, GestureManifold.GESTURE_HOLD_EDGE_SWIPE_DOWN_ALONG_RIGHT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_right_half_edge_along_right_down_key,
        R.string.pref_shortcut_hold_right_half_edge_along_right_down_default),
    HOLD_RIGHT_HALF_EDGE_SWIPE_LEFT_ALONG_TOP(
        HoldGestureIds.inZone(
            HoldGestureIds.RIGHT_HALF, GestureManifold.GESTURE_HOLD_EDGE_SWIPE_LEFT_ALONG_TOP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_right_half_edge_along_top_left_key,
        R.string.pref_shortcut_hold_right_half_edge_along_top_left_default),
    HOLD_RIGHT_HALF_EDGE_SWIPE_RIGHT_ALONG_TOP(
        HoldGestureIds.inZone(
            HoldGestureIds.RIGHT_HALF, GestureManifold.GESTURE_HOLD_EDGE_SWIPE_RIGHT_ALONG_TOP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_right_half_edge_along_top_right_key,
        R.string.pref_shortcut_hold_right_half_edge_along_top_right_default),
    HOLD_RIGHT_HALF_EDGE_SWIPE_LEFT_ALONG_BOTTOM(
        HoldGestureIds.inZone(
            HoldGestureIds.RIGHT_HALF, GestureManifold.GESTURE_HOLD_EDGE_SWIPE_LEFT_ALONG_BOTTOM),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_right_half_edge_along_bottom_left_key,
        R.string.pref_shortcut_hold_right_half_edge_along_bottom_left_default),
    HOLD_RIGHT_HALF_EDGE_SWIPE_RIGHT_ALONG_BOTTOM(
        HoldGestureIds.inZone(
            HoldGestureIds.RIGHT_HALF, GestureManifold.GESTURE_HOLD_EDGE_SWIPE_RIGHT_ALONG_BOTTOM),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_right_half_edge_along_bottom_right_key,
        R.string.pref_shortcut_hold_right_half_edge_along_bottom_right_default),
    HOLD_RIGHT_HALF_CORNER_TOP_LEFT_TAP(
        HoldGestureIds.inZone(
            HoldGestureIds.RIGHT_HALF, GestureManifold.GESTURE_HOLD_CORNER_TOP_LEFT_TAP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_right_half_corner_top_left_tap_key,
        R.string.pref_shortcut_hold_right_half_corner_top_left_tap_default),
    HOLD_RIGHT_HALF_CORNER_TOP_LEFT_DOUBLE_TAP(
        HoldGestureIds.inZone(
            HoldGestureIds.RIGHT_HALF, GestureManifold.GESTURE_HOLD_CORNER_TOP_LEFT_DOUBLE_TAP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_right_half_corner_top_left_double_tap_key,
        R.string.pref_shortcut_hold_right_half_corner_top_left_double_tap_default),
    HOLD_RIGHT_HALF_CORNER_TOP_LEFT_TRIPLE_TAP(
        HoldGestureIds.inZone(
            HoldGestureIds.RIGHT_HALF, GestureManifold.GESTURE_HOLD_CORNER_TOP_LEFT_TRIPLE_TAP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_right_half_corner_top_left_triple_tap_key,
        R.string.pref_shortcut_hold_right_half_corner_top_left_triple_tap_default),
    HOLD_RIGHT_HALF_CORNER_TOP_RIGHT_TAP(
        HoldGestureIds.inZone(
            HoldGestureIds.RIGHT_HALF, GestureManifold.GESTURE_HOLD_CORNER_TOP_RIGHT_TAP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_right_half_corner_top_right_tap_key,
        R.string.pref_shortcut_hold_right_half_corner_top_right_tap_default),
    HOLD_RIGHT_HALF_CORNER_TOP_RIGHT_DOUBLE_TAP(
        HoldGestureIds.inZone(
            HoldGestureIds.RIGHT_HALF, GestureManifold.GESTURE_HOLD_CORNER_TOP_RIGHT_DOUBLE_TAP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_right_half_corner_top_right_double_tap_key,
        R.string.pref_shortcut_hold_right_half_corner_top_right_double_tap_default),
    HOLD_RIGHT_HALF_CORNER_TOP_RIGHT_TRIPLE_TAP(
        HoldGestureIds.inZone(
            HoldGestureIds.RIGHT_HALF, GestureManifold.GESTURE_HOLD_CORNER_TOP_RIGHT_TRIPLE_TAP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_right_half_corner_top_right_triple_tap_key,
        R.string.pref_shortcut_hold_right_half_corner_top_right_triple_tap_default),
    HOLD_RIGHT_HALF_CORNER_BOTTOM_LEFT_TAP(
        HoldGestureIds.inZone(
            HoldGestureIds.RIGHT_HALF, GestureManifold.GESTURE_HOLD_CORNER_BOTTOM_LEFT_TAP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_right_half_corner_bottom_left_tap_key,
        R.string.pref_shortcut_hold_right_half_corner_bottom_left_tap_default),
    HOLD_RIGHT_HALF_CORNER_BOTTOM_LEFT_DOUBLE_TAP(
        HoldGestureIds.inZone(
            HoldGestureIds.RIGHT_HALF, GestureManifold.GESTURE_HOLD_CORNER_BOTTOM_LEFT_DOUBLE_TAP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_right_half_corner_bottom_left_double_tap_key,
        R.string.pref_shortcut_hold_right_half_corner_bottom_left_double_tap_default),
    HOLD_RIGHT_HALF_CORNER_BOTTOM_LEFT_TRIPLE_TAP(
        HoldGestureIds.inZone(
            HoldGestureIds.RIGHT_HALF, GestureManifold.GESTURE_HOLD_CORNER_BOTTOM_LEFT_TRIPLE_TAP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_right_half_corner_bottom_left_triple_tap_key,
        R.string.pref_shortcut_hold_right_half_corner_bottom_left_triple_tap_default),
    HOLD_RIGHT_HALF_CORNER_BOTTOM_RIGHT_TAP(
        HoldGestureIds.inZone(
            HoldGestureIds.RIGHT_HALF, GestureManifold.GESTURE_HOLD_CORNER_BOTTOM_RIGHT_TAP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_right_half_corner_bottom_right_tap_key,
        R.string.pref_shortcut_hold_right_half_corner_bottom_right_tap_default),
    HOLD_RIGHT_HALF_CORNER_BOTTOM_RIGHT_DOUBLE_TAP(
        HoldGestureIds.inZone(
            HoldGestureIds.RIGHT_HALF, GestureManifold.GESTURE_HOLD_CORNER_BOTTOM_RIGHT_DOUBLE_TAP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_right_half_corner_bottom_right_double_tap_key,
        R.string.pref_shortcut_hold_right_half_corner_bottom_right_double_tap_default),
    HOLD_RIGHT_HALF_CORNER_BOTTOM_RIGHT_TRIPLE_TAP(
        HoldGestureIds.inZone(
            HoldGestureIds.RIGHT_HALF, GestureManifold.GESTURE_HOLD_CORNER_BOTTOM_RIGHT_TRIPLE_TAP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_right_half_corner_bottom_right_triple_tap_key,
        R.string.pref_shortcut_hold_right_half_corner_bottom_right_triple_tap_default),
    HOLD_RIGHT_HALF_2_FINGER_ROTATE_CLOCKWISE(
        HoldGestureIds.inZone(
            HoldGestureIds.RIGHT_HALF, GestureManifold.GESTURE_HOLD_2_FINGER_ROTATE_CLOCKWISE),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_right_half_2finger_rotate_clockwise_key,
        R.string.pref_shortcut_hold_right_half_2finger_rotate_clockwise_default),
    HOLD_RIGHT_HALF_2_FINGER_ROTATE_COUNTERCLOCKWISE(
        HoldGestureIds.inZone(
            HoldGestureIds.RIGHT_HALF, GestureManifold.GESTURE_HOLD_2_FINGER_ROTATE_COUNTERCLOCKWISE),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_right_half_2finger_rotate_counterclockwise_key,
        R.string.pref_shortcut_hold_right_half_2finger_rotate_counterclockwise_default),
    HOLD_TOP_LEFT_QUARTER_1_FINGER_TAP(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_LEFT_QUARTER, GestureManifold.GESTURE_HOLD_1_FINGER_TAP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_left_quarter_1finger_1tap_key,
        R.string.pref_shortcut_hold_top_left_quarter_1finger_1tap_default),
    HOLD_TOP_LEFT_QUARTER_1_FINGER_DOUBLE_TAP(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_LEFT_QUARTER, GestureManifold.GESTURE_HOLD_1_FINGER_DOUBLE_TAP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_left_quarter_1finger_2tap_key,
        R.string.pref_shortcut_hold_top_left_quarter_1finger_2tap_default),
    HOLD_TOP_LEFT_QUARTER_1_FINGER_TRIPLE_TAP(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_LEFT_QUARTER, GestureManifold.GESTURE_HOLD_1_FINGER_TRIPLE_TAP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_left_quarter_1finger_3tap_key,
        R.string.pref_shortcut_hold_top_left_quarter_1finger_3tap_default),
    HOLD_TOP_LEFT_QUARTER_1_FINGER_SWIPE_UP(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_LEFT_QUARTER, GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_UP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_left_quarter_1finger_swipe_up_key,
        R.string.pref_shortcut_hold_top_left_quarter_1finger_swipe_up_default),
    HOLD_TOP_LEFT_QUARTER_1_FINGER_SWIPE_DOWN(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_LEFT_QUARTER, GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_DOWN),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_left_quarter_1finger_swipe_down_key,
        R.string.pref_shortcut_hold_top_left_quarter_1finger_swipe_down_default),
    HOLD_TOP_LEFT_QUARTER_1_FINGER_SWIPE_LEFT(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_LEFT_QUARTER, GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_LEFT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_left_quarter_1finger_swipe_left_key,
        R.string.pref_shortcut_hold_top_left_quarter_1finger_swipe_left_default),
    HOLD_TOP_LEFT_QUARTER_1_FINGER_SWIPE_RIGHT(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_LEFT_QUARTER, GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_RIGHT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_left_quarter_1finger_swipe_right_key,
        R.string.pref_shortcut_hold_top_left_quarter_1finger_swipe_right_default),
    HOLD_TOP_LEFT_QUARTER_1_FINGER_SWIPE_UP_AND_DOWN(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_LEFT_QUARTER, GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_UP_AND_DOWN),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_left_quarter_1finger_swipe_up_and_down_key,
        R.string.pref_shortcut_hold_top_left_quarter_1finger_swipe_up_and_down_default),
    HOLD_TOP_LEFT_QUARTER_1_FINGER_SWIPE_DOWN_AND_UP(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_LEFT_QUARTER, GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_DOWN_AND_UP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_left_quarter_1finger_swipe_down_and_up_key,
        R.string.pref_shortcut_hold_top_left_quarter_1finger_swipe_down_and_up_default),
    HOLD_TOP_LEFT_QUARTER_1_FINGER_SWIPE_LEFT_AND_RIGHT(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_LEFT_QUARTER, GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_LEFT_AND_RIGHT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_left_quarter_1finger_swipe_left_and_right_key,
        R.string.pref_shortcut_hold_top_left_quarter_1finger_swipe_left_and_right_default),
    HOLD_TOP_LEFT_QUARTER_1_FINGER_SWIPE_RIGHT_AND_LEFT(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_LEFT_QUARTER, GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_RIGHT_AND_LEFT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_left_quarter_1finger_swipe_right_and_left_key,
        R.string.pref_shortcut_hold_top_left_quarter_1finger_swipe_right_and_left_default),
    HOLD_TOP_LEFT_QUARTER_1_FINGER_SWIPE_UP_AND_LEFT(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_LEFT_QUARTER, GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_UP_AND_LEFT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_left_quarter_1finger_swipe_up_and_left_key,
        R.string.pref_shortcut_hold_top_left_quarter_1finger_swipe_up_and_left_default),
    HOLD_TOP_LEFT_QUARTER_1_FINGER_SWIPE_UP_AND_RIGHT(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_LEFT_QUARTER, GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_UP_AND_RIGHT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_left_quarter_1finger_swipe_up_and_right_key,
        R.string.pref_shortcut_hold_top_left_quarter_1finger_swipe_up_and_right_default),
    HOLD_TOP_LEFT_QUARTER_1_FINGER_SWIPE_DOWN_AND_LEFT(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_LEFT_QUARTER, GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_DOWN_AND_LEFT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_left_quarter_1finger_swipe_down_and_left_key,
        R.string.pref_shortcut_hold_top_left_quarter_1finger_swipe_down_and_left_default),
    HOLD_TOP_LEFT_QUARTER_1_FINGER_SWIPE_DOWN_AND_RIGHT(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_LEFT_QUARTER, GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_DOWN_AND_RIGHT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_left_quarter_1finger_swipe_down_and_right_key,
        R.string.pref_shortcut_hold_top_left_quarter_1finger_swipe_down_and_right_default),
    HOLD_TOP_LEFT_QUARTER_1_FINGER_SWIPE_LEFT_AND_UP(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_LEFT_QUARTER, GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_LEFT_AND_UP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_left_quarter_1finger_swipe_left_and_up_key,
        R.string.pref_shortcut_hold_top_left_quarter_1finger_swipe_left_and_up_default),
    HOLD_TOP_LEFT_QUARTER_1_FINGER_SWIPE_LEFT_AND_DOWN(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_LEFT_QUARTER, GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_LEFT_AND_DOWN),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_left_quarter_1finger_swipe_left_and_down_key,
        R.string.pref_shortcut_hold_top_left_quarter_1finger_swipe_left_and_down_default),
    HOLD_TOP_LEFT_QUARTER_1_FINGER_SWIPE_RIGHT_AND_UP(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_LEFT_QUARTER, GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_RIGHT_AND_UP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_left_quarter_1finger_swipe_right_and_up_key,
        R.string.pref_shortcut_hold_top_left_quarter_1finger_swipe_right_and_up_default),
    HOLD_TOP_LEFT_QUARTER_1_FINGER_SWIPE_RIGHT_AND_DOWN(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_LEFT_QUARTER, GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_RIGHT_AND_DOWN),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_left_quarter_1finger_swipe_right_and_down_key,
        R.string.pref_shortcut_hold_top_left_quarter_1finger_swipe_right_and_down_default),
    HOLD_TOP_LEFT_QUARTER_2_FINGER_TAP(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_LEFT_QUARTER, GestureManifold.GESTURE_HOLD_2_FINGER_TAP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_left_quarter_2finger_1tap_key,
        R.string.pref_shortcut_hold_top_left_quarter_2finger_1tap_default),
    HOLD_TOP_LEFT_QUARTER_2_FINGER_DOUBLE_TAP(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_LEFT_QUARTER, GestureManifold.GESTURE_HOLD_2_FINGER_DOUBLE_TAP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_left_quarter_2finger_2tap_key,
        R.string.pref_shortcut_hold_top_left_quarter_2finger_2tap_default),
    HOLD_TOP_LEFT_QUARTER_2_FINGER_TRIPLE_TAP(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_LEFT_QUARTER, GestureManifold.GESTURE_HOLD_2_FINGER_TRIPLE_TAP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_left_quarter_2finger_3tap_key,
        R.string.pref_shortcut_hold_top_left_quarter_2finger_3tap_default),
    HOLD_TOP_LEFT_QUARTER_2_FINGER_SWIPE_UP(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_LEFT_QUARTER, GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_UP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_left_quarter_2finger_swipe_up_key,
        R.string.pref_shortcut_hold_top_left_quarter_2finger_swipe_up_default),
    HOLD_TOP_LEFT_QUARTER_2_FINGER_SWIPE_DOWN(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_LEFT_QUARTER, GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_DOWN),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_left_quarter_2finger_swipe_down_key,
        R.string.pref_shortcut_hold_top_left_quarter_2finger_swipe_down_default),
    HOLD_TOP_LEFT_QUARTER_2_FINGER_SWIPE_LEFT(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_LEFT_QUARTER, GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_LEFT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_left_quarter_2finger_swipe_left_key,
        R.string.pref_shortcut_hold_top_left_quarter_2finger_swipe_left_default),
    HOLD_TOP_LEFT_QUARTER_2_FINGER_SWIPE_RIGHT(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_LEFT_QUARTER, GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_RIGHT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_left_quarter_2finger_swipe_right_key,
        R.string.pref_shortcut_hold_top_left_quarter_2finger_swipe_right_default),
    HOLD_TOP_LEFT_QUARTER_2_FINGER_SWIPE_UP_AND_DOWN(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_LEFT_QUARTER, GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_UP_AND_DOWN),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_left_quarter_2finger_swipe_up_and_down_key,
        R.string.pref_shortcut_hold_top_left_quarter_2finger_swipe_up_and_down_default),
    HOLD_TOP_LEFT_QUARTER_2_FINGER_SWIPE_DOWN_AND_UP(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_LEFT_QUARTER, GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_DOWN_AND_UP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_left_quarter_2finger_swipe_down_and_up_key,
        R.string.pref_shortcut_hold_top_left_quarter_2finger_swipe_down_and_up_default),
    HOLD_TOP_LEFT_QUARTER_2_FINGER_SWIPE_LEFT_AND_RIGHT(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_LEFT_QUARTER, GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_LEFT_AND_RIGHT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_left_quarter_2finger_swipe_left_and_right_key,
        R.string.pref_shortcut_hold_top_left_quarter_2finger_swipe_left_and_right_default),
    HOLD_TOP_LEFT_QUARTER_2_FINGER_SWIPE_RIGHT_AND_LEFT(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_LEFT_QUARTER, GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_RIGHT_AND_LEFT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_left_quarter_2finger_swipe_right_and_left_key,
        R.string.pref_shortcut_hold_top_left_quarter_2finger_swipe_right_and_left_default),
    HOLD_TOP_LEFT_QUARTER_2_FINGER_SWIPE_UP_AND_LEFT(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_LEFT_QUARTER, GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_UP_AND_LEFT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_left_quarter_2finger_swipe_up_and_left_key,
        R.string.pref_shortcut_hold_top_left_quarter_2finger_swipe_up_and_left_default),
    HOLD_TOP_LEFT_QUARTER_2_FINGER_SWIPE_UP_AND_RIGHT(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_LEFT_QUARTER, GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_UP_AND_RIGHT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_left_quarter_2finger_swipe_up_and_right_key,
        R.string.pref_shortcut_hold_top_left_quarter_2finger_swipe_up_and_right_default),
    HOLD_TOP_LEFT_QUARTER_2_FINGER_SWIPE_DOWN_AND_LEFT(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_LEFT_QUARTER, GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_DOWN_AND_LEFT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_left_quarter_2finger_swipe_down_and_left_key,
        R.string.pref_shortcut_hold_top_left_quarter_2finger_swipe_down_and_left_default),
    HOLD_TOP_LEFT_QUARTER_2_FINGER_SWIPE_DOWN_AND_RIGHT(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_LEFT_QUARTER, GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_DOWN_AND_RIGHT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_left_quarter_2finger_swipe_down_and_right_key,
        R.string.pref_shortcut_hold_top_left_quarter_2finger_swipe_down_and_right_default),
    HOLD_TOP_LEFT_QUARTER_2_FINGER_SWIPE_LEFT_AND_UP(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_LEFT_QUARTER, GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_LEFT_AND_UP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_left_quarter_2finger_swipe_left_and_up_key,
        R.string.pref_shortcut_hold_top_left_quarter_2finger_swipe_left_and_up_default),
    HOLD_TOP_LEFT_QUARTER_2_FINGER_SWIPE_LEFT_AND_DOWN(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_LEFT_QUARTER, GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_LEFT_AND_DOWN),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_left_quarter_2finger_swipe_left_and_down_key,
        R.string.pref_shortcut_hold_top_left_quarter_2finger_swipe_left_and_down_default),
    HOLD_TOP_LEFT_QUARTER_2_FINGER_SWIPE_RIGHT_AND_UP(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_LEFT_QUARTER, GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_RIGHT_AND_UP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_left_quarter_2finger_swipe_right_and_up_key,
        R.string.pref_shortcut_hold_top_left_quarter_2finger_swipe_right_and_up_default),
    HOLD_TOP_LEFT_QUARTER_2_FINGER_SWIPE_RIGHT_AND_DOWN(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_LEFT_QUARTER, GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_RIGHT_AND_DOWN),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_left_quarter_2finger_swipe_right_and_down_key,
        R.string.pref_shortcut_hold_top_left_quarter_2finger_swipe_right_and_down_default),
    HOLD_TOP_LEFT_QUARTER_3_FINGER_TAP(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_LEFT_QUARTER, GestureManifold.GESTURE_HOLD_3_FINGER_TAP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_left_quarter_3finger_1tap_key,
        R.string.pref_shortcut_hold_top_left_quarter_3finger_1tap_default),
    HOLD_TOP_LEFT_QUARTER_3_FINGER_DOUBLE_TAP(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_LEFT_QUARTER, GestureManifold.GESTURE_HOLD_3_FINGER_DOUBLE_TAP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_left_quarter_3finger_2tap_key,
        R.string.pref_shortcut_hold_top_left_quarter_3finger_2tap_default),
    HOLD_TOP_LEFT_QUARTER_3_FINGER_TRIPLE_TAP(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_LEFT_QUARTER, GestureManifold.GESTURE_HOLD_3_FINGER_TRIPLE_TAP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_left_quarter_3finger_3tap_key,
        R.string.pref_shortcut_hold_top_left_quarter_3finger_3tap_default),
    HOLD_TOP_LEFT_QUARTER_3_FINGER_SWIPE_UP(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_LEFT_QUARTER, GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_UP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_left_quarter_3finger_swipe_up_key,
        R.string.pref_shortcut_hold_top_left_quarter_3finger_swipe_up_default),
    HOLD_TOP_LEFT_QUARTER_3_FINGER_SWIPE_DOWN(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_LEFT_QUARTER, GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_DOWN),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_left_quarter_3finger_swipe_down_key,
        R.string.pref_shortcut_hold_top_left_quarter_3finger_swipe_down_default),
    HOLD_TOP_LEFT_QUARTER_3_FINGER_SWIPE_LEFT(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_LEFT_QUARTER, GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_LEFT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_left_quarter_3finger_swipe_left_key,
        R.string.pref_shortcut_hold_top_left_quarter_3finger_swipe_left_default),
    HOLD_TOP_LEFT_QUARTER_3_FINGER_SWIPE_RIGHT(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_LEFT_QUARTER, GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_RIGHT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_left_quarter_3finger_swipe_right_key,
        R.string.pref_shortcut_hold_top_left_quarter_3finger_swipe_right_default),
    HOLD_TOP_LEFT_QUARTER_3_FINGER_SWIPE_UP_AND_DOWN(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_LEFT_QUARTER, GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_UP_AND_DOWN),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_left_quarter_3finger_swipe_up_and_down_key,
        R.string.pref_shortcut_hold_top_left_quarter_3finger_swipe_up_and_down_default),
    HOLD_TOP_LEFT_QUARTER_3_FINGER_SWIPE_DOWN_AND_UP(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_LEFT_QUARTER, GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_DOWN_AND_UP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_left_quarter_3finger_swipe_down_and_up_key,
        R.string.pref_shortcut_hold_top_left_quarter_3finger_swipe_down_and_up_default),
    HOLD_TOP_LEFT_QUARTER_3_FINGER_SWIPE_LEFT_AND_RIGHT(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_LEFT_QUARTER, GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_LEFT_AND_RIGHT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_left_quarter_3finger_swipe_left_and_right_key,
        R.string.pref_shortcut_hold_top_left_quarter_3finger_swipe_left_and_right_default),
    HOLD_TOP_LEFT_QUARTER_3_FINGER_SWIPE_RIGHT_AND_LEFT(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_LEFT_QUARTER, GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_RIGHT_AND_LEFT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_left_quarter_3finger_swipe_right_and_left_key,
        R.string.pref_shortcut_hold_top_left_quarter_3finger_swipe_right_and_left_default),
    HOLD_TOP_LEFT_QUARTER_3_FINGER_SWIPE_UP_AND_LEFT(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_LEFT_QUARTER, GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_UP_AND_LEFT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_left_quarter_3finger_swipe_up_and_left_key,
        R.string.pref_shortcut_hold_top_left_quarter_3finger_swipe_up_and_left_default),
    HOLD_TOP_LEFT_QUARTER_3_FINGER_SWIPE_UP_AND_RIGHT(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_LEFT_QUARTER, GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_UP_AND_RIGHT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_left_quarter_3finger_swipe_up_and_right_key,
        R.string.pref_shortcut_hold_top_left_quarter_3finger_swipe_up_and_right_default),
    HOLD_TOP_LEFT_QUARTER_3_FINGER_SWIPE_DOWN_AND_LEFT(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_LEFT_QUARTER, GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_DOWN_AND_LEFT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_left_quarter_3finger_swipe_down_and_left_key,
        R.string.pref_shortcut_hold_top_left_quarter_3finger_swipe_down_and_left_default),
    HOLD_TOP_LEFT_QUARTER_3_FINGER_SWIPE_DOWN_AND_RIGHT(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_LEFT_QUARTER, GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_DOWN_AND_RIGHT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_left_quarter_3finger_swipe_down_and_right_key,
        R.string.pref_shortcut_hold_top_left_quarter_3finger_swipe_down_and_right_default),
    HOLD_TOP_LEFT_QUARTER_3_FINGER_SWIPE_LEFT_AND_UP(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_LEFT_QUARTER, GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_LEFT_AND_UP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_left_quarter_3finger_swipe_left_and_up_key,
        R.string.pref_shortcut_hold_top_left_quarter_3finger_swipe_left_and_up_default),
    HOLD_TOP_LEFT_QUARTER_3_FINGER_SWIPE_LEFT_AND_DOWN(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_LEFT_QUARTER, GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_LEFT_AND_DOWN),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_left_quarter_3finger_swipe_left_and_down_key,
        R.string.pref_shortcut_hold_top_left_quarter_3finger_swipe_left_and_down_default),
    HOLD_TOP_LEFT_QUARTER_3_FINGER_SWIPE_RIGHT_AND_UP(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_LEFT_QUARTER, GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_RIGHT_AND_UP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_left_quarter_3finger_swipe_right_and_up_key,
        R.string.pref_shortcut_hold_top_left_quarter_3finger_swipe_right_and_up_default),
    HOLD_TOP_LEFT_QUARTER_3_FINGER_SWIPE_RIGHT_AND_DOWN(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_LEFT_QUARTER, GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_RIGHT_AND_DOWN),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_left_quarter_3finger_swipe_right_and_down_key,
        R.string.pref_shortcut_hold_top_left_quarter_3finger_swipe_right_and_down_default),
    HOLD_TOP_LEFT_QUARTER_EDGE_SWIPE_DOWN_FROM_TOP(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_LEFT_QUARTER, GestureManifold.GESTURE_HOLD_EDGE_SWIPE_DOWN_FROM_TOP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_left_quarter_edge_top_down_key,
        R.string.pref_shortcut_hold_top_left_quarter_edge_top_down_default),
    HOLD_TOP_LEFT_QUARTER_EDGE_SWIPE_UP_FROM_BOTTOM(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_LEFT_QUARTER, GestureManifold.GESTURE_HOLD_EDGE_SWIPE_UP_FROM_BOTTOM),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_left_quarter_edge_bottom_up_key,
        R.string.pref_shortcut_hold_top_left_quarter_edge_bottom_up_default),
    HOLD_TOP_LEFT_QUARTER_EDGE_SWIPE_RIGHT_FROM_LEFT(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_LEFT_QUARTER, GestureManifold.GESTURE_HOLD_EDGE_SWIPE_RIGHT_FROM_LEFT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_left_quarter_edge_left_right_key,
        R.string.pref_shortcut_hold_top_left_quarter_edge_left_right_default),
    HOLD_TOP_LEFT_QUARTER_EDGE_SWIPE_LEFT_FROM_RIGHT(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_LEFT_QUARTER, GestureManifold.GESTURE_HOLD_EDGE_SWIPE_LEFT_FROM_RIGHT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_left_quarter_edge_right_left_key,
        R.string.pref_shortcut_hold_top_left_quarter_edge_right_left_default),
    HOLD_TOP_LEFT_QUARTER_EDGE_SWIPE_UP_ALONG_LEFT(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_LEFT_QUARTER, GestureManifold.GESTURE_HOLD_EDGE_SWIPE_UP_ALONG_LEFT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_left_quarter_edge_along_left_up_key,
        R.string.pref_shortcut_hold_top_left_quarter_edge_along_left_up_default),
    HOLD_TOP_LEFT_QUARTER_EDGE_SWIPE_DOWN_ALONG_LEFT(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_LEFT_QUARTER, GestureManifold.GESTURE_HOLD_EDGE_SWIPE_DOWN_ALONG_LEFT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_left_quarter_edge_along_left_down_key,
        R.string.pref_shortcut_hold_top_left_quarter_edge_along_left_down_default),
    HOLD_TOP_LEFT_QUARTER_EDGE_SWIPE_UP_ALONG_RIGHT(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_LEFT_QUARTER, GestureManifold.GESTURE_HOLD_EDGE_SWIPE_UP_ALONG_RIGHT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_left_quarter_edge_along_right_up_key,
        R.string.pref_shortcut_hold_top_left_quarter_edge_along_right_up_default),
    HOLD_TOP_LEFT_QUARTER_EDGE_SWIPE_DOWN_ALONG_RIGHT(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_LEFT_QUARTER, GestureManifold.GESTURE_HOLD_EDGE_SWIPE_DOWN_ALONG_RIGHT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_left_quarter_edge_along_right_down_key,
        R.string.pref_shortcut_hold_top_left_quarter_edge_along_right_down_default),
    HOLD_TOP_LEFT_QUARTER_EDGE_SWIPE_LEFT_ALONG_TOP(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_LEFT_QUARTER, GestureManifold.GESTURE_HOLD_EDGE_SWIPE_LEFT_ALONG_TOP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_left_quarter_edge_along_top_left_key,
        R.string.pref_shortcut_hold_top_left_quarter_edge_along_top_left_default),
    HOLD_TOP_LEFT_QUARTER_EDGE_SWIPE_RIGHT_ALONG_TOP(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_LEFT_QUARTER, GestureManifold.GESTURE_HOLD_EDGE_SWIPE_RIGHT_ALONG_TOP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_left_quarter_edge_along_top_right_key,
        R.string.pref_shortcut_hold_top_left_quarter_edge_along_top_right_default),
    HOLD_TOP_LEFT_QUARTER_EDGE_SWIPE_LEFT_ALONG_BOTTOM(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_LEFT_QUARTER, GestureManifold.GESTURE_HOLD_EDGE_SWIPE_LEFT_ALONG_BOTTOM),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_left_quarter_edge_along_bottom_left_key,
        R.string.pref_shortcut_hold_top_left_quarter_edge_along_bottom_left_default),
    HOLD_TOP_LEFT_QUARTER_EDGE_SWIPE_RIGHT_ALONG_BOTTOM(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_LEFT_QUARTER, GestureManifold.GESTURE_HOLD_EDGE_SWIPE_RIGHT_ALONG_BOTTOM),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_left_quarter_edge_along_bottom_right_key,
        R.string.pref_shortcut_hold_top_left_quarter_edge_along_bottom_right_default),
    HOLD_TOP_LEFT_QUARTER_CORNER_TOP_LEFT_TAP(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_LEFT_QUARTER, GestureManifold.GESTURE_HOLD_CORNER_TOP_LEFT_TAP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_left_quarter_corner_top_left_tap_key,
        R.string.pref_shortcut_hold_top_left_quarter_corner_top_left_tap_default),
    HOLD_TOP_LEFT_QUARTER_CORNER_TOP_LEFT_DOUBLE_TAP(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_LEFT_QUARTER, GestureManifold.GESTURE_HOLD_CORNER_TOP_LEFT_DOUBLE_TAP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_left_quarter_corner_top_left_double_tap_key,
        R.string.pref_shortcut_hold_top_left_quarter_corner_top_left_double_tap_default),
    HOLD_TOP_LEFT_QUARTER_CORNER_TOP_LEFT_TRIPLE_TAP(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_LEFT_QUARTER, GestureManifold.GESTURE_HOLD_CORNER_TOP_LEFT_TRIPLE_TAP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_left_quarter_corner_top_left_triple_tap_key,
        R.string.pref_shortcut_hold_top_left_quarter_corner_top_left_triple_tap_default),
    HOLD_TOP_LEFT_QUARTER_CORNER_TOP_RIGHT_TAP(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_LEFT_QUARTER, GestureManifold.GESTURE_HOLD_CORNER_TOP_RIGHT_TAP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_left_quarter_corner_top_right_tap_key,
        R.string.pref_shortcut_hold_top_left_quarter_corner_top_right_tap_default),
    HOLD_TOP_LEFT_QUARTER_CORNER_TOP_RIGHT_DOUBLE_TAP(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_LEFT_QUARTER, GestureManifold.GESTURE_HOLD_CORNER_TOP_RIGHT_DOUBLE_TAP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_left_quarter_corner_top_right_double_tap_key,
        R.string.pref_shortcut_hold_top_left_quarter_corner_top_right_double_tap_default),
    HOLD_TOP_LEFT_QUARTER_CORNER_TOP_RIGHT_TRIPLE_TAP(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_LEFT_QUARTER, GestureManifold.GESTURE_HOLD_CORNER_TOP_RIGHT_TRIPLE_TAP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_left_quarter_corner_top_right_triple_tap_key,
        R.string.pref_shortcut_hold_top_left_quarter_corner_top_right_triple_tap_default),
    HOLD_TOP_LEFT_QUARTER_CORNER_BOTTOM_LEFT_TAP(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_LEFT_QUARTER, GestureManifold.GESTURE_HOLD_CORNER_BOTTOM_LEFT_TAP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_left_quarter_corner_bottom_left_tap_key,
        R.string.pref_shortcut_hold_top_left_quarter_corner_bottom_left_tap_default),
    HOLD_TOP_LEFT_QUARTER_CORNER_BOTTOM_LEFT_DOUBLE_TAP(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_LEFT_QUARTER, GestureManifold.GESTURE_HOLD_CORNER_BOTTOM_LEFT_DOUBLE_TAP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_left_quarter_corner_bottom_left_double_tap_key,
        R.string.pref_shortcut_hold_top_left_quarter_corner_bottom_left_double_tap_default),
    HOLD_TOP_LEFT_QUARTER_CORNER_BOTTOM_LEFT_TRIPLE_TAP(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_LEFT_QUARTER, GestureManifold.GESTURE_HOLD_CORNER_BOTTOM_LEFT_TRIPLE_TAP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_left_quarter_corner_bottom_left_triple_tap_key,
        R.string.pref_shortcut_hold_top_left_quarter_corner_bottom_left_triple_tap_default),
    HOLD_TOP_LEFT_QUARTER_CORNER_BOTTOM_RIGHT_TAP(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_LEFT_QUARTER, GestureManifold.GESTURE_HOLD_CORNER_BOTTOM_RIGHT_TAP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_left_quarter_corner_bottom_right_tap_key,
        R.string.pref_shortcut_hold_top_left_quarter_corner_bottom_right_tap_default),
    HOLD_TOP_LEFT_QUARTER_CORNER_BOTTOM_RIGHT_DOUBLE_TAP(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_LEFT_QUARTER, GestureManifold.GESTURE_HOLD_CORNER_BOTTOM_RIGHT_DOUBLE_TAP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_left_quarter_corner_bottom_right_double_tap_key,
        R.string.pref_shortcut_hold_top_left_quarter_corner_bottom_right_double_tap_default),
    HOLD_TOP_LEFT_QUARTER_CORNER_BOTTOM_RIGHT_TRIPLE_TAP(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_LEFT_QUARTER, GestureManifold.GESTURE_HOLD_CORNER_BOTTOM_RIGHT_TRIPLE_TAP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_left_quarter_corner_bottom_right_triple_tap_key,
        R.string.pref_shortcut_hold_top_left_quarter_corner_bottom_right_triple_tap_default),
    HOLD_TOP_LEFT_QUARTER_2_FINGER_ROTATE_CLOCKWISE(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_LEFT_QUARTER, GestureManifold.GESTURE_HOLD_2_FINGER_ROTATE_CLOCKWISE),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_left_quarter_2finger_rotate_clockwise_key,
        R.string.pref_shortcut_hold_top_left_quarter_2finger_rotate_clockwise_default),
    HOLD_TOP_LEFT_QUARTER_2_FINGER_ROTATE_COUNTERCLOCKWISE(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_LEFT_QUARTER, GestureManifold.GESTURE_HOLD_2_FINGER_ROTATE_COUNTERCLOCKWISE),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_left_quarter_2finger_rotate_counterclockwise_key,
        R.string.pref_shortcut_hold_top_left_quarter_2finger_rotate_counterclockwise_default),
    HOLD_TOP_RIGHT_QUARTER_1_FINGER_TAP(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_RIGHT_QUARTER, GestureManifold.GESTURE_HOLD_1_FINGER_TAP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_right_quarter_1finger_1tap_key,
        R.string.pref_shortcut_hold_top_right_quarter_1finger_1tap_default),
    HOLD_TOP_RIGHT_QUARTER_1_FINGER_DOUBLE_TAP(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_RIGHT_QUARTER, GestureManifold.GESTURE_HOLD_1_FINGER_DOUBLE_TAP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_right_quarter_1finger_2tap_key,
        R.string.pref_shortcut_hold_top_right_quarter_1finger_2tap_default),
    HOLD_TOP_RIGHT_QUARTER_1_FINGER_TRIPLE_TAP(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_RIGHT_QUARTER, GestureManifold.GESTURE_HOLD_1_FINGER_TRIPLE_TAP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_right_quarter_1finger_3tap_key,
        R.string.pref_shortcut_hold_top_right_quarter_1finger_3tap_default),
    HOLD_TOP_RIGHT_QUARTER_1_FINGER_SWIPE_UP(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_RIGHT_QUARTER, GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_UP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_right_quarter_1finger_swipe_up_key,
        R.string.pref_shortcut_hold_top_right_quarter_1finger_swipe_up_default),
    HOLD_TOP_RIGHT_QUARTER_1_FINGER_SWIPE_DOWN(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_RIGHT_QUARTER, GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_DOWN),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_right_quarter_1finger_swipe_down_key,
        R.string.pref_shortcut_hold_top_right_quarter_1finger_swipe_down_default),
    HOLD_TOP_RIGHT_QUARTER_1_FINGER_SWIPE_LEFT(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_RIGHT_QUARTER, GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_LEFT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_right_quarter_1finger_swipe_left_key,
        R.string.pref_shortcut_hold_top_right_quarter_1finger_swipe_left_default),
    HOLD_TOP_RIGHT_QUARTER_1_FINGER_SWIPE_RIGHT(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_RIGHT_QUARTER, GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_RIGHT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_right_quarter_1finger_swipe_right_key,
        R.string.pref_shortcut_hold_top_right_quarter_1finger_swipe_right_default),
    HOLD_TOP_RIGHT_QUARTER_1_FINGER_SWIPE_UP_AND_DOWN(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_RIGHT_QUARTER, GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_UP_AND_DOWN),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_right_quarter_1finger_swipe_up_and_down_key,
        R.string.pref_shortcut_hold_top_right_quarter_1finger_swipe_up_and_down_default),
    HOLD_TOP_RIGHT_QUARTER_1_FINGER_SWIPE_DOWN_AND_UP(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_RIGHT_QUARTER, GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_DOWN_AND_UP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_right_quarter_1finger_swipe_down_and_up_key,
        R.string.pref_shortcut_hold_top_right_quarter_1finger_swipe_down_and_up_default),
    HOLD_TOP_RIGHT_QUARTER_1_FINGER_SWIPE_LEFT_AND_RIGHT(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_RIGHT_QUARTER, GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_LEFT_AND_RIGHT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_right_quarter_1finger_swipe_left_and_right_key,
        R.string.pref_shortcut_hold_top_right_quarter_1finger_swipe_left_and_right_default),
    HOLD_TOP_RIGHT_QUARTER_1_FINGER_SWIPE_RIGHT_AND_LEFT(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_RIGHT_QUARTER, GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_RIGHT_AND_LEFT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_right_quarter_1finger_swipe_right_and_left_key,
        R.string.pref_shortcut_hold_top_right_quarter_1finger_swipe_right_and_left_default),
    HOLD_TOP_RIGHT_QUARTER_1_FINGER_SWIPE_UP_AND_LEFT(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_RIGHT_QUARTER, GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_UP_AND_LEFT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_right_quarter_1finger_swipe_up_and_left_key,
        R.string.pref_shortcut_hold_top_right_quarter_1finger_swipe_up_and_left_default),
    HOLD_TOP_RIGHT_QUARTER_1_FINGER_SWIPE_UP_AND_RIGHT(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_RIGHT_QUARTER, GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_UP_AND_RIGHT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_right_quarter_1finger_swipe_up_and_right_key,
        R.string.pref_shortcut_hold_top_right_quarter_1finger_swipe_up_and_right_default),
    HOLD_TOP_RIGHT_QUARTER_1_FINGER_SWIPE_DOWN_AND_LEFT(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_RIGHT_QUARTER, GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_DOWN_AND_LEFT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_right_quarter_1finger_swipe_down_and_left_key,
        R.string.pref_shortcut_hold_top_right_quarter_1finger_swipe_down_and_left_default),
    HOLD_TOP_RIGHT_QUARTER_1_FINGER_SWIPE_DOWN_AND_RIGHT(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_RIGHT_QUARTER, GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_DOWN_AND_RIGHT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_right_quarter_1finger_swipe_down_and_right_key,
        R.string.pref_shortcut_hold_top_right_quarter_1finger_swipe_down_and_right_default),
    HOLD_TOP_RIGHT_QUARTER_1_FINGER_SWIPE_LEFT_AND_UP(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_RIGHT_QUARTER, GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_LEFT_AND_UP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_right_quarter_1finger_swipe_left_and_up_key,
        R.string.pref_shortcut_hold_top_right_quarter_1finger_swipe_left_and_up_default),
    HOLD_TOP_RIGHT_QUARTER_1_FINGER_SWIPE_LEFT_AND_DOWN(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_RIGHT_QUARTER, GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_LEFT_AND_DOWN),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_right_quarter_1finger_swipe_left_and_down_key,
        R.string.pref_shortcut_hold_top_right_quarter_1finger_swipe_left_and_down_default),
    HOLD_TOP_RIGHT_QUARTER_1_FINGER_SWIPE_RIGHT_AND_UP(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_RIGHT_QUARTER, GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_RIGHT_AND_UP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_right_quarter_1finger_swipe_right_and_up_key,
        R.string.pref_shortcut_hold_top_right_quarter_1finger_swipe_right_and_up_default),
    HOLD_TOP_RIGHT_QUARTER_1_FINGER_SWIPE_RIGHT_AND_DOWN(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_RIGHT_QUARTER, GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_RIGHT_AND_DOWN),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_right_quarter_1finger_swipe_right_and_down_key,
        R.string.pref_shortcut_hold_top_right_quarter_1finger_swipe_right_and_down_default),
    HOLD_TOP_RIGHT_QUARTER_2_FINGER_TAP(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_RIGHT_QUARTER, GestureManifold.GESTURE_HOLD_2_FINGER_TAP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_right_quarter_2finger_1tap_key,
        R.string.pref_shortcut_hold_top_right_quarter_2finger_1tap_default),
    HOLD_TOP_RIGHT_QUARTER_2_FINGER_DOUBLE_TAP(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_RIGHT_QUARTER, GestureManifold.GESTURE_HOLD_2_FINGER_DOUBLE_TAP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_right_quarter_2finger_2tap_key,
        R.string.pref_shortcut_hold_top_right_quarter_2finger_2tap_default),
    HOLD_TOP_RIGHT_QUARTER_2_FINGER_TRIPLE_TAP(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_RIGHT_QUARTER, GestureManifold.GESTURE_HOLD_2_FINGER_TRIPLE_TAP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_right_quarter_2finger_3tap_key,
        R.string.pref_shortcut_hold_top_right_quarter_2finger_3tap_default),
    HOLD_TOP_RIGHT_QUARTER_2_FINGER_SWIPE_UP(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_RIGHT_QUARTER, GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_UP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_right_quarter_2finger_swipe_up_key,
        R.string.pref_shortcut_hold_top_right_quarter_2finger_swipe_up_default),
    HOLD_TOP_RIGHT_QUARTER_2_FINGER_SWIPE_DOWN(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_RIGHT_QUARTER, GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_DOWN),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_right_quarter_2finger_swipe_down_key,
        R.string.pref_shortcut_hold_top_right_quarter_2finger_swipe_down_default),
    HOLD_TOP_RIGHT_QUARTER_2_FINGER_SWIPE_LEFT(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_RIGHT_QUARTER, GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_LEFT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_right_quarter_2finger_swipe_left_key,
        R.string.pref_shortcut_hold_top_right_quarter_2finger_swipe_left_default),
    HOLD_TOP_RIGHT_QUARTER_2_FINGER_SWIPE_RIGHT(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_RIGHT_QUARTER, GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_RIGHT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_right_quarter_2finger_swipe_right_key,
        R.string.pref_shortcut_hold_top_right_quarter_2finger_swipe_right_default),
    HOLD_TOP_RIGHT_QUARTER_2_FINGER_SWIPE_UP_AND_DOWN(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_RIGHT_QUARTER, GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_UP_AND_DOWN),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_right_quarter_2finger_swipe_up_and_down_key,
        R.string.pref_shortcut_hold_top_right_quarter_2finger_swipe_up_and_down_default),
    HOLD_TOP_RIGHT_QUARTER_2_FINGER_SWIPE_DOWN_AND_UP(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_RIGHT_QUARTER, GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_DOWN_AND_UP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_right_quarter_2finger_swipe_down_and_up_key,
        R.string.pref_shortcut_hold_top_right_quarter_2finger_swipe_down_and_up_default),
    HOLD_TOP_RIGHT_QUARTER_2_FINGER_SWIPE_LEFT_AND_RIGHT(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_RIGHT_QUARTER, GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_LEFT_AND_RIGHT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_right_quarter_2finger_swipe_left_and_right_key,
        R.string.pref_shortcut_hold_top_right_quarter_2finger_swipe_left_and_right_default),
    HOLD_TOP_RIGHT_QUARTER_2_FINGER_SWIPE_RIGHT_AND_LEFT(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_RIGHT_QUARTER, GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_RIGHT_AND_LEFT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_right_quarter_2finger_swipe_right_and_left_key,
        R.string.pref_shortcut_hold_top_right_quarter_2finger_swipe_right_and_left_default),
    HOLD_TOP_RIGHT_QUARTER_2_FINGER_SWIPE_UP_AND_LEFT(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_RIGHT_QUARTER, GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_UP_AND_LEFT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_right_quarter_2finger_swipe_up_and_left_key,
        R.string.pref_shortcut_hold_top_right_quarter_2finger_swipe_up_and_left_default),
    HOLD_TOP_RIGHT_QUARTER_2_FINGER_SWIPE_UP_AND_RIGHT(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_RIGHT_QUARTER, GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_UP_AND_RIGHT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_right_quarter_2finger_swipe_up_and_right_key,
        R.string.pref_shortcut_hold_top_right_quarter_2finger_swipe_up_and_right_default),
    HOLD_TOP_RIGHT_QUARTER_2_FINGER_SWIPE_DOWN_AND_LEFT(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_RIGHT_QUARTER, GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_DOWN_AND_LEFT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_right_quarter_2finger_swipe_down_and_left_key,
        R.string.pref_shortcut_hold_top_right_quarter_2finger_swipe_down_and_left_default),
    HOLD_TOP_RIGHT_QUARTER_2_FINGER_SWIPE_DOWN_AND_RIGHT(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_RIGHT_QUARTER, GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_DOWN_AND_RIGHT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_right_quarter_2finger_swipe_down_and_right_key,
        R.string.pref_shortcut_hold_top_right_quarter_2finger_swipe_down_and_right_default),
    HOLD_TOP_RIGHT_QUARTER_2_FINGER_SWIPE_LEFT_AND_UP(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_RIGHT_QUARTER, GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_LEFT_AND_UP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_right_quarter_2finger_swipe_left_and_up_key,
        R.string.pref_shortcut_hold_top_right_quarter_2finger_swipe_left_and_up_default),
    HOLD_TOP_RIGHT_QUARTER_2_FINGER_SWIPE_LEFT_AND_DOWN(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_RIGHT_QUARTER, GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_LEFT_AND_DOWN),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_right_quarter_2finger_swipe_left_and_down_key,
        R.string.pref_shortcut_hold_top_right_quarter_2finger_swipe_left_and_down_default),
    HOLD_TOP_RIGHT_QUARTER_2_FINGER_SWIPE_RIGHT_AND_UP(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_RIGHT_QUARTER, GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_RIGHT_AND_UP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_right_quarter_2finger_swipe_right_and_up_key,
        R.string.pref_shortcut_hold_top_right_quarter_2finger_swipe_right_and_up_default),
    HOLD_TOP_RIGHT_QUARTER_2_FINGER_SWIPE_RIGHT_AND_DOWN(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_RIGHT_QUARTER, GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_RIGHT_AND_DOWN),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_right_quarter_2finger_swipe_right_and_down_key,
        R.string.pref_shortcut_hold_top_right_quarter_2finger_swipe_right_and_down_default),
    HOLD_TOP_RIGHT_QUARTER_3_FINGER_TAP(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_RIGHT_QUARTER, GestureManifold.GESTURE_HOLD_3_FINGER_TAP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_right_quarter_3finger_1tap_key,
        R.string.pref_shortcut_hold_top_right_quarter_3finger_1tap_default),
    HOLD_TOP_RIGHT_QUARTER_3_FINGER_DOUBLE_TAP(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_RIGHT_QUARTER, GestureManifold.GESTURE_HOLD_3_FINGER_DOUBLE_TAP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_right_quarter_3finger_2tap_key,
        R.string.pref_shortcut_hold_top_right_quarter_3finger_2tap_default),
    HOLD_TOP_RIGHT_QUARTER_3_FINGER_TRIPLE_TAP(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_RIGHT_QUARTER, GestureManifold.GESTURE_HOLD_3_FINGER_TRIPLE_TAP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_right_quarter_3finger_3tap_key,
        R.string.pref_shortcut_hold_top_right_quarter_3finger_3tap_default),
    HOLD_TOP_RIGHT_QUARTER_3_FINGER_SWIPE_UP(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_RIGHT_QUARTER, GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_UP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_right_quarter_3finger_swipe_up_key,
        R.string.pref_shortcut_hold_top_right_quarter_3finger_swipe_up_default),
    HOLD_TOP_RIGHT_QUARTER_3_FINGER_SWIPE_DOWN(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_RIGHT_QUARTER, GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_DOWN),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_right_quarter_3finger_swipe_down_key,
        R.string.pref_shortcut_hold_top_right_quarter_3finger_swipe_down_default),
    HOLD_TOP_RIGHT_QUARTER_3_FINGER_SWIPE_LEFT(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_RIGHT_QUARTER, GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_LEFT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_right_quarter_3finger_swipe_left_key,
        R.string.pref_shortcut_hold_top_right_quarter_3finger_swipe_left_default),
    HOLD_TOP_RIGHT_QUARTER_3_FINGER_SWIPE_RIGHT(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_RIGHT_QUARTER, GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_RIGHT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_right_quarter_3finger_swipe_right_key,
        R.string.pref_shortcut_hold_top_right_quarter_3finger_swipe_right_default),
    HOLD_TOP_RIGHT_QUARTER_3_FINGER_SWIPE_UP_AND_DOWN(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_RIGHT_QUARTER, GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_UP_AND_DOWN),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_right_quarter_3finger_swipe_up_and_down_key,
        R.string.pref_shortcut_hold_top_right_quarter_3finger_swipe_up_and_down_default),
    HOLD_TOP_RIGHT_QUARTER_3_FINGER_SWIPE_DOWN_AND_UP(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_RIGHT_QUARTER, GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_DOWN_AND_UP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_right_quarter_3finger_swipe_down_and_up_key,
        R.string.pref_shortcut_hold_top_right_quarter_3finger_swipe_down_and_up_default),
    HOLD_TOP_RIGHT_QUARTER_3_FINGER_SWIPE_LEFT_AND_RIGHT(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_RIGHT_QUARTER, GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_LEFT_AND_RIGHT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_right_quarter_3finger_swipe_left_and_right_key,
        R.string.pref_shortcut_hold_top_right_quarter_3finger_swipe_left_and_right_default),
    HOLD_TOP_RIGHT_QUARTER_3_FINGER_SWIPE_RIGHT_AND_LEFT(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_RIGHT_QUARTER, GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_RIGHT_AND_LEFT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_right_quarter_3finger_swipe_right_and_left_key,
        R.string.pref_shortcut_hold_top_right_quarter_3finger_swipe_right_and_left_default),
    HOLD_TOP_RIGHT_QUARTER_3_FINGER_SWIPE_UP_AND_LEFT(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_RIGHT_QUARTER, GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_UP_AND_LEFT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_right_quarter_3finger_swipe_up_and_left_key,
        R.string.pref_shortcut_hold_top_right_quarter_3finger_swipe_up_and_left_default),
    HOLD_TOP_RIGHT_QUARTER_3_FINGER_SWIPE_UP_AND_RIGHT(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_RIGHT_QUARTER, GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_UP_AND_RIGHT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_right_quarter_3finger_swipe_up_and_right_key,
        R.string.pref_shortcut_hold_top_right_quarter_3finger_swipe_up_and_right_default),
    HOLD_TOP_RIGHT_QUARTER_3_FINGER_SWIPE_DOWN_AND_LEFT(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_RIGHT_QUARTER, GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_DOWN_AND_LEFT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_right_quarter_3finger_swipe_down_and_left_key,
        R.string.pref_shortcut_hold_top_right_quarter_3finger_swipe_down_and_left_default),
    HOLD_TOP_RIGHT_QUARTER_3_FINGER_SWIPE_DOWN_AND_RIGHT(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_RIGHT_QUARTER, GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_DOWN_AND_RIGHT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_right_quarter_3finger_swipe_down_and_right_key,
        R.string.pref_shortcut_hold_top_right_quarter_3finger_swipe_down_and_right_default),
    HOLD_TOP_RIGHT_QUARTER_3_FINGER_SWIPE_LEFT_AND_UP(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_RIGHT_QUARTER, GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_LEFT_AND_UP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_right_quarter_3finger_swipe_left_and_up_key,
        R.string.pref_shortcut_hold_top_right_quarter_3finger_swipe_left_and_up_default),
    HOLD_TOP_RIGHT_QUARTER_3_FINGER_SWIPE_LEFT_AND_DOWN(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_RIGHT_QUARTER, GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_LEFT_AND_DOWN),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_right_quarter_3finger_swipe_left_and_down_key,
        R.string.pref_shortcut_hold_top_right_quarter_3finger_swipe_left_and_down_default),
    HOLD_TOP_RIGHT_QUARTER_3_FINGER_SWIPE_RIGHT_AND_UP(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_RIGHT_QUARTER, GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_RIGHT_AND_UP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_right_quarter_3finger_swipe_right_and_up_key,
        R.string.pref_shortcut_hold_top_right_quarter_3finger_swipe_right_and_up_default),
    HOLD_TOP_RIGHT_QUARTER_3_FINGER_SWIPE_RIGHT_AND_DOWN(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_RIGHT_QUARTER, GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_RIGHT_AND_DOWN),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_right_quarter_3finger_swipe_right_and_down_key,
        R.string.pref_shortcut_hold_top_right_quarter_3finger_swipe_right_and_down_default),
    HOLD_TOP_RIGHT_QUARTER_EDGE_SWIPE_DOWN_FROM_TOP(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_RIGHT_QUARTER, GestureManifold.GESTURE_HOLD_EDGE_SWIPE_DOWN_FROM_TOP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_right_quarter_edge_top_down_key,
        R.string.pref_shortcut_hold_top_right_quarter_edge_top_down_default),
    HOLD_TOP_RIGHT_QUARTER_EDGE_SWIPE_UP_FROM_BOTTOM(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_RIGHT_QUARTER, GestureManifold.GESTURE_HOLD_EDGE_SWIPE_UP_FROM_BOTTOM),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_right_quarter_edge_bottom_up_key,
        R.string.pref_shortcut_hold_top_right_quarter_edge_bottom_up_default),
    HOLD_TOP_RIGHT_QUARTER_EDGE_SWIPE_RIGHT_FROM_LEFT(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_RIGHT_QUARTER, GestureManifold.GESTURE_HOLD_EDGE_SWIPE_RIGHT_FROM_LEFT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_right_quarter_edge_left_right_key,
        R.string.pref_shortcut_hold_top_right_quarter_edge_left_right_default),
    HOLD_TOP_RIGHT_QUARTER_EDGE_SWIPE_LEFT_FROM_RIGHT(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_RIGHT_QUARTER, GestureManifold.GESTURE_HOLD_EDGE_SWIPE_LEFT_FROM_RIGHT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_right_quarter_edge_right_left_key,
        R.string.pref_shortcut_hold_top_right_quarter_edge_right_left_default),
    HOLD_TOP_RIGHT_QUARTER_EDGE_SWIPE_UP_ALONG_LEFT(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_RIGHT_QUARTER, GestureManifold.GESTURE_HOLD_EDGE_SWIPE_UP_ALONG_LEFT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_right_quarter_edge_along_left_up_key,
        R.string.pref_shortcut_hold_top_right_quarter_edge_along_left_up_default),
    HOLD_TOP_RIGHT_QUARTER_EDGE_SWIPE_DOWN_ALONG_LEFT(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_RIGHT_QUARTER, GestureManifold.GESTURE_HOLD_EDGE_SWIPE_DOWN_ALONG_LEFT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_right_quarter_edge_along_left_down_key,
        R.string.pref_shortcut_hold_top_right_quarter_edge_along_left_down_default),
    HOLD_TOP_RIGHT_QUARTER_EDGE_SWIPE_UP_ALONG_RIGHT(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_RIGHT_QUARTER, GestureManifold.GESTURE_HOLD_EDGE_SWIPE_UP_ALONG_RIGHT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_right_quarter_edge_along_right_up_key,
        R.string.pref_shortcut_hold_top_right_quarter_edge_along_right_up_default),
    HOLD_TOP_RIGHT_QUARTER_EDGE_SWIPE_DOWN_ALONG_RIGHT(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_RIGHT_QUARTER, GestureManifold.GESTURE_HOLD_EDGE_SWIPE_DOWN_ALONG_RIGHT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_right_quarter_edge_along_right_down_key,
        R.string.pref_shortcut_hold_top_right_quarter_edge_along_right_down_default),
    HOLD_TOP_RIGHT_QUARTER_EDGE_SWIPE_LEFT_ALONG_TOP(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_RIGHT_QUARTER, GestureManifold.GESTURE_HOLD_EDGE_SWIPE_LEFT_ALONG_TOP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_right_quarter_edge_along_top_left_key,
        R.string.pref_shortcut_hold_top_right_quarter_edge_along_top_left_default),
    HOLD_TOP_RIGHT_QUARTER_EDGE_SWIPE_RIGHT_ALONG_TOP(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_RIGHT_QUARTER, GestureManifold.GESTURE_HOLD_EDGE_SWIPE_RIGHT_ALONG_TOP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_right_quarter_edge_along_top_right_key,
        R.string.pref_shortcut_hold_top_right_quarter_edge_along_top_right_default),
    HOLD_TOP_RIGHT_QUARTER_EDGE_SWIPE_LEFT_ALONG_BOTTOM(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_RIGHT_QUARTER, GestureManifold.GESTURE_HOLD_EDGE_SWIPE_LEFT_ALONG_BOTTOM),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_right_quarter_edge_along_bottom_left_key,
        R.string.pref_shortcut_hold_top_right_quarter_edge_along_bottom_left_default),
    HOLD_TOP_RIGHT_QUARTER_EDGE_SWIPE_RIGHT_ALONG_BOTTOM(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_RIGHT_QUARTER, GestureManifold.GESTURE_HOLD_EDGE_SWIPE_RIGHT_ALONG_BOTTOM),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_right_quarter_edge_along_bottom_right_key,
        R.string.pref_shortcut_hold_top_right_quarter_edge_along_bottom_right_default),
    HOLD_TOP_RIGHT_QUARTER_CORNER_TOP_LEFT_TAP(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_RIGHT_QUARTER, GestureManifold.GESTURE_HOLD_CORNER_TOP_LEFT_TAP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_right_quarter_corner_top_left_tap_key,
        R.string.pref_shortcut_hold_top_right_quarter_corner_top_left_tap_default),
    HOLD_TOP_RIGHT_QUARTER_CORNER_TOP_LEFT_DOUBLE_TAP(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_RIGHT_QUARTER, GestureManifold.GESTURE_HOLD_CORNER_TOP_LEFT_DOUBLE_TAP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_right_quarter_corner_top_left_double_tap_key,
        R.string.pref_shortcut_hold_top_right_quarter_corner_top_left_double_tap_default),
    HOLD_TOP_RIGHT_QUARTER_CORNER_TOP_LEFT_TRIPLE_TAP(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_RIGHT_QUARTER, GestureManifold.GESTURE_HOLD_CORNER_TOP_LEFT_TRIPLE_TAP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_right_quarter_corner_top_left_triple_tap_key,
        R.string.pref_shortcut_hold_top_right_quarter_corner_top_left_triple_tap_default),
    HOLD_TOP_RIGHT_QUARTER_CORNER_TOP_RIGHT_TAP(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_RIGHT_QUARTER, GestureManifold.GESTURE_HOLD_CORNER_TOP_RIGHT_TAP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_right_quarter_corner_top_right_tap_key,
        R.string.pref_shortcut_hold_top_right_quarter_corner_top_right_tap_default),
    HOLD_TOP_RIGHT_QUARTER_CORNER_TOP_RIGHT_DOUBLE_TAP(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_RIGHT_QUARTER, GestureManifold.GESTURE_HOLD_CORNER_TOP_RIGHT_DOUBLE_TAP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_right_quarter_corner_top_right_double_tap_key,
        R.string.pref_shortcut_hold_top_right_quarter_corner_top_right_double_tap_default),
    HOLD_TOP_RIGHT_QUARTER_CORNER_TOP_RIGHT_TRIPLE_TAP(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_RIGHT_QUARTER, GestureManifold.GESTURE_HOLD_CORNER_TOP_RIGHT_TRIPLE_TAP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_right_quarter_corner_top_right_triple_tap_key,
        R.string.pref_shortcut_hold_top_right_quarter_corner_top_right_triple_tap_default),
    HOLD_TOP_RIGHT_QUARTER_CORNER_BOTTOM_LEFT_TAP(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_RIGHT_QUARTER, GestureManifold.GESTURE_HOLD_CORNER_BOTTOM_LEFT_TAP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_right_quarter_corner_bottom_left_tap_key,
        R.string.pref_shortcut_hold_top_right_quarter_corner_bottom_left_tap_default),
    HOLD_TOP_RIGHT_QUARTER_CORNER_BOTTOM_LEFT_DOUBLE_TAP(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_RIGHT_QUARTER, GestureManifold.GESTURE_HOLD_CORNER_BOTTOM_LEFT_DOUBLE_TAP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_right_quarter_corner_bottom_left_double_tap_key,
        R.string.pref_shortcut_hold_top_right_quarter_corner_bottom_left_double_tap_default),
    HOLD_TOP_RIGHT_QUARTER_CORNER_BOTTOM_LEFT_TRIPLE_TAP(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_RIGHT_QUARTER, GestureManifold.GESTURE_HOLD_CORNER_BOTTOM_LEFT_TRIPLE_TAP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_right_quarter_corner_bottom_left_triple_tap_key,
        R.string.pref_shortcut_hold_top_right_quarter_corner_bottom_left_triple_tap_default),
    HOLD_TOP_RIGHT_QUARTER_CORNER_BOTTOM_RIGHT_TAP(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_RIGHT_QUARTER, GestureManifold.GESTURE_HOLD_CORNER_BOTTOM_RIGHT_TAP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_right_quarter_corner_bottom_right_tap_key,
        R.string.pref_shortcut_hold_top_right_quarter_corner_bottom_right_tap_default),
    HOLD_TOP_RIGHT_QUARTER_CORNER_BOTTOM_RIGHT_DOUBLE_TAP(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_RIGHT_QUARTER, GestureManifold.GESTURE_HOLD_CORNER_BOTTOM_RIGHT_DOUBLE_TAP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_right_quarter_corner_bottom_right_double_tap_key,
        R.string.pref_shortcut_hold_top_right_quarter_corner_bottom_right_double_tap_default),
    HOLD_TOP_RIGHT_QUARTER_CORNER_BOTTOM_RIGHT_TRIPLE_TAP(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_RIGHT_QUARTER, GestureManifold.GESTURE_HOLD_CORNER_BOTTOM_RIGHT_TRIPLE_TAP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_right_quarter_corner_bottom_right_triple_tap_key,
        R.string.pref_shortcut_hold_top_right_quarter_corner_bottom_right_triple_tap_default),
    HOLD_TOP_RIGHT_QUARTER_2_FINGER_ROTATE_CLOCKWISE(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_RIGHT_QUARTER, GestureManifold.GESTURE_HOLD_2_FINGER_ROTATE_CLOCKWISE),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_right_quarter_2finger_rotate_clockwise_key,
        R.string.pref_shortcut_hold_top_right_quarter_2finger_rotate_clockwise_default),
    HOLD_TOP_RIGHT_QUARTER_2_FINGER_ROTATE_COUNTERCLOCKWISE(
        HoldGestureIds.inZone(
            HoldGestureIds.TOP_RIGHT_QUARTER, GestureManifold.GESTURE_HOLD_2_FINGER_ROTATE_COUNTERCLOCKWISE),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_top_right_quarter_2finger_rotate_counterclockwise_key,
        R.string.pref_shortcut_hold_top_right_quarter_2finger_rotate_counterclockwise_default),
    HOLD_BOTTOM_LEFT_QUARTER_1_FINGER_TAP(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_LEFT_QUARTER, GestureManifold.GESTURE_HOLD_1_FINGER_TAP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_left_quarter_1finger_1tap_key,
        R.string.pref_shortcut_hold_bottom_left_quarter_1finger_1tap_default),
    HOLD_BOTTOM_LEFT_QUARTER_1_FINGER_DOUBLE_TAP(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_LEFT_QUARTER, GestureManifold.GESTURE_HOLD_1_FINGER_DOUBLE_TAP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_left_quarter_1finger_2tap_key,
        R.string.pref_shortcut_hold_bottom_left_quarter_1finger_2tap_default),
    HOLD_BOTTOM_LEFT_QUARTER_1_FINGER_TRIPLE_TAP(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_LEFT_QUARTER, GestureManifold.GESTURE_HOLD_1_FINGER_TRIPLE_TAP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_left_quarter_1finger_3tap_key,
        R.string.pref_shortcut_hold_bottom_left_quarter_1finger_3tap_default),
    HOLD_BOTTOM_LEFT_QUARTER_1_FINGER_SWIPE_UP(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_LEFT_QUARTER, GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_UP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_left_quarter_1finger_swipe_up_key,
        R.string.pref_shortcut_hold_bottom_left_quarter_1finger_swipe_up_default),
    HOLD_BOTTOM_LEFT_QUARTER_1_FINGER_SWIPE_DOWN(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_LEFT_QUARTER, GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_DOWN),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_left_quarter_1finger_swipe_down_key,
        R.string.pref_shortcut_hold_bottom_left_quarter_1finger_swipe_down_default),
    HOLD_BOTTOM_LEFT_QUARTER_1_FINGER_SWIPE_LEFT(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_LEFT_QUARTER, GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_LEFT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_left_quarter_1finger_swipe_left_key,
        R.string.pref_shortcut_hold_bottom_left_quarter_1finger_swipe_left_default),
    HOLD_BOTTOM_LEFT_QUARTER_1_FINGER_SWIPE_RIGHT(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_LEFT_QUARTER, GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_RIGHT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_left_quarter_1finger_swipe_right_key,
        R.string.pref_shortcut_hold_bottom_left_quarter_1finger_swipe_right_default),
    HOLD_BOTTOM_LEFT_QUARTER_1_FINGER_SWIPE_UP_AND_DOWN(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_LEFT_QUARTER, GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_UP_AND_DOWN),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_left_quarter_1finger_swipe_up_and_down_key,
        R.string.pref_shortcut_hold_bottom_left_quarter_1finger_swipe_up_and_down_default),
    HOLD_BOTTOM_LEFT_QUARTER_1_FINGER_SWIPE_DOWN_AND_UP(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_LEFT_QUARTER, GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_DOWN_AND_UP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_left_quarter_1finger_swipe_down_and_up_key,
        R.string.pref_shortcut_hold_bottom_left_quarter_1finger_swipe_down_and_up_default),
    HOLD_BOTTOM_LEFT_QUARTER_1_FINGER_SWIPE_LEFT_AND_RIGHT(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_LEFT_QUARTER, GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_LEFT_AND_RIGHT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_left_quarter_1finger_swipe_left_and_right_key,
        R.string.pref_shortcut_hold_bottom_left_quarter_1finger_swipe_left_and_right_default),
    HOLD_BOTTOM_LEFT_QUARTER_1_FINGER_SWIPE_RIGHT_AND_LEFT(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_LEFT_QUARTER, GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_RIGHT_AND_LEFT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_left_quarter_1finger_swipe_right_and_left_key,
        R.string.pref_shortcut_hold_bottom_left_quarter_1finger_swipe_right_and_left_default),
    HOLD_BOTTOM_LEFT_QUARTER_1_FINGER_SWIPE_UP_AND_LEFT(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_LEFT_QUARTER, GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_UP_AND_LEFT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_left_quarter_1finger_swipe_up_and_left_key,
        R.string.pref_shortcut_hold_bottom_left_quarter_1finger_swipe_up_and_left_default),
    HOLD_BOTTOM_LEFT_QUARTER_1_FINGER_SWIPE_UP_AND_RIGHT(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_LEFT_QUARTER, GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_UP_AND_RIGHT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_left_quarter_1finger_swipe_up_and_right_key,
        R.string.pref_shortcut_hold_bottom_left_quarter_1finger_swipe_up_and_right_default),
    HOLD_BOTTOM_LEFT_QUARTER_1_FINGER_SWIPE_DOWN_AND_LEFT(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_LEFT_QUARTER, GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_DOWN_AND_LEFT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_left_quarter_1finger_swipe_down_and_left_key,
        R.string.pref_shortcut_hold_bottom_left_quarter_1finger_swipe_down_and_left_default),
    HOLD_BOTTOM_LEFT_QUARTER_1_FINGER_SWIPE_DOWN_AND_RIGHT(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_LEFT_QUARTER, GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_DOWN_AND_RIGHT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_left_quarter_1finger_swipe_down_and_right_key,
        R.string.pref_shortcut_hold_bottom_left_quarter_1finger_swipe_down_and_right_default),
    HOLD_BOTTOM_LEFT_QUARTER_1_FINGER_SWIPE_LEFT_AND_UP(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_LEFT_QUARTER, GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_LEFT_AND_UP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_left_quarter_1finger_swipe_left_and_up_key,
        R.string.pref_shortcut_hold_bottom_left_quarter_1finger_swipe_left_and_up_default),
    HOLD_BOTTOM_LEFT_QUARTER_1_FINGER_SWIPE_LEFT_AND_DOWN(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_LEFT_QUARTER, GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_LEFT_AND_DOWN),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_left_quarter_1finger_swipe_left_and_down_key,
        R.string.pref_shortcut_hold_bottom_left_quarter_1finger_swipe_left_and_down_default),
    HOLD_BOTTOM_LEFT_QUARTER_1_FINGER_SWIPE_RIGHT_AND_UP(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_LEFT_QUARTER, GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_RIGHT_AND_UP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_left_quarter_1finger_swipe_right_and_up_key,
        R.string.pref_shortcut_hold_bottom_left_quarter_1finger_swipe_right_and_up_default),
    HOLD_BOTTOM_LEFT_QUARTER_1_FINGER_SWIPE_RIGHT_AND_DOWN(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_LEFT_QUARTER, GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_RIGHT_AND_DOWN),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_left_quarter_1finger_swipe_right_and_down_key,
        R.string.pref_shortcut_hold_bottom_left_quarter_1finger_swipe_right_and_down_default),
    HOLD_BOTTOM_LEFT_QUARTER_2_FINGER_TAP(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_LEFT_QUARTER, GestureManifold.GESTURE_HOLD_2_FINGER_TAP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_left_quarter_2finger_1tap_key,
        R.string.pref_shortcut_hold_bottom_left_quarter_2finger_1tap_default),
    HOLD_BOTTOM_LEFT_QUARTER_2_FINGER_DOUBLE_TAP(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_LEFT_QUARTER, GestureManifold.GESTURE_HOLD_2_FINGER_DOUBLE_TAP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_left_quarter_2finger_2tap_key,
        R.string.pref_shortcut_hold_bottom_left_quarter_2finger_2tap_default),
    HOLD_BOTTOM_LEFT_QUARTER_2_FINGER_TRIPLE_TAP(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_LEFT_QUARTER, GestureManifold.GESTURE_HOLD_2_FINGER_TRIPLE_TAP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_left_quarter_2finger_3tap_key,
        R.string.pref_shortcut_hold_bottom_left_quarter_2finger_3tap_default),
    HOLD_BOTTOM_LEFT_QUARTER_2_FINGER_SWIPE_UP(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_LEFT_QUARTER, GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_UP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_left_quarter_2finger_swipe_up_key,
        R.string.pref_shortcut_hold_bottom_left_quarter_2finger_swipe_up_default),
    HOLD_BOTTOM_LEFT_QUARTER_2_FINGER_SWIPE_DOWN(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_LEFT_QUARTER, GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_DOWN),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_left_quarter_2finger_swipe_down_key,
        R.string.pref_shortcut_hold_bottom_left_quarter_2finger_swipe_down_default),
    HOLD_BOTTOM_LEFT_QUARTER_2_FINGER_SWIPE_LEFT(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_LEFT_QUARTER, GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_LEFT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_left_quarter_2finger_swipe_left_key,
        R.string.pref_shortcut_hold_bottom_left_quarter_2finger_swipe_left_default),
    HOLD_BOTTOM_LEFT_QUARTER_2_FINGER_SWIPE_RIGHT(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_LEFT_QUARTER, GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_RIGHT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_left_quarter_2finger_swipe_right_key,
        R.string.pref_shortcut_hold_bottom_left_quarter_2finger_swipe_right_default),
    HOLD_BOTTOM_LEFT_QUARTER_2_FINGER_SWIPE_UP_AND_DOWN(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_LEFT_QUARTER, GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_UP_AND_DOWN),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_left_quarter_2finger_swipe_up_and_down_key,
        R.string.pref_shortcut_hold_bottom_left_quarter_2finger_swipe_up_and_down_default),
    HOLD_BOTTOM_LEFT_QUARTER_2_FINGER_SWIPE_DOWN_AND_UP(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_LEFT_QUARTER, GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_DOWN_AND_UP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_left_quarter_2finger_swipe_down_and_up_key,
        R.string.pref_shortcut_hold_bottom_left_quarter_2finger_swipe_down_and_up_default),
    HOLD_BOTTOM_LEFT_QUARTER_2_FINGER_SWIPE_LEFT_AND_RIGHT(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_LEFT_QUARTER, GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_LEFT_AND_RIGHT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_left_quarter_2finger_swipe_left_and_right_key,
        R.string.pref_shortcut_hold_bottom_left_quarter_2finger_swipe_left_and_right_default),
    HOLD_BOTTOM_LEFT_QUARTER_2_FINGER_SWIPE_RIGHT_AND_LEFT(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_LEFT_QUARTER, GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_RIGHT_AND_LEFT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_left_quarter_2finger_swipe_right_and_left_key,
        R.string.pref_shortcut_hold_bottom_left_quarter_2finger_swipe_right_and_left_default),
    HOLD_BOTTOM_LEFT_QUARTER_2_FINGER_SWIPE_UP_AND_LEFT(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_LEFT_QUARTER, GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_UP_AND_LEFT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_left_quarter_2finger_swipe_up_and_left_key,
        R.string.pref_shortcut_hold_bottom_left_quarter_2finger_swipe_up_and_left_default),
    HOLD_BOTTOM_LEFT_QUARTER_2_FINGER_SWIPE_UP_AND_RIGHT(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_LEFT_QUARTER, GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_UP_AND_RIGHT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_left_quarter_2finger_swipe_up_and_right_key,
        R.string.pref_shortcut_hold_bottom_left_quarter_2finger_swipe_up_and_right_default),
    HOLD_BOTTOM_LEFT_QUARTER_2_FINGER_SWIPE_DOWN_AND_LEFT(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_LEFT_QUARTER, GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_DOWN_AND_LEFT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_left_quarter_2finger_swipe_down_and_left_key,
        R.string.pref_shortcut_hold_bottom_left_quarter_2finger_swipe_down_and_left_default),
    HOLD_BOTTOM_LEFT_QUARTER_2_FINGER_SWIPE_DOWN_AND_RIGHT(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_LEFT_QUARTER, GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_DOWN_AND_RIGHT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_left_quarter_2finger_swipe_down_and_right_key,
        R.string.pref_shortcut_hold_bottom_left_quarter_2finger_swipe_down_and_right_default),
    HOLD_BOTTOM_LEFT_QUARTER_2_FINGER_SWIPE_LEFT_AND_UP(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_LEFT_QUARTER, GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_LEFT_AND_UP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_left_quarter_2finger_swipe_left_and_up_key,
        R.string.pref_shortcut_hold_bottom_left_quarter_2finger_swipe_left_and_up_default),
    HOLD_BOTTOM_LEFT_QUARTER_2_FINGER_SWIPE_LEFT_AND_DOWN(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_LEFT_QUARTER, GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_LEFT_AND_DOWN),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_left_quarter_2finger_swipe_left_and_down_key,
        R.string.pref_shortcut_hold_bottom_left_quarter_2finger_swipe_left_and_down_default),
    HOLD_BOTTOM_LEFT_QUARTER_2_FINGER_SWIPE_RIGHT_AND_UP(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_LEFT_QUARTER, GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_RIGHT_AND_UP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_left_quarter_2finger_swipe_right_and_up_key,
        R.string.pref_shortcut_hold_bottom_left_quarter_2finger_swipe_right_and_up_default),
    HOLD_BOTTOM_LEFT_QUARTER_2_FINGER_SWIPE_RIGHT_AND_DOWN(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_LEFT_QUARTER, GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_RIGHT_AND_DOWN),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_left_quarter_2finger_swipe_right_and_down_key,
        R.string.pref_shortcut_hold_bottom_left_quarter_2finger_swipe_right_and_down_default),
    HOLD_BOTTOM_LEFT_QUARTER_3_FINGER_TAP(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_LEFT_QUARTER, GestureManifold.GESTURE_HOLD_3_FINGER_TAP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_left_quarter_3finger_1tap_key,
        R.string.pref_shortcut_hold_bottom_left_quarter_3finger_1tap_default),
    HOLD_BOTTOM_LEFT_QUARTER_3_FINGER_DOUBLE_TAP(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_LEFT_QUARTER, GestureManifold.GESTURE_HOLD_3_FINGER_DOUBLE_TAP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_left_quarter_3finger_2tap_key,
        R.string.pref_shortcut_hold_bottom_left_quarter_3finger_2tap_default),
    HOLD_BOTTOM_LEFT_QUARTER_3_FINGER_TRIPLE_TAP(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_LEFT_QUARTER, GestureManifold.GESTURE_HOLD_3_FINGER_TRIPLE_TAP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_left_quarter_3finger_3tap_key,
        R.string.pref_shortcut_hold_bottom_left_quarter_3finger_3tap_default),
    HOLD_BOTTOM_LEFT_QUARTER_3_FINGER_SWIPE_UP(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_LEFT_QUARTER, GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_UP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_left_quarter_3finger_swipe_up_key,
        R.string.pref_shortcut_hold_bottom_left_quarter_3finger_swipe_up_default),
    HOLD_BOTTOM_LEFT_QUARTER_3_FINGER_SWIPE_DOWN(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_LEFT_QUARTER, GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_DOWN),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_left_quarter_3finger_swipe_down_key,
        R.string.pref_shortcut_hold_bottom_left_quarter_3finger_swipe_down_default),
    HOLD_BOTTOM_LEFT_QUARTER_3_FINGER_SWIPE_LEFT(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_LEFT_QUARTER, GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_LEFT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_left_quarter_3finger_swipe_left_key,
        R.string.pref_shortcut_hold_bottom_left_quarter_3finger_swipe_left_default),
    HOLD_BOTTOM_LEFT_QUARTER_3_FINGER_SWIPE_RIGHT(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_LEFT_QUARTER, GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_RIGHT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_left_quarter_3finger_swipe_right_key,
        R.string.pref_shortcut_hold_bottom_left_quarter_3finger_swipe_right_default),
    HOLD_BOTTOM_LEFT_QUARTER_3_FINGER_SWIPE_UP_AND_DOWN(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_LEFT_QUARTER, GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_UP_AND_DOWN),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_left_quarter_3finger_swipe_up_and_down_key,
        R.string.pref_shortcut_hold_bottom_left_quarter_3finger_swipe_up_and_down_default),
    HOLD_BOTTOM_LEFT_QUARTER_3_FINGER_SWIPE_DOWN_AND_UP(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_LEFT_QUARTER, GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_DOWN_AND_UP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_left_quarter_3finger_swipe_down_and_up_key,
        R.string.pref_shortcut_hold_bottom_left_quarter_3finger_swipe_down_and_up_default),
    HOLD_BOTTOM_LEFT_QUARTER_3_FINGER_SWIPE_LEFT_AND_RIGHT(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_LEFT_QUARTER, GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_LEFT_AND_RIGHT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_left_quarter_3finger_swipe_left_and_right_key,
        R.string.pref_shortcut_hold_bottom_left_quarter_3finger_swipe_left_and_right_default),
    HOLD_BOTTOM_LEFT_QUARTER_3_FINGER_SWIPE_RIGHT_AND_LEFT(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_LEFT_QUARTER, GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_RIGHT_AND_LEFT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_left_quarter_3finger_swipe_right_and_left_key,
        R.string.pref_shortcut_hold_bottom_left_quarter_3finger_swipe_right_and_left_default),
    HOLD_BOTTOM_LEFT_QUARTER_3_FINGER_SWIPE_UP_AND_LEFT(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_LEFT_QUARTER, GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_UP_AND_LEFT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_left_quarter_3finger_swipe_up_and_left_key,
        R.string.pref_shortcut_hold_bottom_left_quarter_3finger_swipe_up_and_left_default),
    HOLD_BOTTOM_LEFT_QUARTER_3_FINGER_SWIPE_UP_AND_RIGHT(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_LEFT_QUARTER, GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_UP_AND_RIGHT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_left_quarter_3finger_swipe_up_and_right_key,
        R.string.pref_shortcut_hold_bottom_left_quarter_3finger_swipe_up_and_right_default),
    HOLD_BOTTOM_LEFT_QUARTER_3_FINGER_SWIPE_DOWN_AND_LEFT(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_LEFT_QUARTER, GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_DOWN_AND_LEFT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_left_quarter_3finger_swipe_down_and_left_key,
        R.string.pref_shortcut_hold_bottom_left_quarter_3finger_swipe_down_and_left_default),
    HOLD_BOTTOM_LEFT_QUARTER_3_FINGER_SWIPE_DOWN_AND_RIGHT(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_LEFT_QUARTER, GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_DOWN_AND_RIGHT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_left_quarter_3finger_swipe_down_and_right_key,
        R.string.pref_shortcut_hold_bottom_left_quarter_3finger_swipe_down_and_right_default),
    HOLD_BOTTOM_LEFT_QUARTER_3_FINGER_SWIPE_LEFT_AND_UP(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_LEFT_QUARTER, GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_LEFT_AND_UP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_left_quarter_3finger_swipe_left_and_up_key,
        R.string.pref_shortcut_hold_bottom_left_quarter_3finger_swipe_left_and_up_default),
    HOLD_BOTTOM_LEFT_QUARTER_3_FINGER_SWIPE_LEFT_AND_DOWN(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_LEFT_QUARTER, GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_LEFT_AND_DOWN),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_left_quarter_3finger_swipe_left_and_down_key,
        R.string.pref_shortcut_hold_bottom_left_quarter_3finger_swipe_left_and_down_default),
    HOLD_BOTTOM_LEFT_QUARTER_3_FINGER_SWIPE_RIGHT_AND_UP(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_LEFT_QUARTER, GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_RIGHT_AND_UP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_left_quarter_3finger_swipe_right_and_up_key,
        R.string.pref_shortcut_hold_bottom_left_quarter_3finger_swipe_right_and_up_default),
    HOLD_BOTTOM_LEFT_QUARTER_3_FINGER_SWIPE_RIGHT_AND_DOWN(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_LEFT_QUARTER, GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_RIGHT_AND_DOWN),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_left_quarter_3finger_swipe_right_and_down_key,
        R.string.pref_shortcut_hold_bottom_left_quarter_3finger_swipe_right_and_down_default),
    HOLD_BOTTOM_LEFT_QUARTER_EDGE_SWIPE_DOWN_FROM_TOP(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_LEFT_QUARTER, GestureManifold.GESTURE_HOLD_EDGE_SWIPE_DOWN_FROM_TOP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_left_quarter_edge_top_down_key,
        R.string.pref_shortcut_hold_bottom_left_quarter_edge_top_down_default),
    HOLD_BOTTOM_LEFT_QUARTER_EDGE_SWIPE_UP_FROM_BOTTOM(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_LEFT_QUARTER, GestureManifold.GESTURE_HOLD_EDGE_SWIPE_UP_FROM_BOTTOM),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_left_quarter_edge_bottom_up_key,
        R.string.pref_shortcut_hold_bottom_left_quarter_edge_bottom_up_default),
    HOLD_BOTTOM_LEFT_QUARTER_EDGE_SWIPE_RIGHT_FROM_LEFT(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_LEFT_QUARTER, GestureManifold.GESTURE_HOLD_EDGE_SWIPE_RIGHT_FROM_LEFT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_left_quarter_edge_left_right_key,
        R.string.pref_shortcut_hold_bottom_left_quarter_edge_left_right_default),
    HOLD_BOTTOM_LEFT_QUARTER_EDGE_SWIPE_LEFT_FROM_RIGHT(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_LEFT_QUARTER, GestureManifold.GESTURE_HOLD_EDGE_SWIPE_LEFT_FROM_RIGHT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_left_quarter_edge_right_left_key,
        R.string.pref_shortcut_hold_bottom_left_quarter_edge_right_left_default),
    HOLD_BOTTOM_LEFT_QUARTER_EDGE_SWIPE_UP_ALONG_LEFT(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_LEFT_QUARTER, GestureManifold.GESTURE_HOLD_EDGE_SWIPE_UP_ALONG_LEFT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_left_quarter_edge_along_left_up_key,
        R.string.pref_shortcut_hold_bottom_left_quarter_edge_along_left_up_default),
    HOLD_BOTTOM_LEFT_QUARTER_EDGE_SWIPE_DOWN_ALONG_LEFT(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_LEFT_QUARTER, GestureManifold.GESTURE_HOLD_EDGE_SWIPE_DOWN_ALONG_LEFT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_left_quarter_edge_along_left_down_key,
        R.string.pref_shortcut_hold_bottom_left_quarter_edge_along_left_down_default),
    HOLD_BOTTOM_LEFT_QUARTER_EDGE_SWIPE_UP_ALONG_RIGHT(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_LEFT_QUARTER, GestureManifold.GESTURE_HOLD_EDGE_SWIPE_UP_ALONG_RIGHT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_left_quarter_edge_along_right_up_key,
        R.string.pref_shortcut_hold_bottom_left_quarter_edge_along_right_up_default),
    HOLD_BOTTOM_LEFT_QUARTER_EDGE_SWIPE_DOWN_ALONG_RIGHT(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_LEFT_QUARTER, GestureManifold.GESTURE_HOLD_EDGE_SWIPE_DOWN_ALONG_RIGHT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_left_quarter_edge_along_right_down_key,
        R.string.pref_shortcut_hold_bottom_left_quarter_edge_along_right_down_default),
    HOLD_BOTTOM_LEFT_QUARTER_EDGE_SWIPE_LEFT_ALONG_TOP(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_LEFT_QUARTER, GestureManifold.GESTURE_HOLD_EDGE_SWIPE_LEFT_ALONG_TOP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_left_quarter_edge_along_top_left_key,
        R.string.pref_shortcut_hold_bottom_left_quarter_edge_along_top_left_default),
    HOLD_BOTTOM_LEFT_QUARTER_EDGE_SWIPE_RIGHT_ALONG_TOP(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_LEFT_QUARTER, GestureManifold.GESTURE_HOLD_EDGE_SWIPE_RIGHT_ALONG_TOP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_left_quarter_edge_along_top_right_key,
        R.string.pref_shortcut_hold_bottom_left_quarter_edge_along_top_right_default),
    HOLD_BOTTOM_LEFT_QUARTER_EDGE_SWIPE_LEFT_ALONG_BOTTOM(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_LEFT_QUARTER, GestureManifold.GESTURE_HOLD_EDGE_SWIPE_LEFT_ALONG_BOTTOM),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_left_quarter_edge_along_bottom_left_key,
        R.string.pref_shortcut_hold_bottom_left_quarter_edge_along_bottom_left_default),
    HOLD_BOTTOM_LEFT_QUARTER_EDGE_SWIPE_RIGHT_ALONG_BOTTOM(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_LEFT_QUARTER, GestureManifold.GESTURE_HOLD_EDGE_SWIPE_RIGHT_ALONG_BOTTOM),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_left_quarter_edge_along_bottom_right_key,
        R.string.pref_shortcut_hold_bottom_left_quarter_edge_along_bottom_right_default),
    HOLD_BOTTOM_LEFT_QUARTER_CORNER_TOP_LEFT_TAP(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_LEFT_QUARTER, GestureManifold.GESTURE_HOLD_CORNER_TOP_LEFT_TAP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_left_quarter_corner_top_left_tap_key,
        R.string.pref_shortcut_hold_bottom_left_quarter_corner_top_left_tap_default),
    HOLD_BOTTOM_LEFT_QUARTER_CORNER_TOP_LEFT_DOUBLE_TAP(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_LEFT_QUARTER, GestureManifold.GESTURE_HOLD_CORNER_TOP_LEFT_DOUBLE_TAP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_left_quarter_corner_top_left_double_tap_key,
        R.string.pref_shortcut_hold_bottom_left_quarter_corner_top_left_double_tap_default),
    HOLD_BOTTOM_LEFT_QUARTER_CORNER_TOP_LEFT_TRIPLE_TAP(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_LEFT_QUARTER, GestureManifold.GESTURE_HOLD_CORNER_TOP_LEFT_TRIPLE_TAP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_left_quarter_corner_top_left_triple_tap_key,
        R.string.pref_shortcut_hold_bottom_left_quarter_corner_top_left_triple_tap_default),
    HOLD_BOTTOM_LEFT_QUARTER_CORNER_TOP_RIGHT_TAP(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_LEFT_QUARTER, GestureManifold.GESTURE_HOLD_CORNER_TOP_RIGHT_TAP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_left_quarter_corner_top_right_tap_key,
        R.string.pref_shortcut_hold_bottom_left_quarter_corner_top_right_tap_default),
    HOLD_BOTTOM_LEFT_QUARTER_CORNER_TOP_RIGHT_DOUBLE_TAP(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_LEFT_QUARTER, GestureManifold.GESTURE_HOLD_CORNER_TOP_RIGHT_DOUBLE_TAP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_left_quarter_corner_top_right_double_tap_key,
        R.string.pref_shortcut_hold_bottom_left_quarter_corner_top_right_double_tap_default),
    HOLD_BOTTOM_LEFT_QUARTER_CORNER_TOP_RIGHT_TRIPLE_TAP(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_LEFT_QUARTER, GestureManifold.GESTURE_HOLD_CORNER_TOP_RIGHT_TRIPLE_TAP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_left_quarter_corner_top_right_triple_tap_key,
        R.string.pref_shortcut_hold_bottom_left_quarter_corner_top_right_triple_tap_default),
    HOLD_BOTTOM_LEFT_QUARTER_CORNER_BOTTOM_LEFT_TAP(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_LEFT_QUARTER, GestureManifold.GESTURE_HOLD_CORNER_BOTTOM_LEFT_TAP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_left_quarter_corner_bottom_left_tap_key,
        R.string.pref_shortcut_hold_bottom_left_quarter_corner_bottom_left_tap_default),
    HOLD_BOTTOM_LEFT_QUARTER_CORNER_BOTTOM_LEFT_DOUBLE_TAP(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_LEFT_QUARTER, GestureManifold.GESTURE_HOLD_CORNER_BOTTOM_LEFT_DOUBLE_TAP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_left_quarter_corner_bottom_left_double_tap_key,
        R.string.pref_shortcut_hold_bottom_left_quarter_corner_bottom_left_double_tap_default),
    HOLD_BOTTOM_LEFT_QUARTER_CORNER_BOTTOM_LEFT_TRIPLE_TAP(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_LEFT_QUARTER, GestureManifold.GESTURE_HOLD_CORNER_BOTTOM_LEFT_TRIPLE_TAP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_left_quarter_corner_bottom_left_triple_tap_key,
        R.string.pref_shortcut_hold_bottom_left_quarter_corner_bottom_left_triple_tap_default),
    HOLD_BOTTOM_LEFT_QUARTER_CORNER_BOTTOM_RIGHT_TAP(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_LEFT_QUARTER, GestureManifold.GESTURE_HOLD_CORNER_BOTTOM_RIGHT_TAP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_left_quarter_corner_bottom_right_tap_key,
        R.string.pref_shortcut_hold_bottom_left_quarter_corner_bottom_right_tap_default),
    HOLD_BOTTOM_LEFT_QUARTER_CORNER_BOTTOM_RIGHT_DOUBLE_TAP(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_LEFT_QUARTER, GestureManifold.GESTURE_HOLD_CORNER_BOTTOM_RIGHT_DOUBLE_TAP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_left_quarter_corner_bottom_right_double_tap_key,
        R.string.pref_shortcut_hold_bottom_left_quarter_corner_bottom_right_double_tap_default),
    HOLD_BOTTOM_LEFT_QUARTER_CORNER_BOTTOM_RIGHT_TRIPLE_TAP(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_LEFT_QUARTER, GestureManifold.GESTURE_HOLD_CORNER_BOTTOM_RIGHT_TRIPLE_TAP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_left_quarter_corner_bottom_right_triple_tap_key,
        R.string.pref_shortcut_hold_bottom_left_quarter_corner_bottom_right_triple_tap_default),
    HOLD_BOTTOM_LEFT_QUARTER_2_FINGER_ROTATE_CLOCKWISE(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_LEFT_QUARTER, GestureManifold.GESTURE_HOLD_2_FINGER_ROTATE_CLOCKWISE),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_left_quarter_2finger_rotate_clockwise_key,
        R.string.pref_shortcut_hold_bottom_left_quarter_2finger_rotate_clockwise_default),
    HOLD_BOTTOM_LEFT_QUARTER_2_FINGER_ROTATE_COUNTERCLOCKWISE(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_LEFT_QUARTER, GestureManifold.GESTURE_HOLD_2_FINGER_ROTATE_COUNTERCLOCKWISE),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_left_quarter_2finger_rotate_counterclockwise_key,
        R.string.pref_shortcut_hold_bottom_left_quarter_2finger_rotate_counterclockwise_default),
    HOLD_BOTTOM_RIGHT_QUARTER_1_FINGER_TAP(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_RIGHT_QUARTER, GestureManifold.GESTURE_HOLD_1_FINGER_TAP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_right_quarter_1finger_1tap_key,
        R.string.pref_shortcut_hold_bottom_right_quarter_1finger_1tap_default),
    HOLD_BOTTOM_RIGHT_QUARTER_1_FINGER_DOUBLE_TAP(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_RIGHT_QUARTER, GestureManifold.GESTURE_HOLD_1_FINGER_DOUBLE_TAP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_right_quarter_1finger_2tap_key,
        R.string.pref_shortcut_hold_bottom_right_quarter_1finger_2tap_default),
    HOLD_BOTTOM_RIGHT_QUARTER_1_FINGER_TRIPLE_TAP(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_RIGHT_QUARTER, GestureManifold.GESTURE_HOLD_1_FINGER_TRIPLE_TAP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_right_quarter_1finger_3tap_key,
        R.string.pref_shortcut_hold_bottom_right_quarter_1finger_3tap_default),
    HOLD_BOTTOM_RIGHT_QUARTER_1_FINGER_SWIPE_UP(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_RIGHT_QUARTER, GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_UP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_right_quarter_1finger_swipe_up_key,
        R.string.pref_shortcut_hold_bottom_right_quarter_1finger_swipe_up_default),
    HOLD_BOTTOM_RIGHT_QUARTER_1_FINGER_SWIPE_DOWN(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_RIGHT_QUARTER, GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_DOWN),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_right_quarter_1finger_swipe_down_key,
        R.string.pref_shortcut_hold_bottom_right_quarter_1finger_swipe_down_default),
    HOLD_BOTTOM_RIGHT_QUARTER_1_FINGER_SWIPE_LEFT(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_RIGHT_QUARTER, GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_LEFT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_right_quarter_1finger_swipe_left_key,
        R.string.pref_shortcut_hold_bottom_right_quarter_1finger_swipe_left_default),
    HOLD_BOTTOM_RIGHT_QUARTER_1_FINGER_SWIPE_RIGHT(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_RIGHT_QUARTER, GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_RIGHT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_right_quarter_1finger_swipe_right_key,
        R.string.pref_shortcut_hold_bottom_right_quarter_1finger_swipe_right_default),
    HOLD_BOTTOM_RIGHT_QUARTER_1_FINGER_SWIPE_UP_AND_DOWN(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_RIGHT_QUARTER, GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_UP_AND_DOWN),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_right_quarter_1finger_swipe_up_and_down_key,
        R.string.pref_shortcut_hold_bottom_right_quarter_1finger_swipe_up_and_down_default),
    HOLD_BOTTOM_RIGHT_QUARTER_1_FINGER_SWIPE_DOWN_AND_UP(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_RIGHT_QUARTER, GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_DOWN_AND_UP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_right_quarter_1finger_swipe_down_and_up_key,
        R.string.pref_shortcut_hold_bottom_right_quarter_1finger_swipe_down_and_up_default),
    HOLD_BOTTOM_RIGHT_QUARTER_1_FINGER_SWIPE_LEFT_AND_RIGHT(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_RIGHT_QUARTER, GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_LEFT_AND_RIGHT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_right_quarter_1finger_swipe_left_and_right_key,
        R.string.pref_shortcut_hold_bottom_right_quarter_1finger_swipe_left_and_right_default),
    HOLD_BOTTOM_RIGHT_QUARTER_1_FINGER_SWIPE_RIGHT_AND_LEFT(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_RIGHT_QUARTER, GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_RIGHT_AND_LEFT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_right_quarter_1finger_swipe_right_and_left_key,
        R.string.pref_shortcut_hold_bottom_right_quarter_1finger_swipe_right_and_left_default),
    HOLD_BOTTOM_RIGHT_QUARTER_1_FINGER_SWIPE_UP_AND_LEFT(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_RIGHT_QUARTER, GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_UP_AND_LEFT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_right_quarter_1finger_swipe_up_and_left_key,
        R.string.pref_shortcut_hold_bottom_right_quarter_1finger_swipe_up_and_left_default),
    HOLD_BOTTOM_RIGHT_QUARTER_1_FINGER_SWIPE_UP_AND_RIGHT(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_RIGHT_QUARTER, GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_UP_AND_RIGHT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_right_quarter_1finger_swipe_up_and_right_key,
        R.string.pref_shortcut_hold_bottom_right_quarter_1finger_swipe_up_and_right_default),
    HOLD_BOTTOM_RIGHT_QUARTER_1_FINGER_SWIPE_DOWN_AND_LEFT(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_RIGHT_QUARTER, GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_DOWN_AND_LEFT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_right_quarter_1finger_swipe_down_and_left_key,
        R.string.pref_shortcut_hold_bottom_right_quarter_1finger_swipe_down_and_left_default),
    HOLD_BOTTOM_RIGHT_QUARTER_1_FINGER_SWIPE_DOWN_AND_RIGHT(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_RIGHT_QUARTER, GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_DOWN_AND_RIGHT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_right_quarter_1finger_swipe_down_and_right_key,
        R.string.pref_shortcut_hold_bottom_right_quarter_1finger_swipe_down_and_right_default),
    HOLD_BOTTOM_RIGHT_QUARTER_1_FINGER_SWIPE_LEFT_AND_UP(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_RIGHT_QUARTER, GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_LEFT_AND_UP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_right_quarter_1finger_swipe_left_and_up_key,
        R.string.pref_shortcut_hold_bottom_right_quarter_1finger_swipe_left_and_up_default),
    HOLD_BOTTOM_RIGHT_QUARTER_1_FINGER_SWIPE_LEFT_AND_DOWN(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_RIGHT_QUARTER, GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_LEFT_AND_DOWN),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_right_quarter_1finger_swipe_left_and_down_key,
        R.string.pref_shortcut_hold_bottom_right_quarter_1finger_swipe_left_and_down_default),
    HOLD_BOTTOM_RIGHT_QUARTER_1_FINGER_SWIPE_RIGHT_AND_UP(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_RIGHT_QUARTER, GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_RIGHT_AND_UP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_right_quarter_1finger_swipe_right_and_up_key,
        R.string.pref_shortcut_hold_bottom_right_quarter_1finger_swipe_right_and_up_default),
    HOLD_BOTTOM_RIGHT_QUARTER_1_FINGER_SWIPE_RIGHT_AND_DOWN(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_RIGHT_QUARTER, GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_RIGHT_AND_DOWN),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_right_quarter_1finger_swipe_right_and_down_key,
        R.string.pref_shortcut_hold_bottom_right_quarter_1finger_swipe_right_and_down_default),
    HOLD_BOTTOM_RIGHT_QUARTER_2_FINGER_TAP(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_RIGHT_QUARTER, GestureManifold.GESTURE_HOLD_2_FINGER_TAP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_right_quarter_2finger_1tap_key,
        R.string.pref_shortcut_hold_bottom_right_quarter_2finger_1tap_default),
    HOLD_BOTTOM_RIGHT_QUARTER_2_FINGER_DOUBLE_TAP(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_RIGHT_QUARTER, GestureManifold.GESTURE_HOLD_2_FINGER_DOUBLE_TAP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_right_quarter_2finger_2tap_key,
        R.string.pref_shortcut_hold_bottom_right_quarter_2finger_2tap_default),
    HOLD_BOTTOM_RIGHT_QUARTER_2_FINGER_TRIPLE_TAP(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_RIGHT_QUARTER, GestureManifold.GESTURE_HOLD_2_FINGER_TRIPLE_TAP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_right_quarter_2finger_3tap_key,
        R.string.pref_shortcut_hold_bottom_right_quarter_2finger_3tap_default),
    HOLD_BOTTOM_RIGHT_QUARTER_2_FINGER_SWIPE_UP(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_RIGHT_QUARTER, GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_UP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_right_quarter_2finger_swipe_up_key,
        R.string.pref_shortcut_hold_bottom_right_quarter_2finger_swipe_up_default),
    HOLD_BOTTOM_RIGHT_QUARTER_2_FINGER_SWIPE_DOWN(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_RIGHT_QUARTER, GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_DOWN),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_right_quarter_2finger_swipe_down_key,
        R.string.pref_shortcut_hold_bottom_right_quarter_2finger_swipe_down_default),
    HOLD_BOTTOM_RIGHT_QUARTER_2_FINGER_SWIPE_LEFT(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_RIGHT_QUARTER, GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_LEFT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_right_quarter_2finger_swipe_left_key,
        R.string.pref_shortcut_hold_bottom_right_quarter_2finger_swipe_left_default),
    HOLD_BOTTOM_RIGHT_QUARTER_2_FINGER_SWIPE_RIGHT(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_RIGHT_QUARTER, GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_RIGHT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_right_quarter_2finger_swipe_right_key,
        R.string.pref_shortcut_hold_bottom_right_quarter_2finger_swipe_right_default),
    HOLD_BOTTOM_RIGHT_QUARTER_2_FINGER_SWIPE_UP_AND_DOWN(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_RIGHT_QUARTER, GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_UP_AND_DOWN),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_right_quarter_2finger_swipe_up_and_down_key,
        R.string.pref_shortcut_hold_bottom_right_quarter_2finger_swipe_up_and_down_default),
    HOLD_BOTTOM_RIGHT_QUARTER_2_FINGER_SWIPE_DOWN_AND_UP(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_RIGHT_QUARTER, GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_DOWN_AND_UP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_right_quarter_2finger_swipe_down_and_up_key,
        R.string.pref_shortcut_hold_bottom_right_quarter_2finger_swipe_down_and_up_default),
    HOLD_BOTTOM_RIGHT_QUARTER_2_FINGER_SWIPE_LEFT_AND_RIGHT(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_RIGHT_QUARTER, GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_LEFT_AND_RIGHT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_right_quarter_2finger_swipe_left_and_right_key,
        R.string.pref_shortcut_hold_bottom_right_quarter_2finger_swipe_left_and_right_default),
    HOLD_BOTTOM_RIGHT_QUARTER_2_FINGER_SWIPE_RIGHT_AND_LEFT(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_RIGHT_QUARTER, GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_RIGHT_AND_LEFT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_right_quarter_2finger_swipe_right_and_left_key,
        R.string.pref_shortcut_hold_bottom_right_quarter_2finger_swipe_right_and_left_default),
    HOLD_BOTTOM_RIGHT_QUARTER_2_FINGER_SWIPE_UP_AND_LEFT(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_RIGHT_QUARTER, GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_UP_AND_LEFT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_right_quarter_2finger_swipe_up_and_left_key,
        R.string.pref_shortcut_hold_bottom_right_quarter_2finger_swipe_up_and_left_default),
    HOLD_BOTTOM_RIGHT_QUARTER_2_FINGER_SWIPE_UP_AND_RIGHT(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_RIGHT_QUARTER, GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_UP_AND_RIGHT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_right_quarter_2finger_swipe_up_and_right_key,
        R.string.pref_shortcut_hold_bottom_right_quarter_2finger_swipe_up_and_right_default),
    HOLD_BOTTOM_RIGHT_QUARTER_2_FINGER_SWIPE_DOWN_AND_LEFT(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_RIGHT_QUARTER, GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_DOWN_AND_LEFT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_right_quarter_2finger_swipe_down_and_left_key,
        R.string.pref_shortcut_hold_bottom_right_quarter_2finger_swipe_down_and_left_default),
    HOLD_BOTTOM_RIGHT_QUARTER_2_FINGER_SWIPE_DOWN_AND_RIGHT(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_RIGHT_QUARTER, GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_DOWN_AND_RIGHT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_right_quarter_2finger_swipe_down_and_right_key,
        R.string.pref_shortcut_hold_bottom_right_quarter_2finger_swipe_down_and_right_default),
    HOLD_BOTTOM_RIGHT_QUARTER_2_FINGER_SWIPE_LEFT_AND_UP(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_RIGHT_QUARTER, GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_LEFT_AND_UP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_right_quarter_2finger_swipe_left_and_up_key,
        R.string.pref_shortcut_hold_bottom_right_quarter_2finger_swipe_left_and_up_default),
    HOLD_BOTTOM_RIGHT_QUARTER_2_FINGER_SWIPE_LEFT_AND_DOWN(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_RIGHT_QUARTER, GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_LEFT_AND_DOWN),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_right_quarter_2finger_swipe_left_and_down_key,
        R.string.pref_shortcut_hold_bottom_right_quarter_2finger_swipe_left_and_down_default),
    HOLD_BOTTOM_RIGHT_QUARTER_2_FINGER_SWIPE_RIGHT_AND_UP(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_RIGHT_QUARTER, GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_RIGHT_AND_UP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_right_quarter_2finger_swipe_right_and_up_key,
        R.string.pref_shortcut_hold_bottom_right_quarter_2finger_swipe_right_and_up_default),
    HOLD_BOTTOM_RIGHT_QUARTER_2_FINGER_SWIPE_RIGHT_AND_DOWN(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_RIGHT_QUARTER, GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_RIGHT_AND_DOWN),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_right_quarter_2finger_swipe_right_and_down_key,
        R.string.pref_shortcut_hold_bottom_right_quarter_2finger_swipe_right_and_down_default),
    HOLD_BOTTOM_RIGHT_QUARTER_3_FINGER_TAP(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_RIGHT_QUARTER, GestureManifold.GESTURE_HOLD_3_FINGER_TAP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_right_quarter_3finger_1tap_key,
        R.string.pref_shortcut_hold_bottom_right_quarter_3finger_1tap_default),
    HOLD_BOTTOM_RIGHT_QUARTER_3_FINGER_DOUBLE_TAP(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_RIGHT_QUARTER, GestureManifold.GESTURE_HOLD_3_FINGER_DOUBLE_TAP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_right_quarter_3finger_2tap_key,
        R.string.pref_shortcut_hold_bottom_right_quarter_3finger_2tap_default),
    HOLD_BOTTOM_RIGHT_QUARTER_3_FINGER_TRIPLE_TAP(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_RIGHT_QUARTER, GestureManifold.GESTURE_HOLD_3_FINGER_TRIPLE_TAP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_right_quarter_3finger_3tap_key,
        R.string.pref_shortcut_hold_bottom_right_quarter_3finger_3tap_default),
    HOLD_BOTTOM_RIGHT_QUARTER_3_FINGER_SWIPE_UP(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_RIGHT_QUARTER, GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_UP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_right_quarter_3finger_swipe_up_key,
        R.string.pref_shortcut_hold_bottom_right_quarter_3finger_swipe_up_default),
    HOLD_BOTTOM_RIGHT_QUARTER_3_FINGER_SWIPE_DOWN(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_RIGHT_QUARTER, GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_DOWN),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_right_quarter_3finger_swipe_down_key,
        R.string.pref_shortcut_hold_bottom_right_quarter_3finger_swipe_down_default),
    HOLD_BOTTOM_RIGHT_QUARTER_3_FINGER_SWIPE_LEFT(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_RIGHT_QUARTER, GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_LEFT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_right_quarter_3finger_swipe_left_key,
        R.string.pref_shortcut_hold_bottom_right_quarter_3finger_swipe_left_default),
    HOLD_BOTTOM_RIGHT_QUARTER_3_FINGER_SWIPE_RIGHT(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_RIGHT_QUARTER, GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_RIGHT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_right_quarter_3finger_swipe_right_key,
        R.string.pref_shortcut_hold_bottom_right_quarter_3finger_swipe_right_default),
    HOLD_BOTTOM_RIGHT_QUARTER_3_FINGER_SWIPE_UP_AND_DOWN(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_RIGHT_QUARTER, GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_UP_AND_DOWN),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_right_quarter_3finger_swipe_up_and_down_key,
        R.string.pref_shortcut_hold_bottom_right_quarter_3finger_swipe_up_and_down_default),
    HOLD_BOTTOM_RIGHT_QUARTER_3_FINGER_SWIPE_DOWN_AND_UP(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_RIGHT_QUARTER, GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_DOWN_AND_UP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_right_quarter_3finger_swipe_down_and_up_key,
        R.string.pref_shortcut_hold_bottom_right_quarter_3finger_swipe_down_and_up_default),
    HOLD_BOTTOM_RIGHT_QUARTER_3_FINGER_SWIPE_LEFT_AND_RIGHT(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_RIGHT_QUARTER, GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_LEFT_AND_RIGHT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_right_quarter_3finger_swipe_left_and_right_key,
        R.string.pref_shortcut_hold_bottom_right_quarter_3finger_swipe_left_and_right_default),
    HOLD_BOTTOM_RIGHT_QUARTER_3_FINGER_SWIPE_RIGHT_AND_LEFT(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_RIGHT_QUARTER, GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_RIGHT_AND_LEFT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_right_quarter_3finger_swipe_right_and_left_key,
        R.string.pref_shortcut_hold_bottom_right_quarter_3finger_swipe_right_and_left_default),
    HOLD_BOTTOM_RIGHT_QUARTER_3_FINGER_SWIPE_UP_AND_LEFT(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_RIGHT_QUARTER, GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_UP_AND_LEFT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_right_quarter_3finger_swipe_up_and_left_key,
        R.string.pref_shortcut_hold_bottom_right_quarter_3finger_swipe_up_and_left_default),
    HOLD_BOTTOM_RIGHT_QUARTER_3_FINGER_SWIPE_UP_AND_RIGHT(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_RIGHT_QUARTER, GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_UP_AND_RIGHT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_right_quarter_3finger_swipe_up_and_right_key,
        R.string.pref_shortcut_hold_bottom_right_quarter_3finger_swipe_up_and_right_default),
    HOLD_BOTTOM_RIGHT_QUARTER_3_FINGER_SWIPE_DOWN_AND_LEFT(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_RIGHT_QUARTER, GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_DOWN_AND_LEFT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_right_quarter_3finger_swipe_down_and_left_key,
        R.string.pref_shortcut_hold_bottom_right_quarter_3finger_swipe_down_and_left_default),
    HOLD_BOTTOM_RIGHT_QUARTER_3_FINGER_SWIPE_DOWN_AND_RIGHT(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_RIGHT_QUARTER, GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_DOWN_AND_RIGHT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_right_quarter_3finger_swipe_down_and_right_key,
        R.string.pref_shortcut_hold_bottom_right_quarter_3finger_swipe_down_and_right_default),
    HOLD_BOTTOM_RIGHT_QUARTER_3_FINGER_SWIPE_LEFT_AND_UP(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_RIGHT_QUARTER, GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_LEFT_AND_UP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_right_quarter_3finger_swipe_left_and_up_key,
        R.string.pref_shortcut_hold_bottom_right_quarter_3finger_swipe_left_and_up_default),
    HOLD_BOTTOM_RIGHT_QUARTER_3_FINGER_SWIPE_LEFT_AND_DOWN(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_RIGHT_QUARTER, GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_LEFT_AND_DOWN),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_right_quarter_3finger_swipe_left_and_down_key,
        R.string.pref_shortcut_hold_bottom_right_quarter_3finger_swipe_left_and_down_default),
    HOLD_BOTTOM_RIGHT_QUARTER_3_FINGER_SWIPE_RIGHT_AND_UP(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_RIGHT_QUARTER, GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_RIGHT_AND_UP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_right_quarter_3finger_swipe_right_and_up_key,
        R.string.pref_shortcut_hold_bottom_right_quarter_3finger_swipe_right_and_up_default),
    HOLD_BOTTOM_RIGHT_QUARTER_3_FINGER_SWIPE_RIGHT_AND_DOWN(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_RIGHT_QUARTER, GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_RIGHT_AND_DOWN),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_right_quarter_3finger_swipe_right_and_down_key,
        R.string.pref_shortcut_hold_bottom_right_quarter_3finger_swipe_right_and_down_default),
    HOLD_BOTTOM_RIGHT_QUARTER_EDGE_SWIPE_DOWN_FROM_TOP(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_RIGHT_QUARTER, GestureManifold.GESTURE_HOLD_EDGE_SWIPE_DOWN_FROM_TOP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_right_quarter_edge_top_down_key,
        R.string.pref_shortcut_hold_bottom_right_quarter_edge_top_down_default),
    HOLD_BOTTOM_RIGHT_QUARTER_EDGE_SWIPE_UP_FROM_BOTTOM(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_RIGHT_QUARTER, GestureManifold.GESTURE_HOLD_EDGE_SWIPE_UP_FROM_BOTTOM),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_right_quarter_edge_bottom_up_key,
        R.string.pref_shortcut_hold_bottom_right_quarter_edge_bottom_up_default),
    HOLD_BOTTOM_RIGHT_QUARTER_EDGE_SWIPE_RIGHT_FROM_LEFT(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_RIGHT_QUARTER, GestureManifold.GESTURE_HOLD_EDGE_SWIPE_RIGHT_FROM_LEFT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_right_quarter_edge_left_right_key,
        R.string.pref_shortcut_hold_bottom_right_quarter_edge_left_right_default),
    HOLD_BOTTOM_RIGHT_QUARTER_EDGE_SWIPE_LEFT_FROM_RIGHT(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_RIGHT_QUARTER, GestureManifold.GESTURE_HOLD_EDGE_SWIPE_LEFT_FROM_RIGHT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_right_quarter_edge_right_left_key,
        R.string.pref_shortcut_hold_bottom_right_quarter_edge_right_left_default),
    HOLD_BOTTOM_RIGHT_QUARTER_EDGE_SWIPE_UP_ALONG_LEFT(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_RIGHT_QUARTER, GestureManifold.GESTURE_HOLD_EDGE_SWIPE_UP_ALONG_LEFT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_right_quarter_edge_along_left_up_key,
        R.string.pref_shortcut_hold_bottom_right_quarter_edge_along_left_up_default),
    HOLD_BOTTOM_RIGHT_QUARTER_EDGE_SWIPE_DOWN_ALONG_LEFT(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_RIGHT_QUARTER, GestureManifold.GESTURE_HOLD_EDGE_SWIPE_DOWN_ALONG_LEFT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_right_quarter_edge_along_left_down_key,
        R.string.pref_shortcut_hold_bottom_right_quarter_edge_along_left_down_default),
    HOLD_BOTTOM_RIGHT_QUARTER_EDGE_SWIPE_UP_ALONG_RIGHT(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_RIGHT_QUARTER, GestureManifold.GESTURE_HOLD_EDGE_SWIPE_UP_ALONG_RIGHT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_right_quarter_edge_along_right_up_key,
        R.string.pref_shortcut_hold_bottom_right_quarter_edge_along_right_up_default),
    HOLD_BOTTOM_RIGHT_QUARTER_EDGE_SWIPE_DOWN_ALONG_RIGHT(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_RIGHT_QUARTER, GestureManifold.GESTURE_HOLD_EDGE_SWIPE_DOWN_ALONG_RIGHT),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_right_quarter_edge_along_right_down_key,
        R.string.pref_shortcut_hold_bottom_right_quarter_edge_along_right_down_default),
    HOLD_BOTTOM_RIGHT_QUARTER_EDGE_SWIPE_LEFT_ALONG_TOP(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_RIGHT_QUARTER, GestureManifold.GESTURE_HOLD_EDGE_SWIPE_LEFT_ALONG_TOP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_right_quarter_edge_along_top_left_key,
        R.string.pref_shortcut_hold_bottom_right_quarter_edge_along_top_left_default),
    HOLD_BOTTOM_RIGHT_QUARTER_EDGE_SWIPE_RIGHT_ALONG_TOP(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_RIGHT_QUARTER, GestureManifold.GESTURE_HOLD_EDGE_SWIPE_RIGHT_ALONG_TOP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_right_quarter_edge_along_top_right_key,
        R.string.pref_shortcut_hold_bottom_right_quarter_edge_along_top_right_default),
    HOLD_BOTTOM_RIGHT_QUARTER_EDGE_SWIPE_LEFT_ALONG_BOTTOM(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_RIGHT_QUARTER, GestureManifold.GESTURE_HOLD_EDGE_SWIPE_LEFT_ALONG_BOTTOM),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_right_quarter_edge_along_bottom_left_key,
        R.string.pref_shortcut_hold_bottom_right_quarter_edge_along_bottom_left_default),
    HOLD_BOTTOM_RIGHT_QUARTER_EDGE_SWIPE_RIGHT_ALONG_BOTTOM(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_RIGHT_QUARTER, GestureManifold.GESTURE_HOLD_EDGE_SWIPE_RIGHT_ALONG_BOTTOM),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_right_quarter_edge_along_bottom_right_key,
        R.string.pref_shortcut_hold_bottom_right_quarter_edge_along_bottom_right_default),
    HOLD_BOTTOM_RIGHT_QUARTER_CORNER_TOP_LEFT_TAP(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_RIGHT_QUARTER, GestureManifold.GESTURE_HOLD_CORNER_TOP_LEFT_TAP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_right_quarter_corner_top_left_tap_key,
        R.string.pref_shortcut_hold_bottom_right_quarter_corner_top_left_tap_default),
    HOLD_BOTTOM_RIGHT_QUARTER_CORNER_TOP_LEFT_DOUBLE_TAP(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_RIGHT_QUARTER, GestureManifold.GESTURE_HOLD_CORNER_TOP_LEFT_DOUBLE_TAP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_right_quarter_corner_top_left_double_tap_key,
        R.string.pref_shortcut_hold_bottom_right_quarter_corner_top_left_double_tap_default),
    HOLD_BOTTOM_RIGHT_QUARTER_CORNER_TOP_LEFT_TRIPLE_TAP(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_RIGHT_QUARTER, GestureManifold.GESTURE_HOLD_CORNER_TOP_LEFT_TRIPLE_TAP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_right_quarter_corner_top_left_triple_tap_key,
        R.string.pref_shortcut_hold_bottom_right_quarter_corner_top_left_triple_tap_default),
    HOLD_BOTTOM_RIGHT_QUARTER_CORNER_TOP_RIGHT_TAP(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_RIGHT_QUARTER, GestureManifold.GESTURE_HOLD_CORNER_TOP_RIGHT_TAP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_right_quarter_corner_top_right_tap_key,
        R.string.pref_shortcut_hold_bottom_right_quarter_corner_top_right_tap_default),
    HOLD_BOTTOM_RIGHT_QUARTER_CORNER_TOP_RIGHT_DOUBLE_TAP(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_RIGHT_QUARTER, GestureManifold.GESTURE_HOLD_CORNER_TOP_RIGHT_DOUBLE_TAP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_right_quarter_corner_top_right_double_tap_key,
        R.string.pref_shortcut_hold_bottom_right_quarter_corner_top_right_double_tap_default),
    HOLD_BOTTOM_RIGHT_QUARTER_CORNER_TOP_RIGHT_TRIPLE_TAP(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_RIGHT_QUARTER, GestureManifold.GESTURE_HOLD_CORNER_TOP_RIGHT_TRIPLE_TAP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_right_quarter_corner_top_right_triple_tap_key,
        R.string.pref_shortcut_hold_bottom_right_quarter_corner_top_right_triple_tap_default),
    HOLD_BOTTOM_RIGHT_QUARTER_CORNER_BOTTOM_LEFT_TAP(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_RIGHT_QUARTER, GestureManifold.GESTURE_HOLD_CORNER_BOTTOM_LEFT_TAP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_right_quarter_corner_bottom_left_tap_key,
        R.string.pref_shortcut_hold_bottom_right_quarter_corner_bottom_left_tap_default),
    HOLD_BOTTOM_RIGHT_QUARTER_CORNER_BOTTOM_LEFT_DOUBLE_TAP(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_RIGHT_QUARTER, GestureManifold.GESTURE_HOLD_CORNER_BOTTOM_LEFT_DOUBLE_TAP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_right_quarter_corner_bottom_left_double_tap_key,
        R.string.pref_shortcut_hold_bottom_right_quarter_corner_bottom_left_double_tap_default),
    HOLD_BOTTOM_RIGHT_QUARTER_CORNER_BOTTOM_LEFT_TRIPLE_TAP(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_RIGHT_QUARTER, GestureManifold.GESTURE_HOLD_CORNER_BOTTOM_LEFT_TRIPLE_TAP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_right_quarter_corner_bottom_left_triple_tap_key,
        R.string.pref_shortcut_hold_bottom_right_quarter_corner_bottom_left_triple_tap_default),
    HOLD_BOTTOM_RIGHT_QUARTER_CORNER_BOTTOM_RIGHT_TAP(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_RIGHT_QUARTER, GestureManifold.GESTURE_HOLD_CORNER_BOTTOM_RIGHT_TAP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_right_quarter_corner_bottom_right_tap_key,
        R.string.pref_shortcut_hold_bottom_right_quarter_corner_bottom_right_tap_default),
    HOLD_BOTTOM_RIGHT_QUARTER_CORNER_BOTTOM_RIGHT_DOUBLE_TAP(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_RIGHT_QUARTER, GestureManifold.GESTURE_HOLD_CORNER_BOTTOM_RIGHT_DOUBLE_TAP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_right_quarter_corner_bottom_right_double_tap_key,
        R.string.pref_shortcut_hold_bottom_right_quarter_corner_bottom_right_double_tap_default),
    HOLD_BOTTOM_RIGHT_QUARTER_CORNER_BOTTOM_RIGHT_TRIPLE_TAP(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_RIGHT_QUARTER, GestureManifold.GESTURE_HOLD_CORNER_BOTTOM_RIGHT_TRIPLE_TAP),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_right_quarter_corner_bottom_right_triple_tap_key,
        R.string.pref_shortcut_hold_bottom_right_quarter_corner_bottom_right_triple_tap_default),
    HOLD_BOTTOM_RIGHT_QUARTER_2_FINGER_ROTATE_CLOCKWISE(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_RIGHT_QUARTER, GestureManifold.GESTURE_HOLD_2_FINGER_ROTATE_CLOCKWISE),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_right_quarter_2finger_rotate_clockwise_key,
        R.string.pref_shortcut_hold_bottom_right_quarter_2finger_rotate_clockwise_default),
    HOLD_BOTTOM_RIGHT_QUARTER_2_FINGER_ROTATE_COUNTERCLOCKWISE(
        HoldGestureIds.inZone(
            HoldGestureIds.BOTTOM_RIGHT_QUARTER, GestureManifold.GESTURE_HOLD_2_FINGER_ROTATE_COUNTERCLOCKWISE),
        MULTI_FINGER,
        R.string.pref_shortcut_hold_bottom_right_quarter_2finger_rotate_counterclockwise_key,
        R.string.pref_shortcut_hold_bottom_right_quarter_2finger_rotate_counterclockwise_default),

    // Fingerprint.
    FINGERPRINT_SWIPE_UP(
        FingerprintGestureController.FINGERPRINT_GESTURE_SWIPE_UP,
        FINGERPRINT,
        R.string.pref_shortcut_fingerprint_up_key,
        R.string.pref_shortcut_fingerprint_up_default),
    FINGERPRINT_SWIPE_DOWN(
        FingerprintGestureController.FINGERPRINT_GESTURE_SWIPE_DOWN,
        FINGERPRINT,
        R.string.pref_shortcut_fingerprint_down_key,
        R.string.pref_shortcut_fingerprint_down_default),
    FINGERPRINT_SWIPE_LEFT(
        FingerprintGestureController.FINGERPRINT_GESTURE_SWIPE_LEFT,
        FINGERPRINT,
        R.string.pref_shortcut_fingerprint_left_key,
        R.string.pref_shortcut_fingerprint_left_default),
    FINGERPRINT_SWIPE_RIGHT(
        FingerprintGestureController.FINGERPRINT_GESTURE_SWIPE_RIGHT,
        FINGERPRINT,
        R.string.pref_shortcut_fingerprint_right_key,
        R.string.pref_shortcut_fingerprint_right_default);

    SandFlyGesture(int gestureId, @GestureType int gestureType, int keyId, int defaultActionId) {
      this(gestureId, gestureType, RTL_UNRELATED, keyId, defaultActionId);
    }

    SandFlyGesture(
        int gestureId,
        @GestureType int gestureType,
        @RTLType int rtlType,
        int keyId,
        int defaultActionId) {
      this.gestureId = gestureId;
      this.gestureType = gestureType;
      this.rtlType = rtlType;
      this.keyId = keyId;
      this.defaultActionId = defaultActionId;
    }

    final int gestureId;
    @GestureType final int gestureType;
    @RTLType final int rtlType;

    /**
     * For mapping the gesture id to action, we need to consider the variance when gesture set is
     * introduced. When gesture set 0 (default set) is activated, the mapping key is the same as
     * this keyId; otherwise, it needs to append with a '-' and gesture set to resolve the authentic
     * mapped action.
     */
    final int keyId;

    final int defaultActionId;
  }

  /** All supported actions. */
  public enum SandFlyAction {
    UNASSIGNED_ACTION(-1, -1),
    // Basic navigation.
    PERFORM_CLICK(
        R.string.shortcut_value_perform_click_action, R.string.shortcut_perform_click_action),
    PERFORM_DOUBLE_CLICK(
        R.string.shortcut_value_perform_double_click_action,
        R.string.shortcut_perform_double_click_action),
    PERFORM_LONG_CLICK(
        R.string.shortcut_value_perform_long_click_action,
        R.string.shortcut_perform_long_click_action),
    TOUCH_CLICK(R.string.shortcut_value_touch_click_action, R.string.shortcut_touch_click_action),
    PREVIOUS(R.string.shortcut_value_previous, R.string.shortcut_previous),
    NEXT(R.string.shortcut_value_next, R.string.shortcut_next),
    MOVE_TO_ITEM_BELOW(
        R.string.shortcut_value_move_to_item_below, R.string.shortcut_move_to_item_below),
    MOVE_TO_ITEM_ABOVE(
        R.string.shortcut_value_move_to_item_above, R.string.shortcut_move_to_item_above),
    MOVE_TO_ITEM_LEFT(
        R.string.shortcut_value_move_to_item_left, R.string.shortcut_move_to_item_left),
    MOVE_TO_ITEM_RIGHT(
        R.string.shortcut_value_move_to_item_right, R.string.shortcut_move_to_item_right),
    FIRST_IN_SCREEN(R.string.shortcut_value_first_in_screen, R.string.shortcut_first_in_screen),
    LAST_IN_SCREEN(R.string.shortcut_value_last_in_screen, R.string.shortcut_last_in_screen),
    SCROLL_TO_TOP(R.string.shortcut_value_scroll_to_top, R.string.shortcut_scroll_to_top),
    WRITE_READING_CONTROL(
        R.string.shortcut_value_write_reading_control, R.string.shortcut_write_reading_control),
    WRITE_APP_NAME(R.string.shortcut_value_write_app_name, R.string.shortcut_write_app_name),
    BRAILLE_APP_NAME(R.string.shortcut_value_braille_app_name, R.string.shortcut_braille_app_name),
    SCROLL_TO_BOTTOM(R.string.shortcut_value_scroll_to_bottom, R.string.shortcut_scroll_to_bottom),
    REFRESH(R.string.shortcut_value_refresh, R.string.shortcut_refresh),
    ZOOM_IN(R.string.shortcut_value_zoom_in, R.string.shortcut_zoom_in),
    ZOOM_OUT(R.string.shortcut_value_zoom_out, R.string.shortcut_zoom_out),
    TOGGLE_BROWSE_MODE(
        R.string.shortcut_value_toggle_browse_mode, R.string.keycombo_menu_other_toggle_browse_mode),
    TOGGLE_ARROW_KEY_NAV(R.string.shortcut_value_toggle_arrow_key_nav, R.string.arrow_key_nav_toggle),
    TOGGLE_TOUCH_LOCK(R.string.shortcut_value_toggle_touch_lock, R.string.shortcut_toggle_touch_lock),
    TOGGLE_EXPLORE_BY_TOUCH(
        R.string.shortcut_value_toggle_explore_by_touch, R.string.shortcut_toggle_explore_by_touch),
    QUICK_TASKS(R.string.shortcut_value_quick_tasks, R.string.shortcut_quick_tasks),
    TOGGLE_BLACKBERRY_MODE(
        R.string.shortcut_value_toggle_blackberry_mode, R.string.shortcut_toggle_blackberry_mode),
    SEARCH_EMOJI(R.string.shortcut_value_search_emoji, R.string.shortcut_search_emoji),
    CHOOSE_SYMBOL(R.string.shortcut_value_choose_symbol, R.string.shortcut_choose_symbol),
    TOGGLE_EDITING_MODE(
        R.string.shortcut_value_toggle_editing_mode, R.string.shortcut_toggle_editing_mode),
    SPELL_PASSWORD_FIELD(
        R.string.shortcut_value_spell_password_field, R.string.shortcut_spell_password_field),
    TOGGLE_BRAILLE_INPUT(
        R.string.shortcut_value_toggle_braille_input, R.string.shortcut_toggle_braille_input),
    NEXT_WORD_SUGGESTION(
        R.string.shortcut_value_next_word_suggestion, R.string.shortcut_next_word_suggestion),
    PREVIOUS_WORD_SUGGESTION(
        R.string.shortcut_value_previous_word_suggestion,
        R.string.shortcut_previous_word_suggestion),
    TYPE_WORD_SUGGESTION(
        R.string.shortcut_value_type_word_suggestion, R.string.shortcut_type_word_suggestion),
    NEXT_KEYBOARD_LANGUAGE(
        R.string.shortcut_value_next_keyboard_language, R.string.shortcut_next_keyboard_language),
    PREVIOUS_KEYBOARD_LANGUAGE(
        R.string.shortcut_value_previous_keyboard_language,
        R.string.shortcut_previous_keyboard_language),
    PREV_CONTAINER(R.string.shortcut_value_prev_container, R.string.shortcut_prev_container),
    NEXT_CONTAINER(R.string.shortcut_value_next_container, R.string.shortcut_next_container),
    PREVIOUS_WINDOW(R.string.shortcut_value_previous_window, R.string.shortcut_previous_window),
    NEXT_WINDOW(R.string.shortcut_value_next_window, R.string.shortcut_next_window),
    SCROLL_BACK(R.string.shortcut_value_scroll_back, R.string.shortcut_scroll_back),
    SCROLL_FORWARD(R.string.shortcut_value_scroll_forward, R.string.shortcut_scroll_forward),
    SCROLL_UP(R.string.shortcut_value_scroll_up, R.string.shortcut_scroll_up),
    SCROLL_DOWN(R.string.shortcut_value_scroll_down, R.string.shortcut_scroll_down),
    SCROLL_LEFT(R.string.shortcut_value_scroll_left, R.string.shortcut_scroll_left),
    SCROLL_RIGHT(R.string.shortcut_value_scroll_right, R.string.shortcut_scroll_right),

    // System action.
    HOME(R.string.shortcut_value_home, R.string.shortcut_home),
    BACK(R.string.shortcut_value_back, R.string.shortcut_back),
    OVERVIEW(R.string.shortcut_value_overview, R.string.shortcut_overview),
    SYSTEM_OVERVIEW(R.string.shortcut_value_system_overview, R.string.shortcut_system_overview),
    PREVIOUS_APP(R.string.shortcut_value_previous_app, R.string.shortcut_previous_app),
    OLDER_APP(R.string.shortcut_value_older_app, R.string.shortcut_previous_app),
    NEWER_APP(R.string.shortcut_value_newer_app, R.string.shortcut_next_app),
    LAST_APP(R.string.shortcut_value_last_app, R.string.shortcut_last_app),
    TAKE_SCREENSHOT(R.string.shortcut_value_take_screenshot, R.string.shortcut_take_screenshot),
    ANSWER_CALL(R.string.shortcut_value_answer_call, R.string.shortcut_answer_call),
    END_CALL(R.string.shortcut_value_end_call, R.string.shortcut_end_call),
    SPLIT_SCREEN(R.string.shortcut_value_split_screen, R.string.title_split_screen),
    NOTIFICATIONS(R.string.shortcut_value_notifications, R.string.shortcut_notifications),
    SYSTEM_NOTIFICATIONS(
        R.string.shortcut_value_system_notifications, R.string.shortcut_system_notifications),
    QUICK_SETTINGS(R.string.shortcut_value_quick_settings, R.string.shortcut_quick_settings),
    SYSTEM_QUICK_SETTINGS(
        R.string.shortcut_value_system_quick_settings, R.string.shortcut_system_quick_settings),
    LOCK_SCREEN(R.string.shortcut_value_lock_screen, R.string.shortcut_lock_screen),
    POWER_MENU(R.string.shortcut_value_power_menu, R.string.shortcut_power_menu),
    RESTART_PHONE(R.string.shortcut_value_restart_phone, R.string.shortcut_restart_phone),
    POWER_OFF_PHONE(R.string.shortcut_value_power_off_phone, R.string.shortcut_power_off_phone),
    ALL_APPS(R.string.shortcut_value_all_apps, R.string.shortcut_all_apps),
    A11Y_BUTTON(R.string.shortcut_value_a11y_button, R.string.shortcut_a11y_button),
    A11Y_BUTTON_LONG_PRESS(
        R.string.shortcut_value_a11y_button_long_press, R.string.shortcut_a11y_button_long_press),
    TOGGLE_MAGNIFICATION(
        R.string.shortcut_value_toggle_magnification, R.string.shortcut_toggle_magnification),
    TOGGLE_COLOR_INVERSION(
        R.string.shortcut_value_toggle_color_inversion, R.string.shortcut_toggle_color_inversion),

    // Reading control.
    READ_FROM_TOP(R.string.shortcut_value_read_from_top, R.string.shortcut_read_from_top),
    READ_FROM_CURRENT(
        R.string.shortcut_value_read_from_current, R.string.shortcut_read_from_current),
    REPEAT_LAST_PHRASE(
        R.string.shortcut_value_repeat_last_spoken_phrase,
        R.string.title_repeat_last_spoken_phrase),
    SPELL_LAST_PHRASE(
        R.string.shortcut_value_spell_last_spoken_phrase, R.string.title_spell_last_spoken_phrase),
    SPEECH_HISTORY(R.string.shortcut_value_speech_history, R.string.title_speech_history),
    TRANSLATE_LAST_PHRASE(
        R.string.shortcut_value_translate_last_spoken_phrase,
        R.string.title_translate_last_spoken_phrase),
    PAUSE_OR_RESUME_FEEDBACK(
        R.string.shortcut_value_pause_or_resume_feedback,
        R.string.shortcut_pause_or_resume_feedback),
    TOGGLE_VOICE_FEEDBACK(
        R.string.shortcut_value_toggle_voice_feedback, R.string.shortcut_toggle_voice_feedback),
    SHOW_LANGUAGE_OPTIONS(
        R.string.shortcut_value_show_language_options, R.string.shortcut_show_language_options),
    VOICE_PROFILES(R.string.shortcut_value_voice_profiles, R.string.shortcut_voice_profiles),
    GESTURE_PROFILES(R.string.shortcut_value_gesture_profiles, R.string.shortcut_gesture_profiles),
    TURN_OFF_SANDFLY(R.string.shortcut_value_turn_off_sandfly, R.string.turn_off_sandfly),
    PREVIOUS_GESTURE_PROFILE(
        R.string.shortcut_value_previous_gesture_profile,
        R.string.shortcut_previous_gesture_profile),
    NEXT_GESTURE_PROFILE(
        R.string.shortcut_value_next_gesture_profile, R.string.shortcut_next_gesture_profile),
    APP_GESTURES_FOR_APP(
        R.string.shortcut_value_app_gestures_for_app, R.string.shortcut_app_gestures_for_app),
    ADD_MACRO_FOR_APP(
        R.string.shortcut_value_add_macro_for_app, R.string.shortcut_add_macro_for_app),
    ITEM_GESTURES_FOR_ITEM(
        R.string.shortcut_value_item_gestures_for_item, R.string.shortcut_item_gestures_for_item),
    LIST_GESTURES(R.string.shortcut_value_list_gestures, R.string.shortcut_list_gestures),
    LIST_APP_GESTURES(
        R.string.shortcut_value_list_app_gestures, R.string.shortcut_list_app_gestures),
    SETTINGS_PROFILES(
        R.string.shortcut_value_settings_profiles, R.string.shortcut_settings_profiles),
    PREVIOUS_SETTINGS_PROFILE(
        R.string.shortcut_value_previous_settings_profile,
        R.string.shortcut_previous_settings_profile),
    NEXT_SETTINGS_PROFILE(
        R.string.shortcut_value_next_settings_profile, R.string.shortcut_next_settings_profile),
    PREVIOUS_VOICE_PROFILE(
        R.string.shortcut_value_previous_voice_profile, R.string.shortcut_previous_voice_profile),
    NEXT_VOICE_PROFILE(
        R.string.shortcut_value_next_voice_profile, R.string.shortcut_next_voice_profile),

    // Menu control.
    SANDFLY_BREAKOUT(
        R.string.shortcut_value_sandfly_breakout, R.string.shortcut_sandfly_breakout),
    SELECT_PREVIOUS_SETTING(
        R.string.shortcut_value_select_previous_setting, R.string.shortcut_select_previous_setting),
    SELECT_NEXT_SETTING(
        R.string.shortcut_value_select_next_setting, R.string.shortcut_select_next_setting),
    SELECTED_SETTING_PREVIOUS_ACTION(
        R.string.shortcut_value_selected_setting_previous_action,
        R.string.shortcut_selected_setting_previous_action),
    SELECTED_SETTING_NEXT_ACTION(
        R.string.shortcut_value_selected_setting_next_action,
        R.string.shortcut_selected_setting_next_action),

    // Text editing.
    START_SELECTION_MODE(
        R.string.shortcut_value_start_selection_mode,
        R.string.title_edittext_breakout_start_selection_mode),
    TEXT_START(R.string.shortcut_value_text_start, R.string.shortcut_text_start),
    TEXT_END(R.string.shortcut_value_text_end, R.string.shortcut_text_end),
    SELECT_ALL(R.string.shortcut_value_select_all, android.R.string.selectAll),
    CLEAR_SELECTION(
        R.string.shortcut_value_clear_selection, R.string.title_clear_selection),
    COPY(R.string.shortcut_value_copy, android.R.string.copy),
    ADD_TO_CLIPBOARD(R.string.shortcut_value_add_to_clipboard, R.string.shortcut_add_to_clipboard),
    CLIPBOARD_HISTORY(R.string.shortcut_value_clipboard_history, R.string.title_clipboard_history),
    EDITING_MENU(R.string.shortcut_value_editing_menu, R.string.title_editing_menu),
    CUT(R.string.shortcut_value_cut, android.R.string.cut),
    GRANULAR_EDITING(R.string.shortcut_value_granular_editing, R.string.granular_editing_title),
    INSERT_MATH(R.string.shortcut_value_insert_math, R.string.math_editor_title),
    DICTATE(R.string.shortcut_value_dictate, R.string.shortcut_dictate),
    VOICE_EDITING(R.string.shortcut_value_voice_editing, R.string.shortcut_voice_editing),
    SWITCH_KEYBOARD(R.string.shortcut_value_switch_keyboard, R.string.shortcut_switch_keyboard),
    PREVIOUS_KEYBOARD(
        R.string.shortcut_value_previous_keyboard, R.string.shortcut_previous_keyboard),
    PASTE(R.string.shortcut_value_paste, android.R.string.paste),
    SUBMIT_TEXT(R.string.shortcut_value_submit_text, R.string.shortcut_submit_text),
    CLEAR_TEXT(R.string.shortcut_value_clear_text, R.string.shortcut_clear_text),
    COPY_TO_START_OF_DOCUMENT(
        R.string.shortcut_value_copy_to_start_of_document, R.string.shortcut_copy_to_start_of_document),
    COPY_TO_END_OF_DOCUMENT(
        R.string.shortcut_value_copy_to_end_of_document, R.string.shortcut_copy_to_end_of_document),
    DELETE_TO_START_OF_DOCUMENT(
        R.string.shortcut_value_delete_to_start_of_document, R.string.shortcut_delete_to_start_of_document),
    DELETE_TO_END_OF_DOCUMENT(
        R.string.shortcut_value_delete_to_end_of_document, R.string.shortcut_delete_to_end_of_document),
    CHARACTER_COUNT(R.string.shortcut_value_character_count, R.string.shortcut_character_count),
    COPY_LAST_SPOKEN_UTTERANCE(
        R.string.shortcut_value_copy_last_spoken_phrase, R.string.title_copy_last_spoken_phrase),
    ADD_LAST_SPOKEN_PHRASE_TO_CLIPBOARD(
        R.string.shortcut_value_add_last_spoken_phrase_to_clipboard,
        R.string.title_add_last_spoken_phrase_to_clipboard),
    SELECT_LAST_SPOKEN_PHRASE_WORD_BY_WORD(
        R.string.shortcut_value_select_last_spoken_phrase_word_by_word,
        R.string.title_select_last_spoken_phrase_word_by_word),
    COPY_TEXT_FROM_SCREEN(
        R.string.shortcut_value_copy_text_from_screen,
        R.string.title_copy_text_from_screen),
    CONTINUOUS_COPY(R.string.shortcut_value_continuous_copy, R.string.title_continuous_copy),
    BRAILLE_KEYBOARD(R.string.shortcut_value_braille_keyboard, R.string.shortcut_braille_keyboard),

    // Special features.
    MEDIA_CONTROL(R.string.shortcut_value_media_control, R.string.shortcut_media_control),
    DICTATE_OR_MEDIA_CONTROL(
        R.string.shortcut_value_dictate_or_media_control,
        R.string.shortcut_dictate_or_media_control),
    INCREASE_VOLUME(R.string.shortcut_value_increase_volume, R.string.shortcut_increase_volume),
    DECREASE_VOLUME(R.string.shortcut_value_decrease_volume, R.string.shortcut_decrease_volume),
    READ_NOTIFICATIONS(
        R.string.shortcut_value_read_notifications, R.string.shortcut_read_notifications),
    TOGGLE_NOTIFICATION_SPEECH(
        R.string.shortcut_value_toggle_notification_speech,
        R.string.shortcut_toggle_notification_speech),
    TOGGLE_TIME_ANNOUNCEMENTS(
        R.string.shortcut_value_toggle_time_announcements,
        R.string.shortcut_toggle_time_announcements),
    READ_LAST_NOTIFICATION(
        R.string.shortcut_value_read_last_notification, R.string.shortcut_read_last_notification),
    STOP_NOTIFICATION(
        R.string.shortcut_value_stop_notification, R.string.shortcut_stop_notification),
    INCREASE_MEDIA_VOLUME(
        R.string.shortcut_value_increase_media_volume, R.string.shortcut_increase_media_volume),
    DECREASE_MEDIA_VOLUME(
        R.string.shortcut_value_decrease_media_volume, R.string.shortcut_decrease_media_volume),
    NEXT_TRACK(R.string.shortcut_value_next_track, R.string.shortcut_next_track),
    PREVIOUS_TRACK(R.string.shortcut_value_previous_track, R.string.shortcut_previous_track),
    REWIND(R.string.shortcut_value_rewind, R.string.shortcut_rewind),
    FAST_FORWARD(R.string.shortcut_value_fast_forward, R.string.shortcut_fast_forward),
    VOICE_COMMANDS(R.string.shortcut_value_voice_commands, R.string.shortcut_voice_commands),
    SCREEN_SEARCH(R.string.shortcut_value_screen_search, R.string.title_show_screen_search),
    SHOW_HIDE_SCREEN(R.string.shortcut_value_show_hide_screen, R.string.title_show_hide_screen),
    TOGGLE_KEEP_SCREEN_ON(
        R.string.shortcut_value_toggle_keep_screen_on, R.string.shortcut_toggle_keep_screen_on),
    PAUSE_SANDFLY(R.string.shortcut_value_pause_sandfly, R.string.title_pause_sandfly),
    PASS_THROUGH_NEXT_GESTURE(
        R.string.shortcut_value_pass_through_next_gesture, R.string.shortcut_pass_through_next),
    TOGGLE_DIRECT_TOUCH_APP(
        R.string.shortcut_value_toggle_direct_touch_app, R.string.shortcut_toggle_direct_touch_app),
    TOGGLE_DOUBLE_TAP_TAPS_APP(
        R.string.shortcut_value_toggle_double_tap_taps_app,
        R.string.shortcut_toggle_double_tap_taps_app),
    SCREEN_GRID(R.string.shortcut_value_screen_grid, R.string.screen_grid_title),
    SAVED_POINTS(R.string.shortcut_value_saved_points, R.string.saved_points_title),
    NAME_GRID_POINT(R.string.shortcut_value_name_grid_point, R.string.screen_grid_name_point),
    MATH_MENU(R.string.shortcut_value_math_menu, R.string.math_menu),
    EXPLORE_MATH(R.string.shortcut_value_explore_math, R.string.math_explore),
    EXPLORE_CHART(R.string.shortcut_value_explore_chart, R.string.math_explore_chart),
    TOGGLE_CTRL_TO_APP(
        R.string.shortcut_value_toggle_ctrl_to_app, R.string.shortcut_toggle_ctrl_to_app),
    PRINT_NODE_TREE(R.string.shortcut_value_print_node_tree, R.string.shortcut_print_node_tree),
    PRINT_PERFORMANCE_STATS(
        R.string.shortcut_value_print_performance_stats, R.string.shortcut_print_performance_stats),
    SHOW_CUSTOM_ACTIONS(
        R.string.shortcut_value_show_custom_actions, R.string.shortcut_show_custom_actions),
    NAVIGATE_BRAILLE_SETTINGS(
        R.string.shortcut_value_braille_display_settings,
        R.string.shortcut_braille_display_settings),
    TUTORIAL(R.string.shortcut_value_tutorial, R.string.shortcut_tutorial),
    CONTROL_TELLING_TIME(
        R.string.shortcut_value_control_telling_time, R.string.shortcut_control_speak_time),
    PRACTICE_GESTURE(
        R.string.shortcut_value_practice_gestures, R.string.shortcut_practice_gestures),
    REPORT_GESTURE(R.string.shortcut_value_report_gesture, R.string.shortcut_report_gesture),
    TOGGLE_BRAILLE_DISPLAY_ON_OFF(
        R.string.shortcut_value_toggle_braille_display, R.string.shortcut_toggle_braille_display),
    SCREEN_OVERVIEW(R.string.shortcut_value_screen_overview, R.string.title_summarize_view),
    DESCRIBE_IMAGE(R.string.shortcut_value_describe_image, R.string.title_image_caption),
    TAKE_PICTURE_AND_DESCRIBE(
        R.string.shortcut_value_take_picture_and_describe,
        R.string.title_take_picture_and_describe),
    SPEAK_SCREEN_DESCRIPTION(
        R.string.shortcut_value_speak_screen_description, R.string.title_speak_screen_description),
    SPEAK_IMAGE_DESCRIPTION(
        R.string.shortcut_value_speak_image_description, R.string.title_speak_image_description),
    ASK_ABOUT_SCREEN(R.string.shortcut_value_ask_about_screen, R.string.title_ask_about_screen),
    ASK_ABOUT_IMAGE(R.string.shortcut_value_ask_about_image, R.string.title_ask_about_image),
    REPORT_AI_RESPONSE(
        R.string.shortcut_value_report_ai_response, R.string.shortcut_report_ai_response),
    ANNOUNCE_CURRENT_TIME_AND_DATE(
        R.string.shortcut_value_announce_current_time_and_date,
        R.string.shortcut_announce_current_time_and_date),
    ANNOUNCE_CURRENT_TITLE(
        R.string.shortcut_value_announce_current_title, R.string.shortcut_announce_current_title),
    ANNOUNCE_BATTERY_STATE(
        R.string.shortcut_value_announce_battery_state, R.string.shortcut_announce_battery_state),
    SAY_CALLER(R.string.shortcut_value_say_caller, R.string.shortcut_say_caller),
    ANNOUNCE_STATUS(R.string.shortcut_value_announce_status, R.string.shortcut_announce_status),
    SPEAK_POSITION(R.string.shortcut_value_speak_position, R.string.shortcut_speak_position),
    SPEAK_COORDINATES(
        R.string.shortcut_value_speak_coordinates, R.string.shortcut_speak_coordinates),
    INSPECT_ITEM(R.string.shortcut_value_inspect_item, R.string.shortcut_inspect_item),
    COPY_ITEM_DETAILS(R.string.shortcut_value_copy_item_details, R.string.shortcut_copy_item_details),
    COPY_SCREEN_TREE(R.string.shortcut_value_copy_screen_tree, R.string.shortcut_copy_screen_tree),
    TOGGLE_SCRIPTS(R.string.shortcut_value_toggle_scripts, R.string.shortcut_toggle_scripts),
    ANNOUNCE_PHONETIC_PRONUNCIATION(
        R.string.shortcut_value_announce_phonetic_pronunciation,
        R.string.shortcut_announce_phonetic_pronunciation),
    SPEECH_PITCH_INCREASE(
        R.string.shortcut_value_speech_pitch_increase, R.string.shortcut_speech_pitch_increase),
    SPEECH_PITCH_DECREASE(
        R.string.shortcut_value_speech_pitch_decrease, R.string.shortcut_speech_pitch_decrease),
    SPEECH_RATE_INCREASE(
        R.string.shortcut_value_speech_rate_increase, R.string.shortcut_speech_rate_increase),
    SPEECH_RATE_DECREASE(
        R.string.shortcut_value_speech_rate_decrease, R.string.shortcut_speech_rate_decrease),
    PREVIOUS_ROW(R.string.shortcut_value_row_up, R.string.shortcut_row_up),
    PREVIOUS_COLUMN(R.string.shortcut_value_column_left, R.string.shortcut_column_left),
    NEXT_ROW(R.string.shortcut_value_row_down, R.string.shortcut_row_down),
    NEXT_COLUMN(R.string.shortcut_value_column_right, R.string.shortcut_column_right),
    CONTROL_TEXT_FORMATTING(
        R.string.shortcut_value_control_text_formatting, R.string.title_switch_text_formatting),
    DESCRIBE_TEXT_FORMATTING(
        R.string.shortcut_value_describe_text_formatting, R.string.title_text_formatting_menu);

    @StringRes final int actionKeyResId;
    @StringRes final int actionNameResId;

    SandFlyAction(@StringRes int actionKeyResId, @StringRes int actionNameResId) {
      this.actionKeyResId = actionKeyResId;
      this.actionNameResId = actionNameResId;
    }
  }

  ///////////////////////////////////////////////////////////////////////////
  // Constants

  // Copies hidden constants from framework.
  /**
   * The user has performed a touch-exploration gesture on the touch screen without ever triggering
   * gesture detection. This gesture is only dispatched when {@link
   * FeatureSupport#FLAG_SEND_MOTION_EVENTS} is set.
   */
  public static final int GESTURE_TOUCH_EXPLORATION = -2;

  /**
   * The user has performed a passthrough gesture on the touch screen without ever triggering
   * gesture detection. This gesture is only dispatched when {@link
   * FeatureSupport#FLAG_SEND_MOTION_EVENTS} is set.
   */
  public static final int GESTURE_PASSTHROUGH = -1;

  ////////////////////////////////////////////////////////////////////////////////////////////////
  // Member variables

  protected String actionUnassigned;
  protected String actionSandFlyContextMenu;
  protected String actionNextReadingMenuSetting;
  protected String actionReadingMenuUp;
  protected String actionReadingMenuDown;
  protected String actionShortcut;
  protected String nextWindowShortcut;
  protected String mediaControlShortcut;
  protected String legacyMediaControlShortcut;

  private final String actionGestureUnsupported;

  private Context context;
  private boolean gestureSetEnabled;
  // Specify which gesture set (0/1) is activated. Default value is 0.
  private int currentGestureSet;
  private final SharedPreferences prefs;
  private int previousScreenLayout = 0;
  // Whether the map was last loaded while the gesture navigation areas passed through to Android,
  // which leaves out edge and corner gestures.
  private boolean loadedForAndroidGestureNavigation;
  // Set when the service stops; the gestures aren't loaded again after that.
  private boolean unbound;
  private final List<HashMap<String, GestureCollector>> actionToGesture = new ArrayList<>();
  private final List<HashMap<Integer, String>> gestureIdToActionKey = new ArrayList<>();
  private HashMap<Integer, String> fingerprintGestureIdToActionKey = new HashMap<>();

  // The preference keys that the map was last loaded from.
  private Set<String> loadedKeys = new HashSet<>();

  // The preference key of each gesture, which names it in the gestures of each app.
  private volatile Map<Integer, String> gestureIdToKey = new HashMap<>();

  /**
   * Reloads the gestures when a setting they are loaded from changes. Reloading them for every
   * setting, such as each step of the speech rate, held the main thread for 0.1 to 0.2 seconds on
   * some phones. Settings profiles write many settings at once; they are loaded once afterwards, in
   * {@link #onSettingsProfilesApplied}.
   */
  private final OnSharedPreferenceChangeListener sharedPreferenceChangeListener =
      (prefs, key) -> {
        if (SettingsProfiles.isWriting()) {
          return;
        }
        // The key is null when all settings are cleared.
        if (key == null || loadedKeys.contains(key)) {
          loadGestureIdToActionKeyMap();
        }
        // Which gesture each key belongs to swaps with the switch.
        if (context.getString(R.string.pref_mirror_gestures_rtl_key).equals(key)) {
          loadGestureKeys();
        }
        if (context.getResources().getString(R.string.pref_gesture_set_key).equals(key)) {
          currentGestureSet =
              SharedPreferencesUtils.getIntFromStringPref(
                  prefs,
                  context.getResources(),
                  R.string.pref_gesture_set_key,
                  R.string.pref_gesture_set_value_default);
        } else if (context
            .getResources()
            .getString(R.string.pref_multiple_gesture_set_key)
            .equals(key)) {
          gestureSetEnabled =
              isGestureSetEnabled(
                  context,
                  prefs,
                  R.string.pref_multiple_gesture_set_key,
                  R.bool.pref_multiple_gesture_set_default);
        }
      };

  public GestureShortcutMapping(Context context) {
    this.context = context;
    actionGestureUnsupported = context.getString(R.string.shortcut_value_unsupported);
    actionUnassigned = context.getString(R.string.shortcut_value_unassigned);
    actionSandFlyContextMenu = context.getString(R.string.shortcut_value_sandfly_breakout);
    actionNextReadingMenuSetting = context.getString(R.string.shortcut_value_select_next_setting);
    actionReadingMenuUp =
        context.getString(R.string.shortcut_value_selected_setting_previous_action);
    actionReadingMenuDown = context.getString(R.string.shortcut_value_selected_setting_next_action);
    actionShortcut = context.getString(R.string.shortcut_value_show_custom_actions);
    nextWindowShortcut = context.getString(R.string.shortcut_value_next_window);
    mediaControlShortcut = context.getString(R.string.shortcut_value_dictate_or_media_control);
    legacyMediaControlShortcut = context.getString(R.string.shortcut_value_media_control);
    prefs = SharedPreferencesUtils.getSharedPreferences(context);
    prefs.registerOnSharedPreferenceChangeListener(sharedPreferenceChangeListener);
    loadGestureIdToActionKeyMap();
    loadGestureKeys();
    loadGestureSet();
  }

  /** Reads whether gesture sets are on and which one is used; the first while they are off. */
  private void loadGestureSet() {
    gestureSetEnabled =
        isGestureSetEnabled(
            context,
            prefs,
            R.string.pref_multiple_gesture_set_key,
            R.bool.pref_multiple_gesture_set_default);
    currentGestureSet =
        gestureSetEnabled
            ? SharedPreferencesUtils.getIntFromStringPref(
                prefs,
                context.getResources(),
                R.string.pref_gesture_set_key,
                R.string.pref_gesture_set_value_default)
            : 0;
  }

  /** Loads the gestures again after settings profiles wrote settings, which the listener skips. */
  public void onSettingsProfilesApplied() {
    if (unbound) {
      return;
    }
    loadGestureSet();
    loadGestureIdToActionKeyMap();
    loadGestureKeys();
  }

  public void onConfigurationChanged(Configuration newConfig) {
    if (newConfig == null) {
      return;
    }
    if (newConfig.screenLayout != previousScreenLayout) {
      loadGestureIdToActionKeyMap();
      loadGestureKeys();
      previousScreenLayout = newConfig.screenLayout;
    } else if (AndroidGestureNavigation.isOn(context) != loadedForAndroidGestureNavigation) {
      // A change of Android's navigation mode comes with the same screen layout, and decides
      // whether edge and corner gestures are in the map.
      loadGestureIdToActionKeyMap();
    }
  }

  public void onUnbind() {
    unbound = true;
    prefs.unregisterOnSharedPreferenceChangeListener(sharedPreferenceChangeListener);
  }

  public int switchGestureSet(boolean isNext) {
    gestureSetEnabled =
        isGestureSetEnabled(
            context,
            prefs,
            R.string.pref_multiple_gesture_set_key,
            R.bool.pref_multiple_gesture_set_default);

    if (!gestureSetEnabled) {
      currentGestureSet = 0;
      return 0;
    }
    int gestureSet =
        SharedPreferencesUtils.getIntFromStringPref(
            prefs,
            context.getResources(),
            R.string.pref_gesture_set_key,
            R.string.pref_gesture_set_value_default);
    gestureSet =
        isNext
            ? (gestureSet + 1) % NUMBER_OF_GESTURE_SET
            : (gestureSet == 0) ? (NUMBER_OF_GESTURE_SET - 1) : (gestureSet - 1);
    SharedPreferencesUtils.putStringPref(
        prefs, context.getResources(), R.string.pref_gesture_set_key, String.valueOf(gestureSet));
    return gestureSet;
  }

  /** Returns gesture shortcut name for talkback context menu. */
  @Override
  @Nullable
  public CharSequence nodeMenuShortcut() {
    return getGestureFromActionKey(actionSandFlyContextMenu);
  }

  @Override
  @Nullable
  public CharSequence readingMenuNextSettingShortcut() {
    return getGestureFromActionKey(actionNextReadingMenuSetting);
  }

  @Override
  @Nullable
  public CharSequence readingMenuDownShortcut() {
    return getGestureFromActionKey(actionReadingMenuDown);
  }

  @Override
  @Nullable
  public CharSequence readingMenuUpShortcut() {
    return getGestureFromActionKey(actionReadingMenuUp);
  }

  @Override
  @Nullable
  public CharSequence actionsShortcut() {
    return getGestureFromActionKey(actionShortcut);
  }

  @Override
  @Nullable
  public CharSequence nextWindowShortcut() {
    return getGestureFromActionKey(nextWindowShortcut);
  }

  @Override
  @Nullable
  public CharSequence mediaControlShortcut() {
    CharSequence shortcut = getGestureFromActionKey(mediaControlShortcut);
    return TextUtils.isEmpty(shortcut)
        ? getGestureFromActionKey(legacyMediaControlShortcut)
        : shortcut;
  }

  @Override
  public CharSequence screenSearchNoKeywordHint() {
    return GestureHints.screenSearchNoKeywordHint(context, this);
  }

  /**
   * Gets corresponding action from gesture-action mappings: from the gesture profile in use,
   * Gestures on items and Gestures in apps, in the order of {@link GestureOrder}, then the gesture
   * set in use. Scripts are left out; see {@link #getActionSource}.
   *
   * @param gestureId The gesture id corresponds to the action
   * @return action key string
   */
  public String getActionKeyFromGestureId(int gestureId) {
    @Nullable String gestureKey = gestureIdToKey.get(gestureId);
    for (GestureOrder.Source source : GestureOrder.order()) {
      @Nullable String action = sourceAction(source, gestureKey);
      if (action != null) {
        return action;
      }
    }
    return getActionKeyFromGestureId(currentGestureSet, gestureId);
  }

  /**
   * Returns the first of the gesture profile in use, Gestures on items and Gestures in apps, in the
   * order of {@link GestureOrder}, that gives the gesture a command, or null when none does and the
   * gesture set decides.
   */
  @Nullable
  public GestureOrder.Source getActionSource(int gestureId) {
    return getActionSourceFromPrefKey(gestureIdToKey.get(gestureId));
  }

  /**
   * Returns the first source that gives the gesture of preference key {@code key} a command, as
   * {@link #getActionSource} does, for gestures that have no gesture ID such as back taps.
   */
  @Nullable
  public GestureOrder.Source getActionSourceFromPrefKey(@Nullable String key) {
    for (GestureOrder.Source source : GestureOrder.order()) {
      if (sourceAction(source, key) != null) {
        return source;
      }
    }
    return null;
  }

  /** The command {@code source} gives the gesture of preference key {@code key}, or null. */
  @Nullable
  private static String sourceAction(GestureOrder.Source source, @Nullable String key) {
    switch (source) {
      case PROFILE:
        return GestureProfiles.action(key);
      case ITEMS:
        return ItemGestures.action(key);
      case APP:
        return AppGestures.action(key);
      default:
        return null;
    }
  }

  /**
   * Returns whether the gesture runs a command, from the gesture profile in use, a rule of Gestures
   * on items, the app shown or the gesture set in use.
   */
  public boolean isAssigned(int gestureId) {
    return !TextUtils.equals(getActionKeyFromGestureId(gestureId), actionUnassigned);
  }

  /**
   * Returns the action of the gesture of preference key {@code key}, without a gesture set, for
   * gestures that have no gesture ID such as back taps: the gesture profile in use, Gestures on
   * items and Gestures in apps in the order of {@link GestureOrder}, then the gesture set in use.
   */
  public String getActionKeyFromPrefKey(String key, String defaultValue) {
    for (GestureOrder.Source source : GestureOrder.order()) {
      @Nullable String action = sourceAction(source, key);
      if (action != null) {
        return action;
      }
    }
    int gestureSet = gestureSetEnabled ? currentGestureSet : 0;
    return prefs.getString(
        getPrefKeyWithGestureSet(GestureLayout.key(prefs, key), gestureSet),
        GestureLayout.defaultValue(context, prefs, key, defaultValue));
  }

  /** Returns the preference key of the gesture {@code gestureId}, without a gesture set, or null. */
  @Nullable
  public String getGestureKey(int gestureId) {
    return gestureIdToKey.get(gestureId);
  }

  private void loadGestureKeys() {
    Map<Integer, String> keys = new HashMap<>();
    for (SandFlyGesture gesture : SandFlyGesture.values()) {
      // Fingerprint gesture IDs are numbered apart from the others.
      if (gesture.gestureType == FINGERPRINT || skipGestureForRTL(gesture)) {
        continue;
      }
      keys.put(gesture.gestureId, context.getString(gesture.keyId));
    }
    gestureIdToKey = keys;
  }

  private String getActionKeyFromGestureId(int index, int gestureId) {
    if (index < 0 || index >= NUMBER_OF_GESTURE_SET) {
      // Uses index 0 as a fallback.
      LogUtils.w(TAG, "Gesture set is not allowed; fallback to 0.");
      index = 0;
    }
    if (gestureId == GESTURE_TAP_HOLD_AND_2ND_FINGER_FORWARD_DOUBLE_TAP
        || gestureId == GESTURE_TAP_HOLD_AND_2ND_FINGER_BACKWARD_DOUBLE_TAP) {
      // These 2 gestures are dedicated for switching gesture set.
      return gestureSetEnabled ? context.getString(R.string.switch_gesture_set) : actionUnassigned;
    }
    String action = gestureIdToActionKey.get(index).get(gestureId);
    return action == null ? actionUnassigned : action;
  }

  /** Returns {@code true} if this gesture is supported. */
  public boolean isSupportedGesture(int gestureId) {
    String action = gestureIdToActionKey.get(0).get(gestureId);
    return action != null && !TextUtils.equals(action, actionGestureUnsupported);
  }

  /**
   * Gets corresponding action from fingerprint gesture-action mappings.
   *
   * @param fingerprintGestureId The fingerprint gesture id corresponds to the action
   * @return action key string
   */
  public String getActionKeyFromFingerprintGestureId(int fingerprintGestureId) {
    String action = fingerprintGestureIdToActionKey.get(fingerprintGestureId);
    return action == null ? actionUnassigned : action;
  }

  /**
   * Gets the highest priority gesture text for given action, including fingerprint gestures.
   *
   * <p><b>Priority:</b> 1. Default multi-finger gesture. 2. Default single-finger gesture. 3. User
   * customized multi-finger gesture. 4. User customized single-finger gesture. 5. Fingerprint
   * gesture.
   *
   * @param action The corresponding action assigned to the gesture
   * @return gesture text, or null if no gesture assigned to the action
   */
  @Nullable
  public String getGestureFromActionKey(String action) {
    if (TextUtils.isEmpty(action) || !actionToGesture.get(currentGestureSet).containsKey(action)) {
      return null;
    }

    GestureCollector gestureCollector = actionToGesture.get(currentGestureSet).get(action);
    SandFlyGesture gesture = gestureCollector.getPrioritizedGesture();
    if (gesture == null) {
      LogUtils.w(
          TAG, "The Action is loaded in the mapping table, but no suitable gesture be found.");
      return null;
    }

    if (gesture.gestureType == FINGERPRINT) {
      return getFingerprintGestureString(context, gesture.gestureId);
    }

    return getGestureString(context, gesture.gestureId);
  }

  /**
   * Gets the gesture text from {@link #getGestureFromActionKey(String)} for each action.
   *
   * @param actions The corresponding actions assigned to the gesture
   * @return a list of gesture texts
   */
  @NonNull
  public List<String> getGestureTextsFromActionKeys(String... actions) {
    List<String> matchedGestures = new ArrayList<>();

    for (String action : actions) {
      String gestureString = getGestureFromActionKey(action);
      if (!TextUtils.isEmpty(gestureString)) {
        matchedGestures.add(gestureString);
      }
    }
    return matchedGestures;
  }

  /** Returns the action of each gesture in the current gesture set, by gesture ID. */
  public Map<Integer, String> getGestureActions() {
    return new HashMap<>(gestureIdToActionKey.get(currentGestureSet));
  }

  /**
   * Returns an action-gesture mapping including all actions. The map key is an action key. The map
   * value is the text of the gesture which is assigned to the action.
   */
  public HashMap<String, String> getAllGestureTexts() {
    final HashMap<String, String> actionKeyToGestureText = new HashMap<>();
    actionToGesture
        .get(currentGestureSet)
        .forEach(
            (action, gestureCollector) -> {
              SandFlyGesture gesture = gestureCollector.getPrioritizedGesture();
              if (gesture == null) {
                return;
              }

              if (gesture.gestureType == FINGERPRINT) {
                actionKeyToGestureText.put(
                    action, getFingerprintGestureString(context, gesture.gestureId));
              } else {
                actionKeyToGestureText.put(action, getGestureString(context, gesture.gestureId));
              }
            });
    return actionKeyToGestureText;
  }

  /** Loads gesture-action mappings from shared preference. */
  private void loadGestureIdToActionKeyMap() {
    loadGestureIdToActionKeyMap(
        FeatureSupport.isMultiFingerGestureSupported(),
        FeatureSupport.isFingerprintGestureSupported(context));
  }

  /** Loads gesture-action mappings with multi-finger gesture on. It's only for testing purpose. */
  @VisibleForTesting
  protected void loadGestureIdToActionKeyMapWithMultiFingerGesture() {
    loadGestureIdToActionKeyMap(
        /* isMultiFingerOn= */ true, FeatureSupport.isFingerprintGestureSupported(context));
  }

  private void loadGestureIdToActionKeyMap(boolean isMultiFingerOn, boolean isFingerprintOn) {
    LogUtils.d(
        TAG,
        "loadActionToGestureIdMap - isMultiFingerOn : "
            + isMultiFingerOn
            + " isFingerprintOn : "
            + isFingerprintOn);

    // We initialize the list in the first run and later only update its elements.
    boolean isFirstRun = actionToGesture.isEmpty();
    boolean swipesBeforeLift = SwipesBeforeLift.isOn(context);
    boolean androidGestureNavigation = AndroidGestureNavigation.isOn(context);
    loadedForAndroidGestureNavigation = androidGestureNavigation;
    Set<String> keys = new HashSet<>();
    // The settings that decide which gestures are loaded and what they run until changed.
    keys.add(GestureLayout.KEY);
    keys.add(GestureLayout.TWO_FINGER_SWIPES_KEY);
    keys.add(GestureProfiles.KEY);
    keys.add(GestureProfiles.ACTIVE_KEY);
    keys.add(context.getString(R.string.pref_swipes_before_lift_key));
    keys.add(context.getString(R.string.pref_android_gesture_navigation_key));
    keys.add(context.getString(R.string.pref_mirror_gestures_rtl_key));
    keys.add(context.getString(R.string.pref_diagnosis_mode_key));
    // With VoiceOver's or BlackBerry's gestures, two-finger swipes have the layout's commands only
    // where SandFly handles them: on the Gestures screen, or in a profile, app or rule.
    boolean skipTwoFingerSwipes =
        GestureLayout.isOtherScreenReader(prefs) && !TwoFingerSwipes.isOnAnywhere(prefs);
    if (GestureLayout.isOtherScreenReader(prefs) && !GestureLayout.handlesTwoFingerSwipes(prefs)) {
      keys.add(AppGestures.KEY);
      keys.add(ItemGestures.KEY);
    }

    HashMap<Integer, String> newFingerPrintGestureIdToActionKey = new HashMap<>();
    for (int index = 0; index < NUMBER_OF_GESTURE_SET; index++) {
      HashMap<Integer, String> gestureIdToActionKeyMap = new HashMap<>();
      HashMap<String, GestureCollector> actionToGestureMap = new HashMap<>();
      // Load TalkBack gestures.
      for (SandFlyGesture gesture : SandFlyGesture.values()) {
        // For some gestures, we have different behavior if the device is RTL. Skip the value of
        // non-RTL if it's RTL, and vice versa.
        if (skipGestureForRTL(gesture)) {
          continue;
        }

        // Skip multi-finger gestures when isMultiFingerOn = false.
        if (!isMultiFingerOn && gesture.gestureType == MULTI_FINGER) {
          // Android 11 still sends the one-finger double tap gestures while the Actions reading
          // control asks for them, so they need an action, but no gesture name or setting.
          if (FeatureSupport.doesServiceHandleDoubleTap()
              && (gesture == SandFlyGesture.ONE_FINGER_DOUBLE_TAP
                  || gesture == SandFlyGesture.ONE_FINGER_DOUBLE_TAP_AND_HOLD)) {
            String baseKey = context.getString(gesture.keyId);
            String keyId = getPrefKeyWithGestureSet(GestureLayout.key(prefs, baseKey), index);
            keys.add(keyId);
            gestureIdToActionKeyMap.put(
                gesture.gestureId,
                prefs.getString(
                    keyId,
                    GestureLayout.defaultValue(
                        context, prefs, baseKey, context.getString(gesture.defaultActionId))));
          }
          continue;
        }

        // With VoiceOver's or BlackBerry's gestures, two-finger swipes that scroll in the app
        // everywhere run nothing here.
        if (isTwoFingerSwipe(gesture) && skipTwoFingerSwipes) {
          continue;
        }

        // Back-and-forth and angle gestures, also with two fingers, swipes in three directions and
        // two-stroke swipes with a back-and-forth or angle stroke are off while swipes run before
        // the finger lifts.
        if (swipesBeforeLift
            && (GestureConfiguration.isTwoDirectionSwipe(gesture.gestureId)
                || GestureConfiguration.isThreeDirectionSwipe(gesture.gestureId)
                || TwoStrokeSwipeIds.isTwoStrokeSwipeWithTurn(gesture.gestureId)
                || GestureConfiguration.isTwoFingerAngle(gesture.gestureId))) {
          continue;
        }

        // Skip fingerprint gestures when isFingerprintOn = false.
        if (!isFingerprintOn && gesture.gestureType == FINGERPRINT) {
          continue;
        }

        String baseKey = context.getString(gesture.keyId);
        // Edge and corner gestures are off while their touches pass through to Android's gesture
        // navigation.
        if (androidGestureNavigation && AndroidGestureNavigation.isEdgeOrCornerGesture(baseKey)) {
          continue;
        }
        String defaultAction =
            GestureLayout.defaultValue(
                context, prefs, baseKey, context.getString(gesture.defaultActionId));
        String keyId = getPrefKeyWithGestureSet(GestureLayout.key(prefs, baseKey), index);
        keys.add(keyId);
        String action = prefs.getString(keyId, defaultAction);
        // When diagnosis-mode is on, override a gesture to dump node-tree to logs.
        if ((gesture == SandFlyGesture.FOUR_FINGER_SINGLE_TAP)
            && PreferencesActivityUtils.isDiagnosisModeOn(prefs, context.getResources())) {
          action = context.getString(R.string.shortcut_value_print_node_tree);
        }

        GestureCollector gestureCollector;
        if (actionToGestureMap.containsKey(action)) {
          gestureCollector = actionToGestureMap.get(action);
        } else {
          gestureCollector = new GestureCollector();
        }

        // Check the action is default or customized action.
        if (TextUtils.equals(action, defaultAction)) {
          gestureCollector.addDefaultGesture(gesture);
        } else {
          gestureCollector.addCustomizedGesture(gesture);
        }

        actionToGestureMap.put(action, gestureCollector);

        // Load the mapping table of the gesture id to the action.
        if (gesture.gestureType == FINGERPRINT) {
          // Fingerprint gestures use another gesture id system.
          newFingerPrintGestureIdToActionKey.put(
              gesture.gestureId, prefs.getString(GestureLayout.key(prefs, baseKey), defaultAction));
        } else {
          gestureIdToActionKeyMap.put(gesture.gestureId, action);
        }
      }

      // Non-customizable shortcut for SPLIT_TYPE
      gestureIdToActionKeyMap.put(
          GESTURE_FAKED_SPLIT_TYPING, context.getString(R.string.shortcut_value_split_typing));
      // Don't need to keep unassigned action in the map.
      actionToGestureMap.remove(actionUnassigned);

      if (isFirstRun) {
        gestureIdToActionKey.add(gestureIdToActionKeyMap);
        actionToGesture.add(actionToGestureMap);
      } else {
        gestureIdToActionKey.set(index, gestureIdToActionKeyMap);
        actionToGesture.set(index, actionToGestureMap);
      }
    }
    fingerprintGestureIdToActionKey = newFingerPrintGestureIdToActionKey;
    loadedKeys = keys;
  }

  /**
   * Returns the preference keys of the gestures that Handle two-finger swipes in SandFly leaves
   * to the app while off: the two-finger swipes and the two-finger angle gestures.
   */
  public static java.util.Set<String> twoFingerSwipeKeys(Context context) {
    java.util.Set<String> keys = new java.util.HashSet<>();
    for (SandFlyGesture gesture : SandFlyGesture.values()) {
      // Fingerprint gesture IDs are numbered apart from the others.
      if (gesture.gestureType != FINGERPRINT
          && (isTwoFingerSwipe(gesture)
              || GestureConfiguration.isTwoFingerAngle(gesture.gestureId))) {
        keys.add(context.getString(gesture.keyId));
      }
    }
    return keys;
  }

  private static boolean isTwoFingerSwipe(SandFlyGesture gesture) {
    return gesture == SandFlyGesture.TWO_FINGER_SWIPE_UP
        || gesture == SandFlyGesture.TWO_FINGER_SWIPE_DOWN
        || gesture == SandFlyGesture.TWO_FINGER_SWIPE_LEFT
        || gesture == SandFlyGesture.TWO_FINGER_SWIPE_RIGHT;
  }

  private boolean skipGestureForRTL(SandFlyGesture gesture) {
    if (gesture.rtlType == RTL_UNRELATED) {
      return false;
    }

    if (GestureMirroring.isOn(context)) {
      // Skip LTR gestures.
      if (gesture.rtlType == LTR_GESTURE) {
        return true;
      }
    } else {
      // Skip RTL gestures.
      if (gesture.rtlType == RTL_GESTURE) {
        return true;
      }
    }

    return false;
  }

  public void dump(Logger dumpLogger) {
    dumpLogger.log("Gesture mapping");
    for (Map.Entry<Integer, String> entry : gestureIdToActionKey.get(0).entrySet()) {
      dumpLogger.log(
          "Gesture = %s, action = %s", getGestureString(context, entry.getKey()), entry.getValue());
    }
    dumpLogger.log("");
  }

  /** Returns the corresponding action resource Id of action key. */
  public static String getActionString(Context context, String actionKeyString) {
    for (SandFlyAction action : SandFlyAction.values()) {
      if (action.actionKeyResId != -1
          && TextUtils.equals(context.getString(action.actionKeyResId), actionKeyString)) {
        return context.getString(action.actionNameResId);
      }
    }
    @Nullable String navigationLabel = NavigationGestureActions.label(context, actionKeyString);
    if (navigationLabel != null) {
      return navigationLabel;
    }
    @Nullable String openAppLabel = OpenAppActions.label(context, actionKeyString);
    if (openAppLabel != null) {
      return openAppLabel;
    }
    @Nullable
    String shortcutLabel = AccessibilityShortcutActions.label(context, actionKeyString);
    if (shortcutLabel != null) {
      return shortcutLabel;
    }
    @Nullable String commandLabel = Commands.label(context, actionKeyString);
    if (commandLabel != null) {
      return commandLabel;
    }
    return context.getString(R.string.shortcut_unassigned);
  }

  /** Returns if the device supports multiple gesture set. */
  public static boolean isGestureSetEnabled(
      Context context, SharedPreferences prefs, int resKeyId, int defaultValue) {
    return FeatureSupport.supportMultipleGestureSet()
        && FeatureFlagReader.useMultipleGestureSet(context)
        && SharedPreferencesUtils.getBooleanPref(
            prefs, context.getResources(), resKeyId, defaultValue);
  }

  /** Returns derived preference key which is affixed with gesture set. */
  public static String getPrefKeyWithGestureSet(String key, int gestureSet) {
    if (gestureSet < 0 || gestureSet >= NUMBER_OF_GESTURE_SET) {
      gestureSet = 0;
    }
    String derivedKey = key;
    int splitIndex = key.indexOf("-");
    if (gestureSet == 0) {
      if (splitIndex != -1) {
        derivedKey = key.substring(0, splitIndex);
      }
    } else {
      if (splitIndex == -1) {
        derivedKey = key + "-" + gestureSet;
      } else {
        derivedKey = key.substring(0, splitIndex + 1) + gestureSet;
      }
    }
    return derivedKey;
  }

  /**
   * Returns the key of the setting that assigns a command to the gesture {@code gestureId}, without
   * gesture layout or gesture set, or null when no setting does. {@code fingerprint} says the ID is
   * a fingerprint gesture's, which are numbered apart from the others.
   */
  @Nullable
  public static String getGestureBaseKey(Context context, int gestureId, boolean fingerprint) {
    boolean rtl = GestureMirroring.isOn(context);
    for (SandFlyGesture gesture : SandFlyGesture.values()) {
      if (gesture.gestureId != gestureId || (gesture.gestureType == FINGERPRINT) != fingerprint) {
        continue;
      }
      if ((rtl && gesture.rtlType == LTR_GESTURE) || (!rtl && gesture.rtlType == RTL_GESTURE)) {
        continue;
      }
      return context.getString(gesture.keyId);
    }
    return null;
  }

  /** Returns the corresponding TalkBack action null when undefined. */
  @Nullable
  public SandFlyAction getActionEvent(String actionKeyString) {
    for (SandFlyAction action : SandFlyAction.values()) {
      if (action.actionKeyResId != -1
          && TextUtils.equals(context.getString(action.actionKeyResId), actionKeyString)) {
        return action;
      }
    }
    return null;
  }

  /** Returns the corresponding gesture string of gesture id. */
  @Nullable
  @SuppressLint("NullTernary") // existing logic
  /** The titles of the hold gestures in a half or quarter, in the order of their IDs. */
  private static final int[] HOLD_ZONE_TITLES = {
    R.string.title_pref_shortcut_hold_top_half_1finger_1tap,
    R.string.title_pref_shortcut_hold_top_half_1finger_2tap,
    R.string.title_pref_shortcut_hold_top_half_1finger_3tap,
    R.string.title_pref_shortcut_hold_top_half_1finger_swipe_up,
    R.string.title_pref_shortcut_hold_top_half_1finger_swipe_down,
    R.string.title_pref_shortcut_hold_top_half_1finger_swipe_left,
    R.string.title_pref_shortcut_hold_top_half_1finger_swipe_right,
    R.string.title_pref_shortcut_hold_top_half_1finger_swipe_up_and_down,
    R.string.title_pref_shortcut_hold_top_half_1finger_swipe_down_and_up,
    R.string.title_pref_shortcut_hold_top_half_1finger_swipe_left_and_right,
    R.string.title_pref_shortcut_hold_top_half_1finger_swipe_right_and_left,
    R.string.title_pref_shortcut_hold_top_half_1finger_swipe_up_and_left,
    R.string.title_pref_shortcut_hold_top_half_1finger_swipe_up_and_right,
    R.string.title_pref_shortcut_hold_top_half_1finger_swipe_down_and_left,
    R.string.title_pref_shortcut_hold_top_half_1finger_swipe_down_and_right,
    R.string.title_pref_shortcut_hold_top_half_1finger_swipe_left_and_up,
    R.string.title_pref_shortcut_hold_top_half_1finger_swipe_left_and_down,
    R.string.title_pref_shortcut_hold_top_half_1finger_swipe_right_and_up,
    R.string.title_pref_shortcut_hold_top_half_1finger_swipe_right_and_down,
    R.string.title_pref_shortcut_hold_top_half_2finger_1tap,
    R.string.title_pref_shortcut_hold_top_half_2finger_2tap,
    R.string.title_pref_shortcut_hold_top_half_2finger_3tap,
    R.string.title_pref_shortcut_hold_top_half_2finger_swipe_up,
    R.string.title_pref_shortcut_hold_top_half_2finger_swipe_down,
    R.string.title_pref_shortcut_hold_top_half_2finger_swipe_left,
    R.string.title_pref_shortcut_hold_top_half_2finger_swipe_right,
    R.string.title_pref_shortcut_hold_top_half_2finger_swipe_up_and_down,
    R.string.title_pref_shortcut_hold_top_half_2finger_swipe_down_and_up,
    R.string.title_pref_shortcut_hold_top_half_2finger_swipe_left_and_right,
    R.string.title_pref_shortcut_hold_top_half_2finger_swipe_right_and_left,
    R.string.title_pref_shortcut_hold_top_half_2finger_swipe_up_and_left,
    R.string.title_pref_shortcut_hold_top_half_2finger_swipe_up_and_right,
    R.string.title_pref_shortcut_hold_top_half_2finger_swipe_down_and_left,
    R.string.title_pref_shortcut_hold_top_half_2finger_swipe_down_and_right,
    R.string.title_pref_shortcut_hold_top_half_2finger_swipe_left_and_up,
    R.string.title_pref_shortcut_hold_top_half_2finger_swipe_left_and_down,
    R.string.title_pref_shortcut_hold_top_half_2finger_swipe_right_and_up,
    R.string.title_pref_shortcut_hold_top_half_2finger_swipe_right_and_down,
    R.string.title_pref_shortcut_hold_top_half_3finger_1tap,
    R.string.title_pref_shortcut_hold_top_half_3finger_2tap,
    R.string.title_pref_shortcut_hold_top_half_3finger_3tap,
    R.string.title_pref_shortcut_hold_top_half_3finger_swipe_up,
    R.string.title_pref_shortcut_hold_top_half_3finger_swipe_down,
    R.string.title_pref_shortcut_hold_top_half_3finger_swipe_left,
    R.string.title_pref_shortcut_hold_top_half_3finger_swipe_right,
    R.string.title_pref_shortcut_hold_top_half_3finger_swipe_up_and_down,
    R.string.title_pref_shortcut_hold_top_half_3finger_swipe_down_and_up,
    R.string.title_pref_shortcut_hold_top_half_3finger_swipe_left_and_right,
    R.string.title_pref_shortcut_hold_top_half_3finger_swipe_right_and_left,
    R.string.title_pref_shortcut_hold_top_half_3finger_swipe_up_and_left,
    R.string.title_pref_shortcut_hold_top_half_3finger_swipe_up_and_right,
    R.string.title_pref_shortcut_hold_top_half_3finger_swipe_down_and_left,
    R.string.title_pref_shortcut_hold_top_half_3finger_swipe_down_and_right,
    R.string.title_pref_shortcut_hold_top_half_3finger_swipe_left_and_up,
    R.string.title_pref_shortcut_hold_top_half_3finger_swipe_left_and_down,
    R.string.title_pref_shortcut_hold_top_half_3finger_swipe_right_and_up,
    R.string.title_pref_shortcut_hold_top_half_3finger_swipe_right_and_down,
    R.string.title_pref_shortcut_hold_top_half_edge_top_down,
    R.string.title_pref_shortcut_hold_top_half_edge_bottom_up,
    R.string.title_pref_shortcut_hold_top_half_edge_left_right,
    R.string.title_pref_shortcut_hold_top_half_edge_right_left,
    R.string.title_pref_shortcut_hold_top_half_edge_along_left_up,
    R.string.title_pref_shortcut_hold_top_half_edge_along_left_down,
    R.string.title_pref_shortcut_hold_top_half_edge_along_right_up,
    R.string.title_pref_shortcut_hold_top_half_edge_along_right_down,
    R.string.title_pref_shortcut_hold_top_half_edge_along_top_left,
    R.string.title_pref_shortcut_hold_top_half_edge_along_top_right,
    R.string.title_pref_shortcut_hold_top_half_edge_along_bottom_left,
    R.string.title_pref_shortcut_hold_top_half_edge_along_bottom_right,
    R.string.title_pref_shortcut_hold_top_half_corner_top_left_tap,
    R.string.title_pref_shortcut_hold_top_half_corner_top_left_double_tap,
    R.string.title_pref_shortcut_hold_top_half_corner_top_left_triple_tap,
    R.string.title_pref_shortcut_hold_top_half_corner_top_right_tap,
    R.string.title_pref_shortcut_hold_top_half_corner_top_right_double_tap,
    R.string.title_pref_shortcut_hold_top_half_corner_top_right_triple_tap,
    R.string.title_pref_shortcut_hold_top_half_corner_bottom_left_tap,
    R.string.title_pref_shortcut_hold_top_half_corner_bottom_left_double_tap,
    R.string.title_pref_shortcut_hold_top_half_corner_bottom_left_triple_tap,
    R.string.title_pref_shortcut_hold_top_half_corner_bottom_right_tap,
    R.string.title_pref_shortcut_hold_top_half_corner_bottom_right_double_tap,
    R.string.title_pref_shortcut_hold_top_half_corner_bottom_right_triple_tap,
    R.string.title_pref_shortcut_hold_top_half_2finger_rotate_clockwise,
    R.string.title_pref_shortcut_hold_top_half_2finger_rotate_counterclockwise,
    R.string.title_pref_shortcut_hold_bottom_half_1finger_1tap,
    R.string.title_pref_shortcut_hold_bottom_half_1finger_2tap,
    R.string.title_pref_shortcut_hold_bottom_half_1finger_3tap,
    R.string.title_pref_shortcut_hold_bottom_half_1finger_swipe_up,
    R.string.title_pref_shortcut_hold_bottom_half_1finger_swipe_down,
    R.string.title_pref_shortcut_hold_bottom_half_1finger_swipe_left,
    R.string.title_pref_shortcut_hold_bottom_half_1finger_swipe_right,
    R.string.title_pref_shortcut_hold_bottom_half_1finger_swipe_up_and_down,
    R.string.title_pref_shortcut_hold_bottom_half_1finger_swipe_down_and_up,
    R.string.title_pref_shortcut_hold_bottom_half_1finger_swipe_left_and_right,
    R.string.title_pref_shortcut_hold_bottom_half_1finger_swipe_right_and_left,
    R.string.title_pref_shortcut_hold_bottom_half_1finger_swipe_up_and_left,
    R.string.title_pref_shortcut_hold_bottom_half_1finger_swipe_up_and_right,
    R.string.title_pref_shortcut_hold_bottom_half_1finger_swipe_down_and_left,
    R.string.title_pref_shortcut_hold_bottom_half_1finger_swipe_down_and_right,
    R.string.title_pref_shortcut_hold_bottom_half_1finger_swipe_left_and_up,
    R.string.title_pref_shortcut_hold_bottom_half_1finger_swipe_left_and_down,
    R.string.title_pref_shortcut_hold_bottom_half_1finger_swipe_right_and_up,
    R.string.title_pref_shortcut_hold_bottom_half_1finger_swipe_right_and_down,
    R.string.title_pref_shortcut_hold_bottom_half_2finger_1tap,
    R.string.title_pref_shortcut_hold_bottom_half_2finger_2tap,
    R.string.title_pref_shortcut_hold_bottom_half_2finger_3tap,
    R.string.title_pref_shortcut_hold_bottom_half_2finger_swipe_up,
    R.string.title_pref_shortcut_hold_bottom_half_2finger_swipe_down,
    R.string.title_pref_shortcut_hold_bottom_half_2finger_swipe_left,
    R.string.title_pref_shortcut_hold_bottom_half_2finger_swipe_right,
    R.string.title_pref_shortcut_hold_bottom_half_2finger_swipe_up_and_down,
    R.string.title_pref_shortcut_hold_bottom_half_2finger_swipe_down_and_up,
    R.string.title_pref_shortcut_hold_bottom_half_2finger_swipe_left_and_right,
    R.string.title_pref_shortcut_hold_bottom_half_2finger_swipe_right_and_left,
    R.string.title_pref_shortcut_hold_bottom_half_2finger_swipe_up_and_left,
    R.string.title_pref_shortcut_hold_bottom_half_2finger_swipe_up_and_right,
    R.string.title_pref_shortcut_hold_bottom_half_2finger_swipe_down_and_left,
    R.string.title_pref_shortcut_hold_bottom_half_2finger_swipe_down_and_right,
    R.string.title_pref_shortcut_hold_bottom_half_2finger_swipe_left_and_up,
    R.string.title_pref_shortcut_hold_bottom_half_2finger_swipe_left_and_down,
    R.string.title_pref_shortcut_hold_bottom_half_2finger_swipe_right_and_up,
    R.string.title_pref_shortcut_hold_bottom_half_2finger_swipe_right_and_down,
    R.string.title_pref_shortcut_hold_bottom_half_3finger_1tap,
    R.string.title_pref_shortcut_hold_bottom_half_3finger_2tap,
    R.string.title_pref_shortcut_hold_bottom_half_3finger_3tap,
    R.string.title_pref_shortcut_hold_bottom_half_3finger_swipe_up,
    R.string.title_pref_shortcut_hold_bottom_half_3finger_swipe_down,
    R.string.title_pref_shortcut_hold_bottom_half_3finger_swipe_left,
    R.string.title_pref_shortcut_hold_bottom_half_3finger_swipe_right,
    R.string.title_pref_shortcut_hold_bottom_half_3finger_swipe_up_and_down,
    R.string.title_pref_shortcut_hold_bottom_half_3finger_swipe_down_and_up,
    R.string.title_pref_shortcut_hold_bottom_half_3finger_swipe_left_and_right,
    R.string.title_pref_shortcut_hold_bottom_half_3finger_swipe_right_and_left,
    R.string.title_pref_shortcut_hold_bottom_half_3finger_swipe_up_and_left,
    R.string.title_pref_shortcut_hold_bottom_half_3finger_swipe_up_and_right,
    R.string.title_pref_shortcut_hold_bottom_half_3finger_swipe_down_and_left,
    R.string.title_pref_shortcut_hold_bottom_half_3finger_swipe_down_and_right,
    R.string.title_pref_shortcut_hold_bottom_half_3finger_swipe_left_and_up,
    R.string.title_pref_shortcut_hold_bottom_half_3finger_swipe_left_and_down,
    R.string.title_pref_shortcut_hold_bottom_half_3finger_swipe_right_and_up,
    R.string.title_pref_shortcut_hold_bottom_half_3finger_swipe_right_and_down,
    R.string.title_pref_shortcut_hold_bottom_half_edge_top_down,
    R.string.title_pref_shortcut_hold_bottom_half_edge_bottom_up,
    R.string.title_pref_shortcut_hold_bottom_half_edge_left_right,
    R.string.title_pref_shortcut_hold_bottom_half_edge_right_left,
    R.string.title_pref_shortcut_hold_bottom_half_edge_along_left_up,
    R.string.title_pref_shortcut_hold_bottom_half_edge_along_left_down,
    R.string.title_pref_shortcut_hold_bottom_half_edge_along_right_up,
    R.string.title_pref_shortcut_hold_bottom_half_edge_along_right_down,
    R.string.title_pref_shortcut_hold_bottom_half_edge_along_top_left,
    R.string.title_pref_shortcut_hold_bottom_half_edge_along_top_right,
    R.string.title_pref_shortcut_hold_bottom_half_edge_along_bottom_left,
    R.string.title_pref_shortcut_hold_bottom_half_edge_along_bottom_right,
    R.string.title_pref_shortcut_hold_bottom_half_corner_top_left_tap,
    R.string.title_pref_shortcut_hold_bottom_half_corner_top_left_double_tap,
    R.string.title_pref_shortcut_hold_bottom_half_corner_top_left_triple_tap,
    R.string.title_pref_shortcut_hold_bottom_half_corner_top_right_tap,
    R.string.title_pref_shortcut_hold_bottom_half_corner_top_right_double_tap,
    R.string.title_pref_shortcut_hold_bottom_half_corner_top_right_triple_tap,
    R.string.title_pref_shortcut_hold_bottom_half_corner_bottom_left_tap,
    R.string.title_pref_shortcut_hold_bottom_half_corner_bottom_left_double_tap,
    R.string.title_pref_shortcut_hold_bottom_half_corner_bottom_left_triple_tap,
    R.string.title_pref_shortcut_hold_bottom_half_corner_bottom_right_tap,
    R.string.title_pref_shortcut_hold_bottom_half_corner_bottom_right_double_tap,
    R.string.title_pref_shortcut_hold_bottom_half_corner_bottom_right_triple_tap,
    R.string.title_pref_shortcut_hold_bottom_half_2finger_rotate_clockwise,
    R.string.title_pref_shortcut_hold_bottom_half_2finger_rotate_counterclockwise,
    R.string.title_pref_shortcut_hold_left_half_1finger_1tap,
    R.string.title_pref_shortcut_hold_left_half_1finger_2tap,
    R.string.title_pref_shortcut_hold_left_half_1finger_3tap,
    R.string.title_pref_shortcut_hold_left_half_1finger_swipe_up,
    R.string.title_pref_shortcut_hold_left_half_1finger_swipe_down,
    R.string.title_pref_shortcut_hold_left_half_1finger_swipe_left,
    R.string.title_pref_shortcut_hold_left_half_1finger_swipe_right,
    R.string.title_pref_shortcut_hold_left_half_1finger_swipe_up_and_down,
    R.string.title_pref_shortcut_hold_left_half_1finger_swipe_down_and_up,
    R.string.title_pref_shortcut_hold_left_half_1finger_swipe_left_and_right,
    R.string.title_pref_shortcut_hold_left_half_1finger_swipe_right_and_left,
    R.string.title_pref_shortcut_hold_left_half_1finger_swipe_up_and_left,
    R.string.title_pref_shortcut_hold_left_half_1finger_swipe_up_and_right,
    R.string.title_pref_shortcut_hold_left_half_1finger_swipe_down_and_left,
    R.string.title_pref_shortcut_hold_left_half_1finger_swipe_down_and_right,
    R.string.title_pref_shortcut_hold_left_half_1finger_swipe_left_and_up,
    R.string.title_pref_shortcut_hold_left_half_1finger_swipe_left_and_down,
    R.string.title_pref_shortcut_hold_left_half_1finger_swipe_right_and_up,
    R.string.title_pref_shortcut_hold_left_half_1finger_swipe_right_and_down,
    R.string.title_pref_shortcut_hold_left_half_2finger_1tap,
    R.string.title_pref_shortcut_hold_left_half_2finger_2tap,
    R.string.title_pref_shortcut_hold_left_half_2finger_3tap,
    R.string.title_pref_shortcut_hold_left_half_2finger_swipe_up,
    R.string.title_pref_shortcut_hold_left_half_2finger_swipe_down,
    R.string.title_pref_shortcut_hold_left_half_2finger_swipe_left,
    R.string.title_pref_shortcut_hold_left_half_2finger_swipe_right,
    R.string.title_pref_shortcut_hold_left_half_2finger_swipe_up_and_down,
    R.string.title_pref_shortcut_hold_left_half_2finger_swipe_down_and_up,
    R.string.title_pref_shortcut_hold_left_half_2finger_swipe_left_and_right,
    R.string.title_pref_shortcut_hold_left_half_2finger_swipe_right_and_left,
    R.string.title_pref_shortcut_hold_left_half_2finger_swipe_up_and_left,
    R.string.title_pref_shortcut_hold_left_half_2finger_swipe_up_and_right,
    R.string.title_pref_shortcut_hold_left_half_2finger_swipe_down_and_left,
    R.string.title_pref_shortcut_hold_left_half_2finger_swipe_down_and_right,
    R.string.title_pref_shortcut_hold_left_half_2finger_swipe_left_and_up,
    R.string.title_pref_shortcut_hold_left_half_2finger_swipe_left_and_down,
    R.string.title_pref_shortcut_hold_left_half_2finger_swipe_right_and_up,
    R.string.title_pref_shortcut_hold_left_half_2finger_swipe_right_and_down,
    R.string.title_pref_shortcut_hold_left_half_3finger_1tap,
    R.string.title_pref_shortcut_hold_left_half_3finger_2tap,
    R.string.title_pref_shortcut_hold_left_half_3finger_3tap,
    R.string.title_pref_shortcut_hold_left_half_3finger_swipe_up,
    R.string.title_pref_shortcut_hold_left_half_3finger_swipe_down,
    R.string.title_pref_shortcut_hold_left_half_3finger_swipe_left,
    R.string.title_pref_shortcut_hold_left_half_3finger_swipe_right,
    R.string.title_pref_shortcut_hold_left_half_3finger_swipe_up_and_down,
    R.string.title_pref_shortcut_hold_left_half_3finger_swipe_down_and_up,
    R.string.title_pref_shortcut_hold_left_half_3finger_swipe_left_and_right,
    R.string.title_pref_shortcut_hold_left_half_3finger_swipe_right_and_left,
    R.string.title_pref_shortcut_hold_left_half_3finger_swipe_up_and_left,
    R.string.title_pref_shortcut_hold_left_half_3finger_swipe_up_and_right,
    R.string.title_pref_shortcut_hold_left_half_3finger_swipe_down_and_left,
    R.string.title_pref_shortcut_hold_left_half_3finger_swipe_down_and_right,
    R.string.title_pref_shortcut_hold_left_half_3finger_swipe_left_and_up,
    R.string.title_pref_shortcut_hold_left_half_3finger_swipe_left_and_down,
    R.string.title_pref_shortcut_hold_left_half_3finger_swipe_right_and_up,
    R.string.title_pref_shortcut_hold_left_half_3finger_swipe_right_and_down,
    R.string.title_pref_shortcut_hold_left_half_edge_top_down,
    R.string.title_pref_shortcut_hold_left_half_edge_bottom_up,
    R.string.title_pref_shortcut_hold_left_half_edge_left_right,
    R.string.title_pref_shortcut_hold_left_half_edge_right_left,
    R.string.title_pref_shortcut_hold_left_half_edge_along_left_up,
    R.string.title_pref_shortcut_hold_left_half_edge_along_left_down,
    R.string.title_pref_shortcut_hold_left_half_edge_along_right_up,
    R.string.title_pref_shortcut_hold_left_half_edge_along_right_down,
    R.string.title_pref_shortcut_hold_left_half_edge_along_top_left,
    R.string.title_pref_shortcut_hold_left_half_edge_along_top_right,
    R.string.title_pref_shortcut_hold_left_half_edge_along_bottom_left,
    R.string.title_pref_shortcut_hold_left_half_edge_along_bottom_right,
    R.string.title_pref_shortcut_hold_left_half_corner_top_left_tap,
    R.string.title_pref_shortcut_hold_left_half_corner_top_left_double_tap,
    R.string.title_pref_shortcut_hold_left_half_corner_top_left_triple_tap,
    R.string.title_pref_shortcut_hold_left_half_corner_top_right_tap,
    R.string.title_pref_shortcut_hold_left_half_corner_top_right_double_tap,
    R.string.title_pref_shortcut_hold_left_half_corner_top_right_triple_tap,
    R.string.title_pref_shortcut_hold_left_half_corner_bottom_left_tap,
    R.string.title_pref_shortcut_hold_left_half_corner_bottom_left_double_tap,
    R.string.title_pref_shortcut_hold_left_half_corner_bottom_left_triple_tap,
    R.string.title_pref_shortcut_hold_left_half_corner_bottom_right_tap,
    R.string.title_pref_shortcut_hold_left_half_corner_bottom_right_double_tap,
    R.string.title_pref_shortcut_hold_left_half_corner_bottom_right_triple_tap,
    R.string.title_pref_shortcut_hold_left_half_2finger_rotate_clockwise,
    R.string.title_pref_shortcut_hold_left_half_2finger_rotate_counterclockwise,
    R.string.title_pref_shortcut_hold_right_half_1finger_1tap,
    R.string.title_pref_shortcut_hold_right_half_1finger_2tap,
    R.string.title_pref_shortcut_hold_right_half_1finger_3tap,
    R.string.title_pref_shortcut_hold_right_half_1finger_swipe_up,
    R.string.title_pref_shortcut_hold_right_half_1finger_swipe_down,
    R.string.title_pref_shortcut_hold_right_half_1finger_swipe_left,
    R.string.title_pref_shortcut_hold_right_half_1finger_swipe_right,
    R.string.title_pref_shortcut_hold_right_half_1finger_swipe_up_and_down,
    R.string.title_pref_shortcut_hold_right_half_1finger_swipe_down_and_up,
    R.string.title_pref_shortcut_hold_right_half_1finger_swipe_left_and_right,
    R.string.title_pref_shortcut_hold_right_half_1finger_swipe_right_and_left,
    R.string.title_pref_shortcut_hold_right_half_1finger_swipe_up_and_left,
    R.string.title_pref_shortcut_hold_right_half_1finger_swipe_up_and_right,
    R.string.title_pref_shortcut_hold_right_half_1finger_swipe_down_and_left,
    R.string.title_pref_shortcut_hold_right_half_1finger_swipe_down_and_right,
    R.string.title_pref_shortcut_hold_right_half_1finger_swipe_left_and_up,
    R.string.title_pref_shortcut_hold_right_half_1finger_swipe_left_and_down,
    R.string.title_pref_shortcut_hold_right_half_1finger_swipe_right_and_up,
    R.string.title_pref_shortcut_hold_right_half_1finger_swipe_right_and_down,
    R.string.title_pref_shortcut_hold_right_half_2finger_1tap,
    R.string.title_pref_shortcut_hold_right_half_2finger_2tap,
    R.string.title_pref_shortcut_hold_right_half_2finger_3tap,
    R.string.title_pref_shortcut_hold_right_half_2finger_swipe_up,
    R.string.title_pref_shortcut_hold_right_half_2finger_swipe_down,
    R.string.title_pref_shortcut_hold_right_half_2finger_swipe_left,
    R.string.title_pref_shortcut_hold_right_half_2finger_swipe_right,
    R.string.title_pref_shortcut_hold_right_half_2finger_swipe_up_and_down,
    R.string.title_pref_shortcut_hold_right_half_2finger_swipe_down_and_up,
    R.string.title_pref_shortcut_hold_right_half_2finger_swipe_left_and_right,
    R.string.title_pref_shortcut_hold_right_half_2finger_swipe_right_and_left,
    R.string.title_pref_shortcut_hold_right_half_2finger_swipe_up_and_left,
    R.string.title_pref_shortcut_hold_right_half_2finger_swipe_up_and_right,
    R.string.title_pref_shortcut_hold_right_half_2finger_swipe_down_and_left,
    R.string.title_pref_shortcut_hold_right_half_2finger_swipe_down_and_right,
    R.string.title_pref_shortcut_hold_right_half_2finger_swipe_left_and_up,
    R.string.title_pref_shortcut_hold_right_half_2finger_swipe_left_and_down,
    R.string.title_pref_shortcut_hold_right_half_2finger_swipe_right_and_up,
    R.string.title_pref_shortcut_hold_right_half_2finger_swipe_right_and_down,
    R.string.title_pref_shortcut_hold_right_half_3finger_1tap,
    R.string.title_pref_shortcut_hold_right_half_3finger_2tap,
    R.string.title_pref_shortcut_hold_right_half_3finger_3tap,
    R.string.title_pref_shortcut_hold_right_half_3finger_swipe_up,
    R.string.title_pref_shortcut_hold_right_half_3finger_swipe_down,
    R.string.title_pref_shortcut_hold_right_half_3finger_swipe_left,
    R.string.title_pref_shortcut_hold_right_half_3finger_swipe_right,
    R.string.title_pref_shortcut_hold_right_half_3finger_swipe_up_and_down,
    R.string.title_pref_shortcut_hold_right_half_3finger_swipe_down_and_up,
    R.string.title_pref_shortcut_hold_right_half_3finger_swipe_left_and_right,
    R.string.title_pref_shortcut_hold_right_half_3finger_swipe_right_and_left,
    R.string.title_pref_shortcut_hold_right_half_3finger_swipe_up_and_left,
    R.string.title_pref_shortcut_hold_right_half_3finger_swipe_up_and_right,
    R.string.title_pref_shortcut_hold_right_half_3finger_swipe_down_and_left,
    R.string.title_pref_shortcut_hold_right_half_3finger_swipe_down_and_right,
    R.string.title_pref_shortcut_hold_right_half_3finger_swipe_left_and_up,
    R.string.title_pref_shortcut_hold_right_half_3finger_swipe_left_and_down,
    R.string.title_pref_shortcut_hold_right_half_3finger_swipe_right_and_up,
    R.string.title_pref_shortcut_hold_right_half_3finger_swipe_right_and_down,
    R.string.title_pref_shortcut_hold_right_half_edge_top_down,
    R.string.title_pref_shortcut_hold_right_half_edge_bottom_up,
    R.string.title_pref_shortcut_hold_right_half_edge_left_right,
    R.string.title_pref_shortcut_hold_right_half_edge_right_left,
    R.string.title_pref_shortcut_hold_right_half_edge_along_left_up,
    R.string.title_pref_shortcut_hold_right_half_edge_along_left_down,
    R.string.title_pref_shortcut_hold_right_half_edge_along_right_up,
    R.string.title_pref_shortcut_hold_right_half_edge_along_right_down,
    R.string.title_pref_shortcut_hold_right_half_edge_along_top_left,
    R.string.title_pref_shortcut_hold_right_half_edge_along_top_right,
    R.string.title_pref_shortcut_hold_right_half_edge_along_bottom_left,
    R.string.title_pref_shortcut_hold_right_half_edge_along_bottom_right,
    R.string.title_pref_shortcut_hold_right_half_corner_top_left_tap,
    R.string.title_pref_shortcut_hold_right_half_corner_top_left_double_tap,
    R.string.title_pref_shortcut_hold_right_half_corner_top_left_triple_tap,
    R.string.title_pref_shortcut_hold_right_half_corner_top_right_tap,
    R.string.title_pref_shortcut_hold_right_half_corner_top_right_double_tap,
    R.string.title_pref_shortcut_hold_right_half_corner_top_right_triple_tap,
    R.string.title_pref_shortcut_hold_right_half_corner_bottom_left_tap,
    R.string.title_pref_shortcut_hold_right_half_corner_bottom_left_double_tap,
    R.string.title_pref_shortcut_hold_right_half_corner_bottom_left_triple_tap,
    R.string.title_pref_shortcut_hold_right_half_corner_bottom_right_tap,
    R.string.title_pref_shortcut_hold_right_half_corner_bottom_right_double_tap,
    R.string.title_pref_shortcut_hold_right_half_corner_bottom_right_triple_tap,
    R.string.title_pref_shortcut_hold_right_half_2finger_rotate_clockwise,
    R.string.title_pref_shortcut_hold_right_half_2finger_rotate_counterclockwise,
    R.string.title_pref_shortcut_hold_top_left_quarter_1finger_1tap,
    R.string.title_pref_shortcut_hold_top_left_quarter_1finger_2tap,
    R.string.title_pref_shortcut_hold_top_left_quarter_1finger_3tap,
    R.string.title_pref_shortcut_hold_top_left_quarter_1finger_swipe_up,
    R.string.title_pref_shortcut_hold_top_left_quarter_1finger_swipe_down,
    R.string.title_pref_shortcut_hold_top_left_quarter_1finger_swipe_left,
    R.string.title_pref_shortcut_hold_top_left_quarter_1finger_swipe_right,
    R.string.title_pref_shortcut_hold_top_left_quarter_1finger_swipe_up_and_down,
    R.string.title_pref_shortcut_hold_top_left_quarter_1finger_swipe_down_and_up,
    R.string.title_pref_shortcut_hold_top_left_quarter_1finger_swipe_left_and_right,
    R.string.title_pref_shortcut_hold_top_left_quarter_1finger_swipe_right_and_left,
    R.string.title_pref_shortcut_hold_top_left_quarter_1finger_swipe_up_and_left,
    R.string.title_pref_shortcut_hold_top_left_quarter_1finger_swipe_up_and_right,
    R.string.title_pref_shortcut_hold_top_left_quarter_1finger_swipe_down_and_left,
    R.string.title_pref_shortcut_hold_top_left_quarter_1finger_swipe_down_and_right,
    R.string.title_pref_shortcut_hold_top_left_quarter_1finger_swipe_left_and_up,
    R.string.title_pref_shortcut_hold_top_left_quarter_1finger_swipe_left_and_down,
    R.string.title_pref_shortcut_hold_top_left_quarter_1finger_swipe_right_and_up,
    R.string.title_pref_shortcut_hold_top_left_quarter_1finger_swipe_right_and_down,
    R.string.title_pref_shortcut_hold_top_left_quarter_2finger_1tap,
    R.string.title_pref_shortcut_hold_top_left_quarter_2finger_2tap,
    R.string.title_pref_shortcut_hold_top_left_quarter_2finger_3tap,
    R.string.title_pref_shortcut_hold_top_left_quarter_2finger_swipe_up,
    R.string.title_pref_shortcut_hold_top_left_quarter_2finger_swipe_down,
    R.string.title_pref_shortcut_hold_top_left_quarter_2finger_swipe_left,
    R.string.title_pref_shortcut_hold_top_left_quarter_2finger_swipe_right,
    R.string.title_pref_shortcut_hold_top_left_quarter_2finger_swipe_up_and_down,
    R.string.title_pref_shortcut_hold_top_left_quarter_2finger_swipe_down_and_up,
    R.string.title_pref_shortcut_hold_top_left_quarter_2finger_swipe_left_and_right,
    R.string.title_pref_shortcut_hold_top_left_quarter_2finger_swipe_right_and_left,
    R.string.title_pref_shortcut_hold_top_left_quarter_2finger_swipe_up_and_left,
    R.string.title_pref_shortcut_hold_top_left_quarter_2finger_swipe_up_and_right,
    R.string.title_pref_shortcut_hold_top_left_quarter_2finger_swipe_down_and_left,
    R.string.title_pref_shortcut_hold_top_left_quarter_2finger_swipe_down_and_right,
    R.string.title_pref_shortcut_hold_top_left_quarter_2finger_swipe_left_and_up,
    R.string.title_pref_shortcut_hold_top_left_quarter_2finger_swipe_left_and_down,
    R.string.title_pref_shortcut_hold_top_left_quarter_2finger_swipe_right_and_up,
    R.string.title_pref_shortcut_hold_top_left_quarter_2finger_swipe_right_and_down,
    R.string.title_pref_shortcut_hold_top_left_quarter_3finger_1tap,
    R.string.title_pref_shortcut_hold_top_left_quarter_3finger_2tap,
    R.string.title_pref_shortcut_hold_top_left_quarter_3finger_3tap,
    R.string.title_pref_shortcut_hold_top_left_quarter_3finger_swipe_up,
    R.string.title_pref_shortcut_hold_top_left_quarter_3finger_swipe_down,
    R.string.title_pref_shortcut_hold_top_left_quarter_3finger_swipe_left,
    R.string.title_pref_shortcut_hold_top_left_quarter_3finger_swipe_right,
    R.string.title_pref_shortcut_hold_top_left_quarter_3finger_swipe_up_and_down,
    R.string.title_pref_shortcut_hold_top_left_quarter_3finger_swipe_down_and_up,
    R.string.title_pref_shortcut_hold_top_left_quarter_3finger_swipe_left_and_right,
    R.string.title_pref_shortcut_hold_top_left_quarter_3finger_swipe_right_and_left,
    R.string.title_pref_shortcut_hold_top_left_quarter_3finger_swipe_up_and_left,
    R.string.title_pref_shortcut_hold_top_left_quarter_3finger_swipe_up_and_right,
    R.string.title_pref_shortcut_hold_top_left_quarter_3finger_swipe_down_and_left,
    R.string.title_pref_shortcut_hold_top_left_quarter_3finger_swipe_down_and_right,
    R.string.title_pref_shortcut_hold_top_left_quarter_3finger_swipe_left_and_up,
    R.string.title_pref_shortcut_hold_top_left_quarter_3finger_swipe_left_and_down,
    R.string.title_pref_shortcut_hold_top_left_quarter_3finger_swipe_right_and_up,
    R.string.title_pref_shortcut_hold_top_left_quarter_3finger_swipe_right_and_down,
    R.string.title_pref_shortcut_hold_top_left_quarter_edge_top_down,
    R.string.title_pref_shortcut_hold_top_left_quarter_edge_bottom_up,
    R.string.title_pref_shortcut_hold_top_left_quarter_edge_left_right,
    R.string.title_pref_shortcut_hold_top_left_quarter_edge_right_left,
    R.string.title_pref_shortcut_hold_top_left_quarter_edge_along_left_up,
    R.string.title_pref_shortcut_hold_top_left_quarter_edge_along_left_down,
    R.string.title_pref_shortcut_hold_top_left_quarter_edge_along_right_up,
    R.string.title_pref_shortcut_hold_top_left_quarter_edge_along_right_down,
    R.string.title_pref_shortcut_hold_top_left_quarter_edge_along_top_left,
    R.string.title_pref_shortcut_hold_top_left_quarter_edge_along_top_right,
    R.string.title_pref_shortcut_hold_top_left_quarter_edge_along_bottom_left,
    R.string.title_pref_shortcut_hold_top_left_quarter_edge_along_bottom_right,
    R.string.title_pref_shortcut_hold_top_left_quarter_corner_top_left_tap,
    R.string.title_pref_shortcut_hold_top_left_quarter_corner_top_left_double_tap,
    R.string.title_pref_shortcut_hold_top_left_quarter_corner_top_left_triple_tap,
    R.string.title_pref_shortcut_hold_top_left_quarter_corner_top_right_tap,
    R.string.title_pref_shortcut_hold_top_left_quarter_corner_top_right_double_tap,
    R.string.title_pref_shortcut_hold_top_left_quarter_corner_top_right_triple_tap,
    R.string.title_pref_shortcut_hold_top_left_quarter_corner_bottom_left_tap,
    R.string.title_pref_shortcut_hold_top_left_quarter_corner_bottom_left_double_tap,
    R.string.title_pref_shortcut_hold_top_left_quarter_corner_bottom_left_triple_tap,
    R.string.title_pref_shortcut_hold_top_left_quarter_corner_bottom_right_tap,
    R.string.title_pref_shortcut_hold_top_left_quarter_corner_bottom_right_double_tap,
    R.string.title_pref_shortcut_hold_top_left_quarter_corner_bottom_right_triple_tap,
    R.string.title_pref_shortcut_hold_top_left_quarter_2finger_rotate_clockwise,
    R.string.title_pref_shortcut_hold_top_left_quarter_2finger_rotate_counterclockwise,
    R.string.title_pref_shortcut_hold_top_right_quarter_1finger_1tap,
    R.string.title_pref_shortcut_hold_top_right_quarter_1finger_2tap,
    R.string.title_pref_shortcut_hold_top_right_quarter_1finger_3tap,
    R.string.title_pref_shortcut_hold_top_right_quarter_1finger_swipe_up,
    R.string.title_pref_shortcut_hold_top_right_quarter_1finger_swipe_down,
    R.string.title_pref_shortcut_hold_top_right_quarter_1finger_swipe_left,
    R.string.title_pref_shortcut_hold_top_right_quarter_1finger_swipe_right,
    R.string.title_pref_shortcut_hold_top_right_quarter_1finger_swipe_up_and_down,
    R.string.title_pref_shortcut_hold_top_right_quarter_1finger_swipe_down_and_up,
    R.string.title_pref_shortcut_hold_top_right_quarter_1finger_swipe_left_and_right,
    R.string.title_pref_shortcut_hold_top_right_quarter_1finger_swipe_right_and_left,
    R.string.title_pref_shortcut_hold_top_right_quarter_1finger_swipe_up_and_left,
    R.string.title_pref_shortcut_hold_top_right_quarter_1finger_swipe_up_and_right,
    R.string.title_pref_shortcut_hold_top_right_quarter_1finger_swipe_down_and_left,
    R.string.title_pref_shortcut_hold_top_right_quarter_1finger_swipe_down_and_right,
    R.string.title_pref_shortcut_hold_top_right_quarter_1finger_swipe_left_and_up,
    R.string.title_pref_shortcut_hold_top_right_quarter_1finger_swipe_left_and_down,
    R.string.title_pref_shortcut_hold_top_right_quarter_1finger_swipe_right_and_up,
    R.string.title_pref_shortcut_hold_top_right_quarter_1finger_swipe_right_and_down,
    R.string.title_pref_shortcut_hold_top_right_quarter_2finger_1tap,
    R.string.title_pref_shortcut_hold_top_right_quarter_2finger_2tap,
    R.string.title_pref_shortcut_hold_top_right_quarter_2finger_3tap,
    R.string.title_pref_shortcut_hold_top_right_quarter_2finger_swipe_up,
    R.string.title_pref_shortcut_hold_top_right_quarter_2finger_swipe_down,
    R.string.title_pref_shortcut_hold_top_right_quarter_2finger_swipe_left,
    R.string.title_pref_shortcut_hold_top_right_quarter_2finger_swipe_right,
    R.string.title_pref_shortcut_hold_top_right_quarter_2finger_swipe_up_and_down,
    R.string.title_pref_shortcut_hold_top_right_quarter_2finger_swipe_down_and_up,
    R.string.title_pref_shortcut_hold_top_right_quarter_2finger_swipe_left_and_right,
    R.string.title_pref_shortcut_hold_top_right_quarter_2finger_swipe_right_and_left,
    R.string.title_pref_shortcut_hold_top_right_quarter_2finger_swipe_up_and_left,
    R.string.title_pref_shortcut_hold_top_right_quarter_2finger_swipe_up_and_right,
    R.string.title_pref_shortcut_hold_top_right_quarter_2finger_swipe_down_and_left,
    R.string.title_pref_shortcut_hold_top_right_quarter_2finger_swipe_down_and_right,
    R.string.title_pref_shortcut_hold_top_right_quarter_2finger_swipe_left_and_up,
    R.string.title_pref_shortcut_hold_top_right_quarter_2finger_swipe_left_and_down,
    R.string.title_pref_shortcut_hold_top_right_quarter_2finger_swipe_right_and_up,
    R.string.title_pref_shortcut_hold_top_right_quarter_2finger_swipe_right_and_down,
    R.string.title_pref_shortcut_hold_top_right_quarter_3finger_1tap,
    R.string.title_pref_shortcut_hold_top_right_quarter_3finger_2tap,
    R.string.title_pref_shortcut_hold_top_right_quarter_3finger_3tap,
    R.string.title_pref_shortcut_hold_top_right_quarter_3finger_swipe_up,
    R.string.title_pref_shortcut_hold_top_right_quarter_3finger_swipe_down,
    R.string.title_pref_shortcut_hold_top_right_quarter_3finger_swipe_left,
    R.string.title_pref_shortcut_hold_top_right_quarter_3finger_swipe_right,
    R.string.title_pref_shortcut_hold_top_right_quarter_3finger_swipe_up_and_down,
    R.string.title_pref_shortcut_hold_top_right_quarter_3finger_swipe_down_and_up,
    R.string.title_pref_shortcut_hold_top_right_quarter_3finger_swipe_left_and_right,
    R.string.title_pref_shortcut_hold_top_right_quarter_3finger_swipe_right_and_left,
    R.string.title_pref_shortcut_hold_top_right_quarter_3finger_swipe_up_and_left,
    R.string.title_pref_shortcut_hold_top_right_quarter_3finger_swipe_up_and_right,
    R.string.title_pref_shortcut_hold_top_right_quarter_3finger_swipe_down_and_left,
    R.string.title_pref_shortcut_hold_top_right_quarter_3finger_swipe_down_and_right,
    R.string.title_pref_shortcut_hold_top_right_quarter_3finger_swipe_left_and_up,
    R.string.title_pref_shortcut_hold_top_right_quarter_3finger_swipe_left_and_down,
    R.string.title_pref_shortcut_hold_top_right_quarter_3finger_swipe_right_and_up,
    R.string.title_pref_shortcut_hold_top_right_quarter_3finger_swipe_right_and_down,
    R.string.title_pref_shortcut_hold_top_right_quarter_edge_top_down,
    R.string.title_pref_shortcut_hold_top_right_quarter_edge_bottom_up,
    R.string.title_pref_shortcut_hold_top_right_quarter_edge_left_right,
    R.string.title_pref_shortcut_hold_top_right_quarter_edge_right_left,
    R.string.title_pref_shortcut_hold_top_right_quarter_edge_along_left_up,
    R.string.title_pref_shortcut_hold_top_right_quarter_edge_along_left_down,
    R.string.title_pref_shortcut_hold_top_right_quarter_edge_along_right_up,
    R.string.title_pref_shortcut_hold_top_right_quarter_edge_along_right_down,
    R.string.title_pref_shortcut_hold_top_right_quarter_edge_along_top_left,
    R.string.title_pref_shortcut_hold_top_right_quarter_edge_along_top_right,
    R.string.title_pref_shortcut_hold_top_right_quarter_edge_along_bottom_left,
    R.string.title_pref_shortcut_hold_top_right_quarter_edge_along_bottom_right,
    R.string.title_pref_shortcut_hold_top_right_quarter_corner_top_left_tap,
    R.string.title_pref_shortcut_hold_top_right_quarter_corner_top_left_double_tap,
    R.string.title_pref_shortcut_hold_top_right_quarter_corner_top_left_triple_tap,
    R.string.title_pref_shortcut_hold_top_right_quarter_corner_top_right_tap,
    R.string.title_pref_shortcut_hold_top_right_quarter_corner_top_right_double_tap,
    R.string.title_pref_shortcut_hold_top_right_quarter_corner_top_right_triple_tap,
    R.string.title_pref_shortcut_hold_top_right_quarter_corner_bottom_left_tap,
    R.string.title_pref_shortcut_hold_top_right_quarter_corner_bottom_left_double_tap,
    R.string.title_pref_shortcut_hold_top_right_quarter_corner_bottom_left_triple_tap,
    R.string.title_pref_shortcut_hold_top_right_quarter_corner_bottom_right_tap,
    R.string.title_pref_shortcut_hold_top_right_quarter_corner_bottom_right_double_tap,
    R.string.title_pref_shortcut_hold_top_right_quarter_corner_bottom_right_triple_tap,
    R.string.title_pref_shortcut_hold_top_right_quarter_2finger_rotate_clockwise,
    R.string.title_pref_shortcut_hold_top_right_quarter_2finger_rotate_counterclockwise,
    R.string.title_pref_shortcut_hold_bottom_left_quarter_1finger_1tap,
    R.string.title_pref_shortcut_hold_bottom_left_quarter_1finger_2tap,
    R.string.title_pref_shortcut_hold_bottom_left_quarter_1finger_3tap,
    R.string.title_pref_shortcut_hold_bottom_left_quarter_1finger_swipe_up,
    R.string.title_pref_shortcut_hold_bottom_left_quarter_1finger_swipe_down,
    R.string.title_pref_shortcut_hold_bottom_left_quarter_1finger_swipe_left,
    R.string.title_pref_shortcut_hold_bottom_left_quarter_1finger_swipe_right,
    R.string.title_pref_shortcut_hold_bottom_left_quarter_1finger_swipe_up_and_down,
    R.string.title_pref_shortcut_hold_bottom_left_quarter_1finger_swipe_down_and_up,
    R.string.title_pref_shortcut_hold_bottom_left_quarter_1finger_swipe_left_and_right,
    R.string.title_pref_shortcut_hold_bottom_left_quarter_1finger_swipe_right_and_left,
    R.string.title_pref_shortcut_hold_bottom_left_quarter_1finger_swipe_up_and_left,
    R.string.title_pref_shortcut_hold_bottom_left_quarter_1finger_swipe_up_and_right,
    R.string.title_pref_shortcut_hold_bottom_left_quarter_1finger_swipe_down_and_left,
    R.string.title_pref_shortcut_hold_bottom_left_quarter_1finger_swipe_down_and_right,
    R.string.title_pref_shortcut_hold_bottom_left_quarter_1finger_swipe_left_and_up,
    R.string.title_pref_shortcut_hold_bottom_left_quarter_1finger_swipe_left_and_down,
    R.string.title_pref_shortcut_hold_bottom_left_quarter_1finger_swipe_right_and_up,
    R.string.title_pref_shortcut_hold_bottom_left_quarter_1finger_swipe_right_and_down,
    R.string.title_pref_shortcut_hold_bottom_left_quarter_2finger_1tap,
    R.string.title_pref_shortcut_hold_bottom_left_quarter_2finger_2tap,
    R.string.title_pref_shortcut_hold_bottom_left_quarter_2finger_3tap,
    R.string.title_pref_shortcut_hold_bottom_left_quarter_2finger_swipe_up,
    R.string.title_pref_shortcut_hold_bottom_left_quarter_2finger_swipe_down,
    R.string.title_pref_shortcut_hold_bottom_left_quarter_2finger_swipe_left,
    R.string.title_pref_shortcut_hold_bottom_left_quarter_2finger_swipe_right,
    R.string.title_pref_shortcut_hold_bottom_left_quarter_2finger_swipe_up_and_down,
    R.string.title_pref_shortcut_hold_bottom_left_quarter_2finger_swipe_down_and_up,
    R.string.title_pref_shortcut_hold_bottom_left_quarter_2finger_swipe_left_and_right,
    R.string.title_pref_shortcut_hold_bottom_left_quarter_2finger_swipe_right_and_left,
    R.string.title_pref_shortcut_hold_bottom_left_quarter_2finger_swipe_up_and_left,
    R.string.title_pref_shortcut_hold_bottom_left_quarter_2finger_swipe_up_and_right,
    R.string.title_pref_shortcut_hold_bottom_left_quarter_2finger_swipe_down_and_left,
    R.string.title_pref_shortcut_hold_bottom_left_quarter_2finger_swipe_down_and_right,
    R.string.title_pref_shortcut_hold_bottom_left_quarter_2finger_swipe_left_and_up,
    R.string.title_pref_shortcut_hold_bottom_left_quarter_2finger_swipe_left_and_down,
    R.string.title_pref_shortcut_hold_bottom_left_quarter_2finger_swipe_right_and_up,
    R.string.title_pref_shortcut_hold_bottom_left_quarter_2finger_swipe_right_and_down,
    R.string.title_pref_shortcut_hold_bottom_left_quarter_3finger_1tap,
    R.string.title_pref_shortcut_hold_bottom_left_quarter_3finger_2tap,
    R.string.title_pref_shortcut_hold_bottom_left_quarter_3finger_3tap,
    R.string.title_pref_shortcut_hold_bottom_left_quarter_3finger_swipe_up,
    R.string.title_pref_shortcut_hold_bottom_left_quarter_3finger_swipe_down,
    R.string.title_pref_shortcut_hold_bottom_left_quarter_3finger_swipe_left,
    R.string.title_pref_shortcut_hold_bottom_left_quarter_3finger_swipe_right,
    R.string.title_pref_shortcut_hold_bottom_left_quarter_3finger_swipe_up_and_down,
    R.string.title_pref_shortcut_hold_bottom_left_quarter_3finger_swipe_down_and_up,
    R.string.title_pref_shortcut_hold_bottom_left_quarter_3finger_swipe_left_and_right,
    R.string.title_pref_shortcut_hold_bottom_left_quarter_3finger_swipe_right_and_left,
    R.string.title_pref_shortcut_hold_bottom_left_quarter_3finger_swipe_up_and_left,
    R.string.title_pref_shortcut_hold_bottom_left_quarter_3finger_swipe_up_and_right,
    R.string.title_pref_shortcut_hold_bottom_left_quarter_3finger_swipe_down_and_left,
    R.string.title_pref_shortcut_hold_bottom_left_quarter_3finger_swipe_down_and_right,
    R.string.title_pref_shortcut_hold_bottom_left_quarter_3finger_swipe_left_and_up,
    R.string.title_pref_shortcut_hold_bottom_left_quarter_3finger_swipe_left_and_down,
    R.string.title_pref_shortcut_hold_bottom_left_quarter_3finger_swipe_right_and_up,
    R.string.title_pref_shortcut_hold_bottom_left_quarter_3finger_swipe_right_and_down,
    R.string.title_pref_shortcut_hold_bottom_left_quarter_edge_top_down,
    R.string.title_pref_shortcut_hold_bottom_left_quarter_edge_bottom_up,
    R.string.title_pref_shortcut_hold_bottom_left_quarter_edge_left_right,
    R.string.title_pref_shortcut_hold_bottom_left_quarter_edge_right_left,
    R.string.title_pref_shortcut_hold_bottom_left_quarter_edge_along_left_up,
    R.string.title_pref_shortcut_hold_bottom_left_quarter_edge_along_left_down,
    R.string.title_pref_shortcut_hold_bottom_left_quarter_edge_along_right_up,
    R.string.title_pref_shortcut_hold_bottom_left_quarter_edge_along_right_down,
    R.string.title_pref_shortcut_hold_bottom_left_quarter_edge_along_top_left,
    R.string.title_pref_shortcut_hold_bottom_left_quarter_edge_along_top_right,
    R.string.title_pref_shortcut_hold_bottom_left_quarter_edge_along_bottom_left,
    R.string.title_pref_shortcut_hold_bottom_left_quarter_edge_along_bottom_right,
    R.string.title_pref_shortcut_hold_bottom_left_quarter_corner_top_left_tap,
    R.string.title_pref_shortcut_hold_bottom_left_quarter_corner_top_left_double_tap,
    R.string.title_pref_shortcut_hold_bottom_left_quarter_corner_top_left_triple_tap,
    R.string.title_pref_shortcut_hold_bottom_left_quarter_corner_top_right_tap,
    R.string.title_pref_shortcut_hold_bottom_left_quarter_corner_top_right_double_tap,
    R.string.title_pref_shortcut_hold_bottom_left_quarter_corner_top_right_triple_tap,
    R.string.title_pref_shortcut_hold_bottom_left_quarter_corner_bottom_left_tap,
    R.string.title_pref_shortcut_hold_bottom_left_quarter_corner_bottom_left_double_tap,
    R.string.title_pref_shortcut_hold_bottom_left_quarter_corner_bottom_left_triple_tap,
    R.string.title_pref_shortcut_hold_bottom_left_quarter_corner_bottom_right_tap,
    R.string.title_pref_shortcut_hold_bottom_left_quarter_corner_bottom_right_double_tap,
    R.string.title_pref_shortcut_hold_bottom_left_quarter_corner_bottom_right_triple_tap,
    R.string.title_pref_shortcut_hold_bottom_left_quarter_2finger_rotate_clockwise,
    R.string.title_pref_shortcut_hold_bottom_left_quarter_2finger_rotate_counterclockwise,
    R.string.title_pref_shortcut_hold_bottom_right_quarter_1finger_1tap,
    R.string.title_pref_shortcut_hold_bottom_right_quarter_1finger_2tap,
    R.string.title_pref_shortcut_hold_bottom_right_quarter_1finger_3tap,
    R.string.title_pref_shortcut_hold_bottom_right_quarter_1finger_swipe_up,
    R.string.title_pref_shortcut_hold_bottom_right_quarter_1finger_swipe_down,
    R.string.title_pref_shortcut_hold_bottom_right_quarter_1finger_swipe_left,
    R.string.title_pref_shortcut_hold_bottom_right_quarter_1finger_swipe_right,
    R.string.title_pref_shortcut_hold_bottom_right_quarter_1finger_swipe_up_and_down,
    R.string.title_pref_shortcut_hold_bottom_right_quarter_1finger_swipe_down_and_up,
    R.string.title_pref_shortcut_hold_bottom_right_quarter_1finger_swipe_left_and_right,
    R.string.title_pref_shortcut_hold_bottom_right_quarter_1finger_swipe_right_and_left,
    R.string.title_pref_shortcut_hold_bottom_right_quarter_1finger_swipe_up_and_left,
    R.string.title_pref_shortcut_hold_bottom_right_quarter_1finger_swipe_up_and_right,
    R.string.title_pref_shortcut_hold_bottom_right_quarter_1finger_swipe_down_and_left,
    R.string.title_pref_shortcut_hold_bottom_right_quarter_1finger_swipe_down_and_right,
    R.string.title_pref_shortcut_hold_bottom_right_quarter_1finger_swipe_left_and_up,
    R.string.title_pref_shortcut_hold_bottom_right_quarter_1finger_swipe_left_and_down,
    R.string.title_pref_shortcut_hold_bottom_right_quarter_1finger_swipe_right_and_up,
    R.string.title_pref_shortcut_hold_bottom_right_quarter_1finger_swipe_right_and_down,
    R.string.title_pref_shortcut_hold_bottom_right_quarter_2finger_1tap,
    R.string.title_pref_shortcut_hold_bottom_right_quarter_2finger_2tap,
    R.string.title_pref_shortcut_hold_bottom_right_quarter_2finger_3tap,
    R.string.title_pref_shortcut_hold_bottom_right_quarter_2finger_swipe_up,
    R.string.title_pref_shortcut_hold_bottom_right_quarter_2finger_swipe_down,
    R.string.title_pref_shortcut_hold_bottom_right_quarter_2finger_swipe_left,
    R.string.title_pref_shortcut_hold_bottom_right_quarter_2finger_swipe_right,
    R.string.title_pref_shortcut_hold_bottom_right_quarter_2finger_swipe_up_and_down,
    R.string.title_pref_shortcut_hold_bottom_right_quarter_2finger_swipe_down_and_up,
    R.string.title_pref_shortcut_hold_bottom_right_quarter_2finger_swipe_left_and_right,
    R.string.title_pref_shortcut_hold_bottom_right_quarter_2finger_swipe_right_and_left,
    R.string.title_pref_shortcut_hold_bottom_right_quarter_2finger_swipe_up_and_left,
    R.string.title_pref_shortcut_hold_bottom_right_quarter_2finger_swipe_up_and_right,
    R.string.title_pref_shortcut_hold_bottom_right_quarter_2finger_swipe_down_and_left,
    R.string.title_pref_shortcut_hold_bottom_right_quarter_2finger_swipe_down_and_right,
    R.string.title_pref_shortcut_hold_bottom_right_quarter_2finger_swipe_left_and_up,
    R.string.title_pref_shortcut_hold_bottom_right_quarter_2finger_swipe_left_and_down,
    R.string.title_pref_shortcut_hold_bottom_right_quarter_2finger_swipe_right_and_up,
    R.string.title_pref_shortcut_hold_bottom_right_quarter_2finger_swipe_right_and_down,
    R.string.title_pref_shortcut_hold_bottom_right_quarter_3finger_1tap,
    R.string.title_pref_shortcut_hold_bottom_right_quarter_3finger_2tap,
    R.string.title_pref_shortcut_hold_bottom_right_quarter_3finger_3tap,
    R.string.title_pref_shortcut_hold_bottom_right_quarter_3finger_swipe_up,
    R.string.title_pref_shortcut_hold_bottom_right_quarter_3finger_swipe_down,
    R.string.title_pref_shortcut_hold_bottom_right_quarter_3finger_swipe_left,
    R.string.title_pref_shortcut_hold_bottom_right_quarter_3finger_swipe_right,
    R.string.title_pref_shortcut_hold_bottom_right_quarter_3finger_swipe_up_and_down,
    R.string.title_pref_shortcut_hold_bottom_right_quarter_3finger_swipe_down_and_up,
    R.string.title_pref_shortcut_hold_bottom_right_quarter_3finger_swipe_left_and_right,
    R.string.title_pref_shortcut_hold_bottom_right_quarter_3finger_swipe_right_and_left,
    R.string.title_pref_shortcut_hold_bottom_right_quarter_3finger_swipe_up_and_left,
    R.string.title_pref_shortcut_hold_bottom_right_quarter_3finger_swipe_up_and_right,
    R.string.title_pref_shortcut_hold_bottom_right_quarter_3finger_swipe_down_and_left,
    R.string.title_pref_shortcut_hold_bottom_right_quarter_3finger_swipe_down_and_right,
    R.string.title_pref_shortcut_hold_bottom_right_quarter_3finger_swipe_left_and_up,
    R.string.title_pref_shortcut_hold_bottom_right_quarter_3finger_swipe_left_and_down,
    R.string.title_pref_shortcut_hold_bottom_right_quarter_3finger_swipe_right_and_up,
    R.string.title_pref_shortcut_hold_bottom_right_quarter_3finger_swipe_right_and_down,
    R.string.title_pref_shortcut_hold_bottom_right_quarter_edge_top_down,
    R.string.title_pref_shortcut_hold_bottom_right_quarter_edge_bottom_up,
    R.string.title_pref_shortcut_hold_bottom_right_quarter_edge_left_right,
    R.string.title_pref_shortcut_hold_bottom_right_quarter_edge_right_left,
    R.string.title_pref_shortcut_hold_bottom_right_quarter_edge_along_left_up,
    R.string.title_pref_shortcut_hold_bottom_right_quarter_edge_along_left_down,
    R.string.title_pref_shortcut_hold_bottom_right_quarter_edge_along_right_up,
    R.string.title_pref_shortcut_hold_bottom_right_quarter_edge_along_right_down,
    R.string.title_pref_shortcut_hold_bottom_right_quarter_edge_along_top_left,
    R.string.title_pref_shortcut_hold_bottom_right_quarter_edge_along_top_right,
    R.string.title_pref_shortcut_hold_bottom_right_quarter_edge_along_bottom_left,
    R.string.title_pref_shortcut_hold_bottom_right_quarter_edge_along_bottom_right,
    R.string.title_pref_shortcut_hold_bottom_right_quarter_corner_top_left_tap,
    R.string.title_pref_shortcut_hold_bottom_right_quarter_corner_top_left_double_tap,
    R.string.title_pref_shortcut_hold_bottom_right_quarter_corner_top_left_triple_tap,
    R.string.title_pref_shortcut_hold_bottom_right_quarter_corner_top_right_tap,
    R.string.title_pref_shortcut_hold_bottom_right_quarter_corner_top_right_double_tap,
    R.string.title_pref_shortcut_hold_bottom_right_quarter_corner_top_right_triple_tap,
    R.string.title_pref_shortcut_hold_bottom_right_quarter_corner_bottom_left_tap,
    R.string.title_pref_shortcut_hold_bottom_right_quarter_corner_bottom_left_double_tap,
    R.string.title_pref_shortcut_hold_bottom_right_quarter_corner_bottom_left_triple_tap,
    R.string.title_pref_shortcut_hold_bottom_right_quarter_corner_bottom_right_tap,
    R.string.title_pref_shortcut_hold_bottom_right_quarter_corner_bottom_right_double_tap,
    R.string.title_pref_shortcut_hold_bottom_right_quarter_corner_bottom_right_triple_tap,
    R.string.title_pref_shortcut_hold_bottom_right_quarter_2finger_rotate_clockwise,
    R.string.title_pref_shortcut_hold_bottom_right_quarter_2finger_rotate_counterclockwise,
  };

  public static String getGestureString(Context context, int gestureId) {
    int holdZoneIndex = HoldGestureIds.zonedIndex(gestureId);
    if (holdZoneIndex >= 0) {
      return context.getString(HOLD_ZONE_TITLES[holdZoneIndex]);
    }

    if (FormFactorUtils.isAndroidXr()) {
      return getGestureStringForXR(context, gestureId);
    }

    return switch (gestureId) {
      case AccessibilityService.GESTURE_SWIPE_UP ->
          context.getString(R.string.title_pref_shortcut_up);
      case AccessibilityService.GESTURE_SWIPE_DOWN ->
          context.getString(R.string.title_pref_shortcut_down);
      case AccessibilityService.GESTURE_SWIPE_LEFT ->
          context.getString(R.string.title_pref_shortcut_left);
      case AccessibilityService.GESTURE_SWIPE_RIGHT ->
          context.getString(R.string.title_pref_shortcut_right);
      case AccessibilityService.GESTURE_SWIPE_UP_AND_DOWN ->
          context.getString(R.string.title_pref_shortcut_up_and_down);
      case AccessibilityService.GESTURE_SWIPE_DOWN_AND_UP ->
          context.getString(R.string.title_pref_shortcut_down_and_up);
      case AccessibilityService.GESTURE_SWIPE_LEFT_AND_RIGHT ->
          context.getString(R.string.title_pref_shortcut_left_and_right);
      case AccessibilityService.GESTURE_SWIPE_RIGHT_AND_LEFT ->
          context.getString(R.string.title_pref_shortcut_right_and_left);
      case AccessibilityService.GESTURE_SWIPE_UP_AND_RIGHT ->
          context.getString(R.string.title_pref_shortcut_up_and_right);
      case AccessibilityService.GESTURE_SWIPE_UP_AND_LEFT ->
          context.getString(R.string.title_pref_shortcut_up_and_left);
      case AccessibilityService.GESTURE_SWIPE_DOWN_AND_RIGHT ->
          context.getString(R.string.title_pref_shortcut_down_and_right);
      case AccessibilityService.GESTURE_SWIPE_DOWN_AND_LEFT ->
          context.getString(R.string.title_pref_shortcut_down_and_left);
      case AccessibilityService.GESTURE_SWIPE_RIGHT_AND_DOWN ->
          context.getString(R.string.title_pref_shortcut_right_and_down);
      case AccessibilityService.GESTURE_SWIPE_RIGHT_AND_UP ->
          context.getString(R.string.title_pref_shortcut_right_and_up);
      case AccessibilityService.GESTURE_SWIPE_LEFT_AND_DOWN ->
          context.getString(R.string.title_pref_shortcut_left_and_down);
      case AccessibilityService.GESTURE_SWIPE_LEFT_AND_UP ->
          context.getString(R.string.title_pref_shortcut_left_and_up);
      case AccessibilityService.GESTURE_2_FINGER_SWIPE_UP ->
          context.getString(R.string.title_pref_shortcut_2finger_swipe_up);
      case AccessibilityService.GESTURE_2_FINGER_SWIPE_DOWN ->
          context.getString(R.string.title_pref_shortcut_2finger_swipe_down);
      case AccessibilityService.GESTURE_2_FINGER_SWIPE_LEFT ->
          context.getString(R.string.title_pref_shortcut_2finger_swipe_left);
      case AccessibilityService.GESTURE_2_FINGER_SWIPE_RIGHT ->
          context.getString(R.string.title_pref_shortcut_2finger_swipe_right);
      case AccessibilityService.GESTURE_2_FINGER_SINGLE_TAP ->
          context.getString(R.string.title_pref_shortcut_2finger_1tap);
      case AccessibilityService.GESTURE_2_FINGER_DOUBLE_TAP ->
          context.getString(R.string.title_pref_shortcut_2finger_2tap);
      case GestureManifold.GESTURE_2_FINGER_DOUBLE_TAP_TOP_AND_BOTTOM ->
          context.getString(R.string.title_pref_shortcut_2finger_2tap_top_bottom);
      case AccessibilityService.GESTURE_2_FINGER_TRIPLE_TAP ->
          context.getString(R.string.title_pref_shortcut_2finger_3tap);
      case AccessibilityService.GESTURE_3_FINGER_SWIPE_UP ->
          context.getString(R.string.title_pref_shortcut_3finger_swipe_up);
      case AccessibilityService.GESTURE_3_FINGER_SWIPE_DOWN ->
          context.getString(R.string.title_pref_shortcut_3finger_swipe_down);
      case AccessibilityService.GESTURE_3_FINGER_SWIPE_LEFT ->
          context.getString(R.string.title_pref_shortcut_3finger_swipe_left);
      case AccessibilityService.GESTURE_3_FINGER_SWIPE_RIGHT ->
          context.getString(R.string.title_pref_shortcut_3finger_swipe_right);
      case AccessibilityService.GESTURE_3_FINGER_SINGLE_TAP ->
          context.getString(R.string.title_pref_shortcut_3finger_1tap);
      case AccessibilityService.GESTURE_3_FINGER_DOUBLE_TAP ->
          context.getString(R.string.title_pref_shortcut_3finger_2tap);
      case AccessibilityService.GESTURE_3_FINGER_TRIPLE_TAP ->
          context.getString(R.string.title_pref_shortcut_3finger_3tap);
      case GESTURE_3_FINGER_QUADRUPLE_TAP ->
          context.getString(R.string.title_pref_shortcut_3finger_4tap);
      case GestureManifold.GESTURE_TRIPLE_TAP ->
          context.getString(R.string.title_pref_shortcut_1finger_3tap);
      case GestureManifold.GESTURE_QUADRUPLE_TAP ->
          context.getString(R.string.title_pref_shortcut_1finger_4tap);
      case AccessibilityService.GESTURE_4_FINGER_SWIPE_UP ->
          context.getString(R.string.title_pref_shortcut_4finger_swipe_up);
      case AccessibilityService.GESTURE_4_FINGER_SWIPE_DOWN ->
          context.getString(R.string.title_pref_shortcut_4finger_swipe_down);
      case AccessibilityService.GESTURE_4_FINGER_SWIPE_LEFT ->
          context.getString(R.string.title_pref_shortcut_4finger_swipe_left);
      case AccessibilityService.GESTURE_4_FINGER_SWIPE_RIGHT ->
          context.getString(R.string.title_pref_shortcut_4finger_swipe_right);
      case AccessibilityService.GESTURE_4_FINGER_SINGLE_TAP ->
          context.getString(R.string.title_pref_shortcut_4finger_1tap);
      case GESTURE_4_FINGER_SINGLE_TAP_TOP ->
          context.getString(R.string.title_pref_shortcut_4finger_1tap_top);
      case GESTURE_4_FINGER_SINGLE_TAP_BOTTOM ->
          context.getString(R.string.title_pref_shortcut_4finger_1tap_bottom);
      case AccessibilityService.GESTURE_4_FINGER_DOUBLE_TAP ->
          context.getString(R.string.title_pref_shortcut_4finger_2tap);
      case AccessibilityService.GESTURE_4_FINGER_TRIPLE_TAP ->
          context.getString(R.string.title_pref_shortcut_4finger_3tap);
      case AccessibilityService.GESTURE_2_FINGER_DOUBLE_TAP_AND_HOLD ->
          context.getString(R.string.title_pref_shortcut_2finger_2tap_hold);
      case AccessibilityService.GESTURE_3_FINGER_DOUBLE_TAP_AND_HOLD ->
          context.getString(R.string.title_pref_shortcut_3finger_2tap_hold);
      case AccessibilityService.GESTURE_4_FINGER_DOUBLE_TAP_AND_HOLD ->
          context.getString(R.string.title_pref_shortcut_4finger_2tap_hold);
      case GESTURE_2_FINGER_ROTATE_CLOCKWISE ->
          context.getString(R.string.title_pref_shortcut_2finger_rotate_clockwise);
      case GESTURE_2_FINGER_ROTATE_COUNTERCLOCKWISE ->
          context.getString(R.string.title_pref_shortcut_2finger_rotate_counterclockwise);
      case GestureManifold.GESTURE_2_FINGER_SWIPE_UP_AND_LEFT ->
          context.getString(R.string.title_pref_shortcut_2finger_up_and_left);
      case GestureManifold.GESTURE_2_FINGER_SWIPE_UP_AND_RIGHT ->
          context.getString(R.string.title_pref_shortcut_2finger_up_and_right);
      case GestureManifold.GESTURE_2_FINGER_SWIPE_DOWN_AND_LEFT ->
          context.getString(R.string.title_pref_shortcut_2finger_down_and_left);
      case GestureManifold.GESTURE_2_FINGER_SWIPE_DOWN_AND_RIGHT ->
          context.getString(R.string.title_pref_shortcut_2finger_down_and_right);
      case GestureManifold.GESTURE_2_FINGER_SWIPE_LEFT_AND_UP ->
          context.getString(R.string.title_pref_shortcut_2finger_left_and_up);
      case GestureManifold.GESTURE_2_FINGER_SWIPE_LEFT_AND_DOWN ->
          context.getString(R.string.title_pref_shortcut_2finger_left_and_down);
      case GestureManifold.GESTURE_2_FINGER_SWIPE_RIGHT_AND_UP ->
          context.getString(R.string.title_pref_shortcut_2finger_right_and_up);
      case GestureManifold.GESTURE_2_FINGER_SWIPE_RIGHT_AND_DOWN ->
          context.getString(R.string.title_pref_shortcut_2finger_right_and_down);
      case GESTURE_2_FINGER_SCRUB -> context.getString(R.string.title_pref_shortcut_2finger_scrub);
      case GESTURE_2_FINGER_PINCH ->
          context.getString(R.string.title_pref_shortcut_2finger_pinch);
      case GESTURE_2_FINGER_SPREAD ->
          context.getString(R.string.title_pref_shortcut_2finger_spread);
      case GESTURE_3_FINGER_PINCH ->
          context.getString(R.string.title_pref_shortcut_3finger_pinch);
      case GESTURE_3_FINGER_SPREAD ->
          context.getString(R.string.title_pref_shortcut_3finger_spread);
      case GESTURE_4_FINGER_PINCH ->
          context.getString(R.string.title_pref_shortcut_4finger_pinch);
      case GESTURE_4_FINGER_SPREAD ->
          context.getString(R.string.title_pref_shortcut_4finger_spread);
      case GESTURE_EDGE_SWIPE_UP_FROM_BOTTOM ->
          context.getString(R.string.title_pref_shortcut_edge_bottom_up);
      case GESTURE_EDGE_LONG_SWIPE_UP_FROM_BOTTOM ->
          context.getString(R.string.title_pref_shortcut_edge_bottom_long_up);
      case GESTURE_EDGE_SWIPE_DOWN_FROM_TOP_LEFT ->
          context.getString(R.string.title_pref_shortcut_edge_top_left_down);
      case GESTURE_EDGE_SWIPE_DOWN_FROM_TOP_RIGHT ->
          context.getString(R.string.title_pref_shortcut_edge_top_right_down);
      case GESTURE_EDGE_LONG_SWIPE_DOWN_FROM_TOP_LEFT ->
          context.getString(R.string.title_pref_shortcut_edge_top_left_long_down);
      case GESTURE_EDGE_LONG_SWIPE_DOWN_FROM_TOP_RIGHT ->
          context.getString(R.string.title_pref_shortcut_edge_top_right_long_down);
      case GESTURE_EDGE_SWIPE_RIGHT_FROM_LEFT_TOP ->
          context.getString(R.string.title_pref_shortcut_edge_left_top_right);
      case GESTURE_EDGE_LONG_SWIPE_RIGHT_FROM_LEFT_TOP ->
          context.getString(R.string.title_pref_shortcut_edge_left_top_long_right);
      case GESTURE_EDGE_SWIPE_RIGHT_FROM_LEFT_BOTTOM ->
          context.getString(R.string.title_pref_shortcut_edge_left_bottom_right);
      case GESTURE_EDGE_LONG_SWIPE_RIGHT_FROM_LEFT_BOTTOM ->
          context.getString(R.string.title_pref_shortcut_edge_left_bottom_long_right);
      case GESTURE_EDGE_SWIPE_LEFT_FROM_RIGHT_TOP ->
          context.getString(R.string.title_pref_shortcut_edge_right_top_left);
      case GESTURE_EDGE_LONG_SWIPE_LEFT_FROM_RIGHT_TOP ->
          context.getString(R.string.title_pref_shortcut_edge_right_top_long_left);
      case GESTURE_EDGE_SWIPE_LEFT_FROM_RIGHT_BOTTOM ->
          context.getString(R.string.title_pref_shortcut_edge_right_bottom_left);
      case GESTURE_EDGE_LONG_SWIPE_LEFT_FROM_RIGHT_BOTTOM ->
          context.getString(R.string.title_pref_shortcut_edge_right_bottom_long_left);
      case GESTURE_EDGE_SWIPE_UP_ALONG_LEFT -> context.getString(R.string.title_pref_shortcut_edge_along_left_up);
      case GESTURE_EDGE_SWIPE_DOWN_ALONG_LEFT -> context.getString(R.string.title_pref_shortcut_edge_along_left_down);
      case GESTURE_EDGE_SWIPE_UP_ALONG_RIGHT -> context.getString(R.string.title_pref_shortcut_edge_along_right_up);
      case GESTURE_EDGE_SWIPE_DOWN_ALONG_RIGHT -> context.getString(R.string.title_pref_shortcut_edge_along_right_down);
      case GESTURE_EDGE_SWIPE_LEFT_ALONG_TOP -> context.getString(R.string.title_pref_shortcut_edge_along_top_left);
      case GESTURE_EDGE_SWIPE_RIGHT_ALONG_TOP -> context.getString(R.string.title_pref_shortcut_edge_along_top_right);
      case GESTURE_EDGE_SWIPE_LEFT_ALONG_BOTTOM -> context.getString(R.string.title_pref_shortcut_edge_along_bottom_left);
      case GESTURE_EDGE_SWIPE_RIGHT_ALONG_BOTTOM -> context.getString(R.string.title_pref_shortcut_edge_along_bottom_right);
      case GESTURE_CORNER_TOP_LEFT_TAP ->
          context.getString(R.string.title_pref_shortcut_corner_top_left_tap);
      case GESTURE_CORNER_TOP_LEFT_DOUBLE_TAP ->
          context.getString(R.string.title_pref_shortcut_corner_top_left_double_tap);
      case GESTURE_CORNER_TOP_LEFT_TRIPLE_TAP ->
          context.getString(R.string.title_pref_shortcut_corner_top_left_triple_tap);
      case GESTURE_CORNER_TOP_LEFT_DOUBLE_TAP_AND_HOLD ->
          context.getString(R.string.title_pref_shortcut_corner_top_left_double_tap_hold);
      case GESTURE_CORNER_TOP_LEFT_TRIPLE_TAP_AND_HOLD ->
          context.getString(R.string.title_pref_shortcut_corner_top_left_triple_tap_hold);
      case GESTURE_CORNER_TOP_RIGHT_TAP ->
          context.getString(R.string.title_pref_shortcut_corner_top_right_tap);
      case GESTURE_CORNER_TOP_RIGHT_DOUBLE_TAP ->
          context.getString(R.string.title_pref_shortcut_corner_top_right_double_tap);
      case GESTURE_CORNER_TOP_RIGHT_TRIPLE_TAP ->
          context.getString(R.string.title_pref_shortcut_corner_top_right_triple_tap);
      case GESTURE_CORNER_TOP_RIGHT_DOUBLE_TAP_AND_HOLD ->
          context.getString(R.string.title_pref_shortcut_corner_top_right_double_tap_hold);
      case GESTURE_CORNER_TOP_RIGHT_TRIPLE_TAP_AND_HOLD ->
          context.getString(R.string.title_pref_shortcut_corner_top_right_triple_tap_hold);
      case GESTURE_CORNER_BOTTOM_LEFT_TAP ->
          context.getString(R.string.title_pref_shortcut_corner_bottom_left_tap);
      case GESTURE_CORNER_BOTTOM_LEFT_DOUBLE_TAP ->
          context.getString(R.string.title_pref_shortcut_corner_bottom_left_double_tap);
      case GESTURE_CORNER_BOTTOM_LEFT_TRIPLE_TAP ->
          context.getString(R.string.title_pref_shortcut_corner_bottom_left_triple_tap);
      case GESTURE_CORNER_BOTTOM_LEFT_DOUBLE_TAP_AND_HOLD ->
          context.getString(R.string.title_pref_shortcut_corner_bottom_left_double_tap_hold);
      case GESTURE_CORNER_BOTTOM_LEFT_TRIPLE_TAP_AND_HOLD ->
          context.getString(R.string.title_pref_shortcut_corner_bottom_left_triple_tap_hold);
      case GESTURE_CORNER_BOTTOM_RIGHT_TAP ->
          context.getString(R.string.title_pref_shortcut_corner_bottom_right_tap);
      case GESTURE_CORNER_BOTTOM_RIGHT_DOUBLE_TAP ->
          context.getString(R.string.title_pref_shortcut_corner_bottom_right_double_tap);
      case GESTURE_CORNER_BOTTOM_RIGHT_TRIPLE_TAP ->
          context.getString(R.string.title_pref_shortcut_corner_bottom_right_triple_tap);
      case GESTURE_CORNER_BOTTOM_RIGHT_DOUBLE_TAP_AND_HOLD ->
          context.getString(R.string.title_pref_shortcut_corner_bottom_right_double_tap_hold);
      case GESTURE_CORNER_BOTTOM_RIGHT_TRIPLE_TAP_AND_HOLD ->
          context.getString(R.string.title_pref_shortcut_corner_bottom_right_triple_tap_hold);
      case GestureManifold.GESTURE_2_FINGER_SINGLE_TAP_SWIPE_UP ->
          context.getString(R.string.title_pref_shortcut_2finger_1tap_swipe_up);
      case GestureManifold.GESTURE_2_FINGER_SINGLE_TAP_SWIPE_DOWN ->
          context.getString(R.string.title_pref_shortcut_2finger_1tap_swipe_down);
      case GestureManifold.GESTURE_2_FINGER_SINGLE_TAP_SWIPE_LEFT ->
          context.getString(R.string.title_pref_shortcut_2finger_1tap_swipe_left);
      case GestureManifold.GESTURE_2_FINGER_SINGLE_TAP_SWIPE_RIGHT ->
          context.getString(R.string.title_pref_shortcut_2finger_1tap_swipe_right);
      case GestureManifold.GESTURE_2_FINGER_DOUBLE_TAP_SWIPE_UP ->
          context.getString(R.string.title_pref_shortcut_2finger_2tap_swipe_up);
      case GestureManifold.GESTURE_2_FINGER_DOUBLE_TAP_SWIPE_DOWN ->
          context.getString(R.string.title_pref_shortcut_2finger_2tap_swipe_down);
      case GestureManifold.GESTURE_2_FINGER_DOUBLE_TAP_SWIPE_LEFT ->
          context.getString(R.string.title_pref_shortcut_2finger_2tap_swipe_left);
      case GestureManifold.GESTURE_2_FINGER_DOUBLE_TAP_SWIPE_RIGHT ->
          context.getString(R.string.title_pref_shortcut_2finger_2tap_swipe_right);
      case GestureManifold.GESTURE_2_FINGER_TRIPLE_TAP_SWIPE_UP ->
          context.getString(R.string.title_pref_shortcut_2finger_3tap_swipe_up);
      case GestureManifold.GESTURE_2_FINGER_TRIPLE_TAP_SWIPE_DOWN ->
          context.getString(R.string.title_pref_shortcut_2finger_3tap_swipe_down);
      case GestureManifold.GESTURE_2_FINGER_TRIPLE_TAP_SWIPE_LEFT ->
          context.getString(R.string.title_pref_shortcut_2finger_3tap_swipe_left);
      case GestureManifold.GESTURE_2_FINGER_TRIPLE_TAP_SWIPE_RIGHT ->
          context.getString(R.string.title_pref_shortcut_2finger_3tap_swipe_right);
      case GestureManifold.GESTURE_3_FINGER_SINGLE_TAP_SWIPE_UP ->
          context.getString(R.string.title_pref_shortcut_3finger_1tap_swipe_up);
      case GestureManifold.GESTURE_3_FINGER_SINGLE_TAP_SWIPE_DOWN ->
          context.getString(R.string.title_pref_shortcut_3finger_1tap_swipe_down);
      case GestureManifold.GESTURE_3_FINGER_SINGLE_TAP_SWIPE_LEFT ->
          context.getString(R.string.title_pref_shortcut_3finger_1tap_swipe_left);
      case GestureManifold.GESTURE_3_FINGER_SINGLE_TAP_SWIPE_RIGHT ->
          context.getString(R.string.title_pref_shortcut_3finger_1tap_swipe_right);
      case GestureManifold.GESTURE_3_FINGER_DOUBLE_TAP_SWIPE_UP ->
          context.getString(R.string.title_pref_shortcut_3finger_2tap_swipe_up);
      case GestureManifold.GESTURE_3_FINGER_DOUBLE_TAP_SWIPE_DOWN ->
          context.getString(R.string.title_pref_shortcut_3finger_2tap_swipe_down);
      case GestureManifold.GESTURE_3_FINGER_DOUBLE_TAP_SWIPE_LEFT ->
          context.getString(R.string.title_pref_shortcut_3finger_2tap_swipe_left);
      case GestureManifold.GESTURE_3_FINGER_DOUBLE_TAP_SWIPE_RIGHT ->
          context.getString(R.string.title_pref_shortcut_3finger_2tap_swipe_right);
      case GestureManifold.GESTURE_3_FINGER_TRIPLE_TAP_SWIPE_UP ->
          context.getString(R.string.title_pref_shortcut_3finger_3tap_swipe_up);
      case GestureManifold.GESTURE_3_FINGER_TRIPLE_TAP_SWIPE_DOWN ->
          context.getString(R.string.title_pref_shortcut_3finger_3tap_swipe_down);
      case GestureManifold.GESTURE_3_FINGER_TRIPLE_TAP_SWIPE_LEFT ->
          context.getString(R.string.title_pref_shortcut_3finger_3tap_swipe_left);
      case GestureManifold.GESTURE_3_FINGER_TRIPLE_TAP_SWIPE_RIGHT ->
          context.getString(R.string.title_pref_shortcut_3finger_3tap_swipe_right);
      case GestureManifold.GESTURE_4_FINGER_SINGLE_TAP_SWIPE_UP ->
          context.getString(R.string.title_pref_shortcut_4finger_1tap_swipe_up);
      case GestureManifold.GESTURE_4_FINGER_SINGLE_TAP_SWIPE_DOWN ->
          context.getString(R.string.title_pref_shortcut_4finger_1tap_swipe_down);
      case GestureManifold.GESTURE_4_FINGER_SINGLE_TAP_SWIPE_LEFT ->
          context.getString(R.string.title_pref_shortcut_4finger_1tap_swipe_left);
      case GestureManifold.GESTURE_4_FINGER_SINGLE_TAP_SWIPE_RIGHT ->
          context.getString(R.string.title_pref_shortcut_4finger_1tap_swipe_right);
      case GestureManifold.GESTURE_4_FINGER_DOUBLE_TAP_SWIPE_UP ->
          context.getString(R.string.title_pref_shortcut_4finger_2tap_swipe_up);
      case GestureManifold.GESTURE_4_FINGER_DOUBLE_TAP_SWIPE_DOWN ->
          context.getString(R.string.title_pref_shortcut_4finger_2tap_swipe_down);
      case GestureManifold.GESTURE_4_FINGER_DOUBLE_TAP_SWIPE_LEFT ->
          context.getString(R.string.title_pref_shortcut_4finger_2tap_swipe_left);
      case GestureManifold.GESTURE_4_FINGER_DOUBLE_TAP_SWIPE_RIGHT ->
          context.getString(R.string.title_pref_shortcut_4finger_2tap_swipe_right);
      case GestureManifold.GESTURE_4_FINGER_TRIPLE_TAP_SWIPE_UP ->
          context.getString(R.string.title_pref_shortcut_4finger_3tap_swipe_up);
      case GestureManifold.GESTURE_4_FINGER_TRIPLE_TAP_SWIPE_DOWN ->
          context.getString(R.string.title_pref_shortcut_4finger_3tap_swipe_down);
      case GestureManifold.GESTURE_4_FINGER_TRIPLE_TAP_SWIPE_LEFT ->
          context.getString(R.string.title_pref_shortcut_4finger_3tap_swipe_left);
      case GestureManifold.GESTURE_4_FINGER_TRIPLE_TAP_SWIPE_RIGHT ->
          context.getString(R.string.title_pref_shortcut_4finger_3tap_swipe_right);
      case GestureManifold.GESTURE_2_FINGER_SINGLE_TAP_1_FINGER_SWIPE_UP ->
          context.getString(R.string.title_pref_shortcut_2finger_1tap_1finger_swipe_up);
      case GestureManifold.GESTURE_2_FINGER_SINGLE_TAP_1_FINGER_SWIPE_DOWN ->
          context.getString(R.string.title_pref_shortcut_2finger_1tap_1finger_swipe_down);
      case GestureManifold.GESTURE_2_FINGER_SINGLE_TAP_1_FINGER_SWIPE_LEFT ->
          context.getString(R.string.title_pref_shortcut_2finger_1tap_1finger_swipe_left);
      case GestureManifold.GESTURE_2_FINGER_SINGLE_TAP_1_FINGER_SWIPE_RIGHT ->
          context.getString(R.string.title_pref_shortcut_2finger_1tap_1finger_swipe_right);
      case GestureManifold.GESTURE_2_FINGER_DOUBLE_TAP_1_FINGER_SWIPE_UP ->
          context.getString(R.string.title_pref_shortcut_2finger_2tap_1finger_swipe_up);
      case GestureManifold.GESTURE_2_FINGER_DOUBLE_TAP_1_FINGER_SWIPE_DOWN ->
          context.getString(R.string.title_pref_shortcut_2finger_2tap_1finger_swipe_down);
      case GestureManifold.GESTURE_2_FINGER_DOUBLE_TAP_1_FINGER_SWIPE_LEFT ->
          context.getString(R.string.title_pref_shortcut_2finger_2tap_1finger_swipe_left);
      case GestureManifold.GESTURE_2_FINGER_DOUBLE_TAP_1_FINGER_SWIPE_RIGHT ->
          context.getString(R.string.title_pref_shortcut_2finger_2tap_1finger_swipe_right);
      case GestureManifold.GESTURE_2_FINGER_TRIPLE_TAP_1_FINGER_SWIPE_UP ->
          context.getString(R.string.title_pref_shortcut_2finger_3tap_1finger_swipe_up);
      case GestureManifold.GESTURE_2_FINGER_TRIPLE_TAP_1_FINGER_SWIPE_DOWN ->
          context.getString(R.string.title_pref_shortcut_2finger_3tap_1finger_swipe_down);
      case GestureManifold.GESTURE_2_FINGER_TRIPLE_TAP_1_FINGER_SWIPE_LEFT ->
          context.getString(R.string.title_pref_shortcut_2finger_3tap_1finger_swipe_left);
      case GestureManifold.GESTURE_2_FINGER_TRIPLE_TAP_1_FINGER_SWIPE_RIGHT ->
          context.getString(R.string.title_pref_shortcut_2finger_3tap_1finger_swipe_right);
      case GestureManifold.GESTURE_SWIPE_UP_AND_DOWN_AND_UP ->
          context.getString(R.string.title_pref_shortcut_up_and_down_and_up);
      case GestureManifold.GESTURE_SWIPE_UP_AND_DOWN_AND_LEFT ->
          context.getString(R.string.title_pref_shortcut_up_and_down_and_left);
      case GestureManifold.GESTURE_SWIPE_UP_AND_DOWN_AND_RIGHT ->
          context.getString(R.string.title_pref_shortcut_up_and_down_and_right);
      case GestureManifold.GESTURE_SWIPE_UP_AND_LEFT_AND_UP ->
          context.getString(R.string.title_pref_shortcut_up_and_left_and_up);
      case GestureManifold.GESTURE_SWIPE_UP_AND_LEFT_AND_DOWN ->
          context.getString(R.string.title_pref_shortcut_up_and_left_and_down);
      case GestureManifold.GESTURE_SWIPE_UP_AND_LEFT_AND_RIGHT ->
          context.getString(R.string.title_pref_shortcut_up_and_left_and_right);
      case GestureManifold.GESTURE_SWIPE_UP_AND_RIGHT_AND_UP ->
          context.getString(R.string.title_pref_shortcut_up_and_right_and_up);
      case GestureManifold.GESTURE_SWIPE_UP_AND_RIGHT_AND_DOWN ->
          context.getString(R.string.title_pref_shortcut_up_and_right_and_down);
      case GestureManifold.GESTURE_SWIPE_UP_AND_RIGHT_AND_LEFT ->
          context.getString(R.string.title_pref_shortcut_up_and_right_and_left);
      case GestureManifold.GESTURE_SWIPE_DOWN_AND_UP_AND_DOWN ->
          context.getString(R.string.title_pref_shortcut_down_and_up_and_down);
      case GestureManifold.GESTURE_SWIPE_DOWN_AND_UP_AND_LEFT ->
          context.getString(R.string.title_pref_shortcut_down_and_up_and_left);
      case GestureManifold.GESTURE_SWIPE_DOWN_AND_UP_AND_RIGHT ->
          context.getString(R.string.title_pref_shortcut_down_and_up_and_right);
      case GestureManifold.GESTURE_SWIPE_DOWN_AND_LEFT_AND_UP ->
          context.getString(R.string.title_pref_shortcut_down_and_left_and_up);
      case GestureManifold.GESTURE_SWIPE_DOWN_AND_LEFT_AND_DOWN ->
          context.getString(R.string.title_pref_shortcut_down_and_left_and_down);
      case GestureManifold.GESTURE_SWIPE_DOWN_AND_LEFT_AND_RIGHT ->
          context.getString(R.string.title_pref_shortcut_down_and_left_and_right);
      case GestureManifold.GESTURE_SWIPE_DOWN_AND_RIGHT_AND_UP ->
          context.getString(R.string.title_pref_shortcut_down_and_right_and_up);
      case GestureManifold.GESTURE_SWIPE_DOWN_AND_RIGHT_AND_DOWN ->
          context.getString(R.string.title_pref_shortcut_down_and_right_and_down);
      case GestureManifold.GESTURE_SWIPE_DOWN_AND_RIGHT_AND_LEFT ->
          context.getString(R.string.title_pref_shortcut_down_and_right_and_left);
      case GestureManifold.GESTURE_SWIPE_LEFT_AND_UP_AND_DOWN ->
          context.getString(R.string.title_pref_shortcut_left_and_up_and_down);
      case GestureManifold.GESTURE_SWIPE_LEFT_AND_UP_AND_LEFT ->
          context.getString(R.string.title_pref_shortcut_left_and_up_and_left);
      case GestureManifold.GESTURE_SWIPE_LEFT_AND_UP_AND_RIGHT ->
          context.getString(R.string.title_pref_shortcut_left_and_up_and_right);
      case GestureManifold.GESTURE_SWIPE_LEFT_AND_DOWN_AND_UP ->
          context.getString(R.string.title_pref_shortcut_left_and_down_and_up);
      case GestureManifold.GESTURE_SWIPE_LEFT_AND_DOWN_AND_LEFT ->
          context.getString(R.string.title_pref_shortcut_left_and_down_and_left);
      case GestureManifold.GESTURE_SWIPE_LEFT_AND_DOWN_AND_RIGHT ->
          context.getString(R.string.title_pref_shortcut_left_and_down_and_right);
      case GestureManifold.GESTURE_SWIPE_LEFT_AND_RIGHT_AND_UP ->
          context.getString(R.string.title_pref_shortcut_left_and_right_and_up);
      case GestureManifold.GESTURE_SWIPE_LEFT_AND_RIGHT_AND_DOWN ->
          context.getString(R.string.title_pref_shortcut_left_and_right_and_down);
      case GestureManifold.GESTURE_SWIPE_LEFT_AND_RIGHT_AND_LEFT ->
          context.getString(R.string.title_pref_shortcut_left_and_right_and_left);
      case GestureManifold.GESTURE_SWIPE_RIGHT_AND_UP_AND_DOWN ->
          context.getString(R.string.title_pref_shortcut_right_and_up_and_down);
      case GestureManifold.GESTURE_SWIPE_RIGHT_AND_UP_AND_LEFT ->
          context.getString(R.string.title_pref_shortcut_right_and_up_and_left);
      case GestureManifold.GESTURE_SWIPE_RIGHT_AND_UP_AND_RIGHT ->
          context.getString(R.string.title_pref_shortcut_right_and_up_and_right);
      case GestureManifold.GESTURE_SWIPE_RIGHT_AND_DOWN_AND_UP ->
          context.getString(R.string.title_pref_shortcut_right_and_down_and_up);
      case GestureManifold.GESTURE_SWIPE_RIGHT_AND_DOWN_AND_LEFT ->
          context.getString(R.string.title_pref_shortcut_right_and_down_and_left);
      case GestureManifold.GESTURE_SWIPE_RIGHT_AND_DOWN_AND_RIGHT ->
          context.getString(R.string.title_pref_shortcut_right_and_down_and_right);
      case GestureManifold.GESTURE_SWIPE_RIGHT_AND_LEFT_AND_UP ->
          context.getString(R.string.title_pref_shortcut_right_and_left_and_up);
      case GestureManifold.GESTURE_SWIPE_RIGHT_AND_LEFT_AND_DOWN ->
          context.getString(R.string.title_pref_shortcut_right_and_left_and_down);
      case GestureManifold.GESTURE_SWIPE_RIGHT_AND_LEFT_AND_RIGHT ->
          context.getString(R.string.title_pref_shortcut_right_and_left_and_right);
      case GestureManifold.GESTURE_SWIPE_UP_LIFT_SWIPE_UP ->
          context.getString(R.string.title_pref_shortcut_up_lift_up);
      case GestureManifold.GESTURE_SWIPE_UP_LIFT_SWIPE_DOWN ->
          context.getString(R.string.title_pref_shortcut_up_lift_down);
      case GestureManifold.GESTURE_SWIPE_UP_LIFT_SWIPE_LEFT ->
          context.getString(R.string.title_pref_shortcut_up_lift_left);
      case GestureManifold.GESTURE_SWIPE_UP_LIFT_SWIPE_RIGHT ->
          context.getString(R.string.title_pref_shortcut_up_lift_right);
      case GestureManifold.GESTURE_SWIPE_DOWN_LIFT_SWIPE_UP ->
          context.getString(R.string.title_pref_shortcut_down_lift_up);
      case GestureManifold.GESTURE_SWIPE_DOWN_LIFT_SWIPE_DOWN ->
          context.getString(R.string.title_pref_shortcut_down_lift_down);
      case GestureManifold.GESTURE_SWIPE_DOWN_LIFT_SWIPE_LEFT ->
          context.getString(R.string.title_pref_shortcut_down_lift_left);
      case GestureManifold.GESTURE_SWIPE_DOWN_LIFT_SWIPE_RIGHT ->
          context.getString(R.string.title_pref_shortcut_down_lift_right);
      case GestureManifold.GESTURE_SWIPE_LEFT_LIFT_SWIPE_UP ->
          context.getString(R.string.title_pref_shortcut_left_lift_up);
      case GestureManifold.GESTURE_SWIPE_LEFT_LIFT_SWIPE_DOWN ->
          context.getString(R.string.title_pref_shortcut_left_lift_down);
      case GestureManifold.GESTURE_SWIPE_LEFT_LIFT_SWIPE_LEFT ->
          context.getString(R.string.title_pref_shortcut_left_lift_left);
      case GestureManifold.GESTURE_SWIPE_LEFT_LIFT_SWIPE_RIGHT ->
          context.getString(R.string.title_pref_shortcut_left_lift_right);
      case GestureManifold.GESTURE_SWIPE_RIGHT_LIFT_SWIPE_UP ->
          context.getString(R.string.title_pref_shortcut_right_lift_up);
      case GestureManifold.GESTURE_SWIPE_RIGHT_LIFT_SWIPE_DOWN ->
          context.getString(R.string.title_pref_shortcut_right_lift_down);
      case GestureManifold.GESTURE_SWIPE_RIGHT_LIFT_SWIPE_LEFT ->
          context.getString(R.string.title_pref_shortcut_right_lift_left);
      case GestureManifold.GESTURE_SWIPE_RIGHT_LIFT_SWIPE_RIGHT ->
          context.getString(R.string.title_pref_shortcut_right_lift_right);
      case GestureManifold.GESTURE_SWIPE_UP_LIFT_SWIPE_UP_AND_DOWN ->
          context.getString(R.string.title_pref_shortcut_up_lift_up_and_down);
      case GestureManifold.GESTURE_SWIPE_UP_LIFT_SWIPE_DOWN_AND_UP ->
          context.getString(R.string.title_pref_shortcut_up_lift_down_and_up);
      case GestureManifold.GESTURE_SWIPE_UP_LIFT_SWIPE_LEFT_AND_RIGHT ->
          context.getString(R.string.title_pref_shortcut_up_lift_left_and_right);
      case GestureManifold.GESTURE_SWIPE_UP_LIFT_SWIPE_RIGHT_AND_LEFT ->
          context.getString(R.string.title_pref_shortcut_up_lift_right_and_left);
      case GestureManifold.GESTURE_SWIPE_UP_LIFT_SWIPE_UP_AND_LEFT ->
          context.getString(R.string.title_pref_shortcut_up_lift_up_and_left);
      case GestureManifold.GESTURE_SWIPE_UP_LIFT_SWIPE_UP_AND_RIGHT ->
          context.getString(R.string.title_pref_shortcut_up_lift_up_and_right);
      case GestureManifold.GESTURE_SWIPE_UP_LIFT_SWIPE_DOWN_AND_LEFT ->
          context.getString(R.string.title_pref_shortcut_up_lift_down_and_left);
      case GestureManifold.GESTURE_SWIPE_UP_LIFT_SWIPE_DOWN_AND_RIGHT ->
          context.getString(R.string.title_pref_shortcut_up_lift_down_and_right);
      case GestureManifold.GESTURE_SWIPE_UP_LIFT_SWIPE_LEFT_AND_UP ->
          context.getString(R.string.title_pref_shortcut_up_lift_left_and_up);
      case GestureManifold.GESTURE_SWIPE_UP_LIFT_SWIPE_LEFT_AND_DOWN ->
          context.getString(R.string.title_pref_shortcut_up_lift_left_and_down);
      case GestureManifold.GESTURE_SWIPE_UP_LIFT_SWIPE_RIGHT_AND_UP ->
          context.getString(R.string.title_pref_shortcut_up_lift_right_and_up);
      case GestureManifold.GESTURE_SWIPE_UP_LIFT_SWIPE_RIGHT_AND_DOWN ->
          context.getString(R.string.title_pref_shortcut_up_lift_right_and_down);
      case GestureManifold.GESTURE_SWIPE_DOWN_LIFT_SWIPE_UP_AND_DOWN ->
          context.getString(R.string.title_pref_shortcut_down_lift_up_and_down);
      case GestureManifold.GESTURE_SWIPE_DOWN_LIFT_SWIPE_DOWN_AND_UP ->
          context.getString(R.string.title_pref_shortcut_down_lift_down_and_up);
      case GestureManifold.GESTURE_SWIPE_DOWN_LIFT_SWIPE_LEFT_AND_RIGHT ->
          context.getString(R.string.title_pref_shortcut_down_lift_left_and_right);
      case GestureManifold.GESTURE_SWIPE_DOWN_LIFT_SWIPE_RIGHT_AND_LEFT ->
          context.getString(R.string.title_pref_shortcut_down_lift_right_and_left);
      case GestureManifold.GESTURE_SWIPE_DOWN_LIFT_SWIPE_UP_AND_LEFT ->
          context.getString(R.string.title_pref_shortcut_down_lift_up_and_left);
      case GestureManifold.GESTURE_SWIPE_DOWN_LIFT_SWIPE_UP_AND_RIGHT ->
          context.getString(R.string.title_pref_shortcut_down_lift_up_and_right);
      case GestureManifold.GESTURE_SWIPE_DOWN_LIFT_SWIPE_DOWN_AND_LEFT ->
          context.getString(R.string.title_pref_shortcut_down_lift_down_and_left);
      case GestureManifold.GESTURE_SWIPE_DOWN_LIFT_SWIPE_DOWN_AND_RIGHT ->
          context.getString(R.string.title_pref_shortcut_down_lift_down_and_right);
      case GestureManifold.GESTURE_SWIPE_DOWN_LIFT_SWIPE_LEFT_AND_UP ->
          context.getString(R.string.title_pref_shortcut_down_lift_left_and_up);
      case GestureManifold.GESTURE_SWIPE_DOWN_LIFT_SWIPE_LEFT_AND_DOWN ->
          context.getString(R.string.title_pref_shortcut_down_lift_left_and_down);
      case GestureManifold.GESTURE_SWIPE_DOWN_LIFT_SWIPE_RIGHT_AND_UP ->
          context.getString(R.string.title_pref_shortcut_down_lift_right_and_up);
      case GestureManifold.GESTURE_SWIPE_DOWN_LIFT_SWIPE_RIGHT_AND_DOWN ->
          context.getString(R.string.title_pref_shortcut_down_lift_right_and_down);
      case GestureManifold.GESTURE_SWIPE_LEFT_LIFT_SWIPE_UP_AND_DOWN ->
          context.getString(R.string.title_pref_shortcut_left_lift_up_and_down);
      case GestureManifold.GESTURE_SWIPE_LEFT_LIFT_SWIPE_DOWN_AND_UP ->
          context.getString(R.string.title_pref_shortcut_left_lift_down_and_up);
      case GestureManifold.GESTURE_SWIPE_LEFT_LIFT_SWIPE_LEFT_AND_RIGHT ->
          context.getString(R.string.title_pref_shortcut_left_lift_left_and_right);
      case GestureManifold.GESTURE_SWIPE_LEFT_LIFT_SWIPE_RIGHT_AND_LEFT ->
          context.getString(R.string.title_pref_shortcut_left_lift_right_and_left);
      case GestureManifold.GESTURE_SWIPE_LEFT_LIFT_SWIPE_UP_AND_LEFT ->
          context.getString(R.string.title_pref_shortcut_left_lift_up_and_left);
      case GestureManifold.GESTURE_SWIPE_LEFT_LIFT_SWIPE_UP_AND_RIGHT ->
          context.getString(R.string.title_pref_shortcut_left_lift_up_and_right);
      case GestureManifold.GESTURE_SWIPE_LEFT_LIFT_SWIPE_DOWN_AND_LEFT ->
          context.getString(R.string.title_pref_shortcut_left_lift_down_and_left);
      case GestureManifold.GESTURE_SWIPE_LEFT_LIFT_SWIPE_DOWN_AND_RIGHT ->
          context.getString(R.string.title_pref_shortcut_left_lift_down_and_right);
      case GestureManifold.GESTURE_SWIPE_LEFT_LIFT_SWIPE_LEFT_AND_UP ->
          context.getString(R.string.title_pref_shortcut_left_lift_left_and_up);
      case GestureManifold.GESTURE_SWIPE_LEFT_LIFT_SWIPE_LEFT_AND_DOWN ->
          context.getString(R.string.title_pref_shortcut_left_lift_left_and_down);
      case GestureManifold.GESTURE_SWIPE_LEFT_LIFT_SWIPE_RIGHT_AND_UP ->
          context.getString(R.string.title_pref_shortcut_left_lift_right_and_up);
      case GestureManifold.GESTURE_SWIPE_LEFT_LIFT_SWIPE_RIGHT_AND_DOWN ->
          context.getString(R.string.title_pref_shortcut_left_lift_right_and_down);
      case GestureManifold.GESTURE_SWIPE_RIGHT_LIFT_SWIPE_UP_AND_DOWN ->
          context.getString(R.string.title_pref_shortcut_right_lift_up_and_down);
      case GestureManifold.GESTURE_SWIPE_RIGHT_LIFT_SWIPE_DOWN_AND_UP ->
          context.getString(R.string.title_pref_shortcut_right_lift_down_and_up);
      case GestureManifold.GESTURE_SWIPE_RIGHT_LIFT_SWIPE_LEFT_AND_RIGHT ->
          context.getString(R.string.title_pref_shortcut_right_lift_left_and_right);
      case GestureManifold.GESTURE_SWIPE_RIGHT_LIFT_SWIPE_RIGHT_AND_LEFT ->
          context.getString(R.string.title_pref_shortcut_right_lift_right_and_left);
      case GestureManifold.GESTURE_SWIPE_RIGHT_LIFT_SWIPE_UP_AND_LEFT ->
          context.getString(R.string.title_pref_shortcut_right_lift_up_and_left);
      case GestureManifold.GESTURE_SWIPE_RIGHT_LIFT_SWIPE_UP_AND_RIGHT ->
          context.getString(R.string.title_pref_shortcut_right_lift_up_and_right);
      case GestureManifold.GESTURE_SWIPE_RIGHT_LIFT_SWIPE_DOWN_AND_LEFT ->
          context.getString(R.string.title_pref_shortcut_right_lift_down_and_left);
      case GestureManifold.GESTURE_SWIPE_RIGHT_LIFT_SWIPE_DOWN_AND_RIGHT ->
          context.getString(R.string.title_pref_shortcut_right_lift_down_and_right);
      case GestureManifold.GESTURE_SWIPE_RIGHT_LIFT_SWIPE_LEFT_AND_UP ->
          context.getString(R.string.title_pref_shortcut_right_lift_left_and_up);
      case GestureManifold.GESTURE_SWIPE_RIGHT_LIFT_SWIPE_LEFT_AND_DOWN ->
          context.getString(R.string.title_pref_shortcut_right_lift_left_and_down);
      case GestureManifold.GESTURE_SWIPE_RIGHT_LIFT_SWIPE_RIGHT_AND_UP ->
          context.getString(R.string.title_pref_shortcut_right_lift_right_and_up);
      case GestureManifold.GESTURE_SWIPE_RIGHT_LIFT_SWIPE_RIGHT_AND_DOWN ->
          context.getString(R.string.title_pref_shortcut_right_lift_right_and_down);
      case GestureManifold.GESTURE_SWIPE_UP_AND_DOWN_LIFT_SWIPE_UP ->
          context.getString(R.string.title_pref_shortcut_up_and_down_lift_up);
      case GestureManifold.GESTURE_SWIPE_UP_AND_DOWN_LIFT_SWIPE_DOWN ->
          context.getString(R.string.title_pref_shortcut_up_and_down_lift_down);
      case GestureManifold.GESTURE_SWIPE_UP_AND_DOWN_LIFT_SWIPE_LEFT ->
          context.getString(R.string.title_pref_shortcut_up_and_down_lift_left);
      case GestureManifold.GESTURE_SWIPE_UP_AND_DOWN_LIFT_SWIPE_RIGHT ->
          context.getString(R.string.title_pref_shortcut_up_and_down_lift_right);
      case GestureManifold.GESTURE_SWIPE_UP_AND_DOWN_LIFT_SWIPE_UP_AND_DOWN ->
          context.getString(R.string.title_pref_shortcut_up_and_down_lift_up_and_down);
      case GestureManifold.GESTURE_SWIPE_UP_AND_DOWN_LIFT_SWIPE_DOWN_AND_UP ->
          context.getString(R.string.title_pref_shortcut_up_and_down_lift_down_and_up);
      case GestureManifold.GESTURE_SWIPE_UP_AND_DOWN_LIFT_SWIPE_LEFT_AND_RIGHT ->
          context.getString(R.string.title_pref_shortcut_up_and_down_lift_left_and_right);
      case GestureManifold.GESTURE_SWIPE_UP_AND_DOWN_LIFT_SWIPE_RIGHT_AND_LEFT ->
          context.getString(R.string.title_pref_shortcut_up_and_down_lift_right_and_left);
      case GestureManifold.GESTURE_SWIPE_UP_AND_DOWN_LIFT_SWIPE_UP_AND_LEFT ->
          context.getString(R.string.title_pref_shortcut_up_and_down_lift_up_and_left);
      case GestureManifold.GESTURE_SWIPE_UP_AND_DOWN_LIFT_SWIPE_UP_AND_RIGHT ->
          context.getString(R.string.title_pref_shortcut_up_and_down_lift_up_and_right);
      case GestureManifold.GESTURE_SWIPE_UP_AND_DOWN_LIFT_SWIPE_DOWN_AND_LEFT ->
          context.getString(R.string.title_pref_shortcut_up_and_down_lift_down_and_left);
      case GestureManifold.GESTURE_SWIPE_UP_AND_DOWN_LIFT_SWIPE_DOWN_AND_RIGHT ->
          context.getString(R.string.title_pref_shortcut_up_and_down_lift_down_and_right);
      case GestureManifold.GESTURE_SWIPE_UP_AND_DOWN_LIFT_SWIPE_LEFT_AND_UP ->
          context.getString(R.string.title_pref_shortcut_up_and_down_lift_left_and_up);
      case GestureManifold.GESTURE_SWIPE_UP_AND_DOWN_LIFT_SWIPE_LEFT_AND_DOWN ->
          context.getString(R.string.title_pref_shortcut_up_and_down_lift_left_and_down);
      case GestureManifold.GESTURE_SWIPE_UP_AND_DOWN_LIFT_SWIPE_RIGHT_AND_UP ->
          context.getString(R.string.title_pref_shortcut_up_and_down_lift_right_and_up);
      case GestureManifold.GESTURE_SWIPE_UP_AND_DOWN_LIFT_SWIPE_RIGHT_AND_DOWN ->
          context.getString(R.string.title_pref_shortcut_up_and_down_lift_right_and_down);
      case GestureManifold.GESTURE_SWIPE_DOWN_AND_UP_LIFT_SWIPE_UP ->
          context.getString(R.string.title_pref_shortcut_down_and_up_lift_up);
      case GestureManifold.GESTURE_SWIPE_DOWN_AND_UP_LIFT_SWIPE_DOWN ->
          context.getString(R.string.title_pref_shortcut_down_and_up_lift_down);
      case GestureManifold.GESTURE_SWIPE_DOWN_AND_UP_LIFT_SWIPE_LEFT ->
          context.getString(R.string.title_pref_shortcut_down_and_up_lift_left);
      case GestureManifold.GESTURE_SWIPE_DOWN_AND_UP_LIFT_SWIPE_RIGHT ->
          context.getString(R.string.title_pref_shortcut_down_and_up_lift_right);
      case GestureManifold.GESTURE_SWIPE_DOWN_AND_UP_LIFT_SWIPE_UP_AND_DOWN ->
          context.getString(R.string.title_pref_shortcut_down_and_up_lift_up_and_down);
      case GestureManifold.GESTURE_SWIPE_DOWN_AND_UP_LIFT_SWIPE_DOWN_AND_UP ->
          context.getString(R.string.title_pref_shortcut_down_and_up_lift_down_and_up);
      case GestureManifold.GESTURE_SWIPE_DOWN_AND_UP_LIFT_SWIPE_LEFT_AND_RIGHT ->
          context.getString(R.string.title_pref_shortcut_down_and_up_lift_left_and_right);
      case GestureManifold.GESTURE_SWIPE_DOWN_AND_UP_LIFT_SWIPE_RIGHT_AND_LEFT ->
          context.getString(R.string.title_pref_shortcut_down_and_up_lift_right_and_left);
      case GestureManifold.GESTURE_SWIPE_DOWN_AND_UP_LIFT_SWIPE_UP_AND_LEFT ->
          context.getString(R.string.title_pref_shortcut_down_and_up_lift_up_and_left);
      case GestureManifold.GESTURE_SWIPE_DOWN_AND_UP_LIFT_SWIPE_UP_AND_RIGHT ->
          context.getString(R.string.title_pref_shortcut_down_and_up_lift_up_and_right);
      case GestureManifold.GESTURE_SWIPE_DOWN_AND_UP_LIFT_SWIPE_DOWN_AND_LEFT ->
          context.getString(R.string.title_pref_shortcut_down_and_up_lift_down_and_left);
      case GestureManifold.GESTURE_SWIPE_DOWN_AND_UP_LIFT_SWIPE_DOWN_AND_RIGHT ->
          context.getString(R.string.title_pref_shortcut_down_and_up_lift_down_and_right);
      case GestureManifold.GESTURE_SWIPE_DOWN_AND_UP_LIFT_SWIPE_LEFT_AND_UP ->
          context.getString(R.string.title_pref_shortcut_down_and_up_lift_left_and_up);
      case GestureManifold.GESTURE_SWIPE_DOWN_AND_UP_LIFT_SWIPE_LEFT_AND_DOWN ->
          context.getString(R.string.title_pref_shortcut_down_and_up_lift_left_and_down);
      case GestureManifold.GESTURE_SWIPE_DOWN_AND_UP_LIFT_SWIPE_RIGHT_AND_UP ->
          context.getString(R.string.title_pref_shortcut_down_and_up_lift_right_and_up);
      case GestureManifold.GESTURE_SWIPE_DOWN_AND_UP_LIFT_SWIPE_RIGHT_AND_DOWN ->
          context.getString(R.string.title_pref_shortcut_down_and_up_lift_right_and_down);
      case GestureManifold.GESTURE_SWIPE_LEFT_AND_RIGHT_LIFT_SWIPE_UP ->
          context.getString(R.string.title_pref_shortcut_left_and_right_lift_up);
      case GestureManifold.GESTURE_SWIPE_LEFT_AND_RIGHT_LIFT_SWIPE_DOWN ->
          context.getString(R.string.title_pref_shortcut_left_and_right_lift_down);
      case GestureManifold.GESTURE_SWIPE_LEFT_AND_RIGHT_LIFT_SWIPE_LEFT ->
          context.getString(R.string.title_pref_shortcut_left_and_right_lift_left);
      case GestureManifold.GESTURE_SWIPE_LEFT_AND_RIGHT_LIFT_SWIPE_RIGHT ->
          context.getString(R.string.title_pref_shortcut_left_and_right_lift_right);
      case GestureManifold.GESTURE_SWIPE_LEFT_AND_RIGHT_LIFT_SWIPE_UP_AND_DOWN ->
          context.getString(R.string.title_pref_shortcut_left_and_right_lift_up_and_down);
      case GestureManifold.GESTURE_SWIPE_LEFT_AND_RIGHT_LIFT_SWIPE_DOWN_AND_UP ->
          context.getString(R.string.title_pref_shortcut_left_and_right_lift_down_and_up);
      case GestureManifold.GESTURE_SWIPE_LEFT_AND_RIGHT_LIFT_SWIPE_LEFT_AND_RIGHT ->
          context.getString(R.string.title_pref_shortcut_left_and_right_lift_left_and_right);
      case GestureManifold.GESTURE_SWIPE_LEFT_AND_RIGHT_LIFT_SWIPE_RIGHT_AND_LEFT ->
          context.getString(R.string.title_pref_shortcut_left_and_right_lift_right_and_left);
      case GestureManifold.GESTURE_SWIPE_LEFT_AND_RIGHT_LIFT_SWIPE_UP_AND_LEFT ->
          context.getString(R.string.title_pref_shortcut_left_and_right_lift_up_and_left);
      case GestureManifold.GESTURE_SWIPE_LEFT_AND_RIGHT_LIFT_SWIPE_UP_AND_RIGHT ->
          context.getString(R.string.title_pref_shortcut_left_and_right_lift_up_and_right);
      case GestureManifold.GESTURE_SWIPE_LEFT_AND_RIGHT_LIFT_SWIPE_DOWN_AND_LEFT ->
          context.getString(R.string.title_pref_shortcut_left_and_right_lift_down_and_left);
      case GestureManifold.GESTURE_SWIPE_LEFT_AND_RIGHT_LIFT_SWIPE_DOWN_AND_RIGHT ->
          context.getString(R.string.title_pref_shortcut_left_and_right_lift_down_and_right);
      case GestureManifold.GESTURE_SWIPE_LEFT_AND_RIGHT_LIFT_SWIPE_LEFT_AND_UP ->
          context.getString(R.string.title_pref_shortcut_left_and_right_lift_left_and_up);
      case GestureManifold.GESTURE_SWIPE_LEFT_AND_RIGHT_LIFT_SWIPE_LEFT_AND_DOWN ->
          context.getString(R.string.title_pref_shortcut_left_and_right_lift_left_and_down);
      case GestureManifold.GESTURE_SWIPE_LEFT_AND_RIGHT_LIFT_SWIPE_RIGHT_AND_UP ->
          context.getString(R.string.title_pref_shortcut_left_and_right_lift_right_and_up);
      case GestureManifold.GESTURE_SWIPE_LEFT_AND_RIGHT_LIFT_SWIPE_RIGHT_AND_DOWN ->
          context.getString(R.string.title_pref_shortcut_left_and_right_lift_right_and_down);
      case GestureManifold.GESTURE_SWIPE_RIGHT_AND_LEFT_LIFT_SWIPE_UP ->
          context.getString(R.string.title_pref_shortcut_right_and_left_lift_up);
      case GestureManifold.GESTURE_SWIPE_RIGHT_AND_LEFT_LIFT_SWIPE_DOWN ->
          context.getString(R.string.title_pref_shortcut_right_and_left_lift_down);
      case GestureManifold.GESTURE_SWIPE_RIGHT_AND_LEFT_LIFT_SWIPE_LEFT ->
          context.getString(R.string.title_pref_shortcut_right_and_left_lift_left);
      case GestureManifold.GESTURE_SWIPE_RIGHT_AND_LEFT_LIFT_SWIPE_RIGHT ->
          context.getString(R.string.title_pref_shortcut_right_and_left_lift_right);
      case GestureManifold.GESTURE_SWIPE_RIGHT_AND_LEFT_LIFT_SWIPE_UP_AND_DOWN ->
          context.getString(R.string.title_pref_shortcut_right_and_left_lift_up_and_down);
      case GestureManifold.GESTURE_SWIPE_RIGHT_AND_LEFT_LIFT_SWIPE_DOWN_AND_UP ->
          context.getString(R.string.title_pref_shortcut_right_and_left_lift_down_and_up);
      case GestureManifold.GESTURE_SWIPE_RIGHT_AND_LEFT_LIFT_SWIPE_LEFT_AND_RIGHT ->
          context.getString(R.string.title_pref_shortcut_right_and_left_lift_left_and_right);
      case GestureManifold.GESTURE_SWIPE_RIGHT_AND_LEFT_LIFT_SWIPE_RIGHT_AND_LEFT ->
          context.getString(R.string.title_pref_shortcut_right_and_left_lift_right_and_left);
      case GestureManifold.GESTURE_SWIPE_RIGHT_AND_LEFT_LIFT_SWIPE_UP_AND_LEFT ->
          context.getString(R.string.title_pref_shortcut_right_and_left_lift_up_and_left);
      case GestureManifold.GESTURE_SWIPE_RIGHT_AND_LEFT_LIFT_SWIPE_UP_AND_RIGHT ->
          context.getString(R.string.title_pref_shortcut_right_and_left_lift_up_and_right);
      case GestureManifold.GESTURE_SWIPE_RIGHT_AND_LEFT_LIFT_SWIPE_DOWN_AND_LEFT ->
          context.getString(R.string.title_pref_shortcut_right_and_left_lift_down_and_left);
      case GestureManifold.GESTURE_SWIPE_RIGHT_AND_LEFT_LIFT_SWIPE_DOWN_AND_RIGHT ->
          context.getString(R.string.title_pref_shortcut_right_and_left_lift_down_and_right);
      case GestureManifold.GESTURE_SWIPE_RIGHT_AND_LEFT_LIFT_SWIPE_LEFT_AND_UP ->
          context.getString(R.string.title_pref_shortcut_right_and_left_lift_left_and_up);
      case GestureManifold.GESTURE_SWIPE_RIGHT_AND_LEFT_LIFT_SWIPE_LEFT_AND_DOWN ->
          context.getString(R.string.title_pref_shortcut_right_and_left_lift_left_and_down);
      case GestureManifold.GESTURE_SWIPE_RIGHT_AND_LEFT_LIFT_SWIPE_RIGHT_AND_UP ->
          context.getString(R.string.title_pref_shortcut_right_and_left_lift_right_and_up);
      case GestureManifold.GESTURE_SWIPE_RIGHT_AND_LEFT_LIFT_SWIPE_RIGHT_AND_DOWN ->
          context.getString(R.string.title_pref_shortcut_right_and_left_lift_right_and_down);
      case GestureManifold.GESTURE_SWIPE_UP_AND_LEFT_LIFT_SWIPE_UP ->
          context.getString(R.string.title_pref_shortcut_up_and_left_lift_up);
      case GestureManifold.GESTURE_SWIPE_UP_AND_LEFT_LIFT_SWIPE_DOWN ->
          context.getString(R.string.title_pref_shortcut_up_and_left_lift_down);
      case GestureManifold.GESTURE_SWIPE_UP_AND_LEFT_LIFT_SWIPE_LEFT ->
          context.getString(R.string.title_pref_shortcut_up_and_left_lift_left);
      case GestureManifold.GESTURE_SWIPE_UP_AND_LEFT_LIFT_SWIPE_RIGHT ->
          context.getString(R.string.title_pref_shortcut_up_and_left_lift_right);
      case GestureManifold.GESTURE_SWIPE_UP_AND_LEFT_LIFT_SWIPE_UP_AND_DOWN ->
          context.getString(R.string.title_pref_shortcut_up_and_left_lift_up_and_down);
      case GestureManifold.GESTURE_SWIPE_UP_AND_LEFT_LIFT_SWIPE_DOWN_AND_UP ->
          context.getString(R.string.title_pref_shortcut_up_and_left_lift_down_and_up);
      case GestureManifold.GESTURE_SWIPE_UP_AND_LEFT_LIFT_SWIPE_LEFT_AND_RIGHT ->
          context.getString(R.string.title_pref_shortcut_up_and_left_lift_left_and_right);
      case GestureManifold.GESTURE_SWIPE_UP_AND_LEFT_LIFT_SWIPE_RIGHT_AND_LEFT ->
          context.getString(R.string.title_pref_shortcut_up_and_left_lift_right_and_left);
      case GestureManifold.GESTURE_SWIPE_UP_AND_LEFT_LIFT_SWIPE_UP_AND_LEFT ->
          context.getString(R.string.title_pref_shortcut_up_and_left_lift_up_and_left);
      case GestureManifold.GESTURE_SWIPE_UP_AND_LEFT_LIFT_SWIPE_UP_AND_RIGHT ->
          context.getString(R.string.title_pref_shortcut_up_and_left_lift_up_and_right);
      case GestureManifold.GESTURE_SWIPE_UP_AND_LEFT_LIFT_SWIPE_DOWN_AND_LEFT ->
          context.getString(R.string.title_pref_shortcut_up_and_left_lift_down_and_left);
      case GestureManifold.GESTURE_SWIPE_UP_AND_LEFT_LIFT_SWIPE_DOWN_AND_RIGHT ->
          context.getString(R.string.title_pref_shortcut_up_and_left_lift_down_and_right);
      case GestureManifold.GESTURE_SWIPE_UP_AND_LEFT_LIFT_SWIPE_LEFT_AND_UP ->
          context.getString(R.string.title_pref_shortcut_up_and_left_lift_left_and_up);
      case GestureManifold.GESTURE_SWIPE_UP_AND_LEFT_LIFT_SWIPE_LEFT_AND_DOWN ->
          context.getString(R.string.title_pref_shortcut_up_and_left_lift_left_and_down);
      case GestureManifold.GESTURE_SWIPE_UP_AND_LEFT_LIFT_SWIPE_RIGHT_AND_UP ->
          context.getString(R.string.title_pref_shortcut_up_and_left_lift_right_and_up);
      case GestureManifold.GESTURE_SWIPE_UP_AND_LEFT_LIFT_SWIPE_RIGHT_AND_DOWN ->
          context.getString(R.string.title_pref_shortcut_up_and_left_lift_right_and_down);
      case GestureManifold.GESTURE_SWIPE_UP_AND_RIGHT_LIFT_SWIPE_UP ->
          context.getString(R.string.title_pref_shortcut_up_and_right_lift_up);
      case GestureManifold.GESTURE_SWIPE_UP_AND_RIGHT_LIFT_SWIPE_DOWN ->
          context.getString(R.string.title_pref_shortcut_up_and_right_lift_down);
      case GestureManifold.GESTURE_SWIPE_UP_AND_RIGHT_LIFT_SWIPE_LEFT ->
          context.getString(R.string.title_pref_shortcut_up_and_right_lift_left);
      case GestureManifold.GESTURE_SWIPE_UP_AND_RIGHT_LIFT_SWIPE_RIGHT ->
          context.getString(R.string.title_pref_shortcut_up_and_right_lift_right);
      case GestureManifold.GESTURE_SWIPE_UP_AND_RIGHT_LIFT_SWIPE_UP_AND_DOWN ->
          context.getString(R.string.title_pref_shortcut_up_and_right_lift_up_and_down);
      case GestureManifold.GESTURE_SWIPE_UP_AND_RIGHT_LIFT_SWIPE_DOWN_AND_UP ->
          context.getString(R.string.title_pref_shortcut_up_and_right_lift_down_and_up);
      case GestureManifold.GESTURE_SWIPE_UP_AND_RIGHT_LIFT_SWIPE_LEFT_AND_RIGHT ->
          context.getString(R.string.title_pref_shortcut_up_and_right_lift_left_and_right);
      case GestureManifold.GESTURE_SWIPE_UP_AND_RIGHT_LIFT_SWIPE_RIGHT_AND_LEFT ->
          context.getString(R.string.title_pref_shortcut_up_and_right_lift_right_and_left);
      case GestureManifold.GESTURE_SWIPE_UP_AND_RIGHT_LIFT_SWIPE_UP_AND_LEFT ->
          context.getString(R.string.title_pref_shortcut_up_and_right_lift_up_and_left);
      case GestureManifold.GESTURE_SWIPE_UP_AND_RIGHT_LIFT_SWIPE_UP_AND_RIGHT ->
          context.getString(R.string.title_pref_shortcut_up_and_right_lift_up_and_right);
      case GestureManifold.GESTURE_SWIPE_UP_AND_RIGHT_LIFT_SWIPE_DOWN_AND_LEFT ->
          context.getString(R.string.title_pref_shortcut_up_and_right_lift_down_and_left);
      case GestureManifold.GESTURE_SWIPE_UP_AND_RIGHT_LIFT_SWIPE_DOWN_AND_RIGHT ->
          context.getString(R.string.title_pref_shortcut_up_and_right_lift_down_and_right);
      case GestureManifold.GESTURE_SWIPE_UP_AND_RIGHT_LIFT_SWIPE_LEFT_AND_UP ->
          context.getString(R.string.title_pref_shortcut_up_and_right_lift_left_and_up);
      case GestureManifold.GESTURE_SWIPE_UP_AND_RIGHT_LIFT_SWIPE_LEFT_AND_DOWN ->
          context.getString(R.string.title_pref_shortcut_up_and_right_lift_left_and_down);
      case GestureManifold.GESTURE_SWIPE_UP_AND_RIGHT_LIFT_SWIPE_RIGHT_AND_UP ->
          context.getString(R.string.title_pref_shortcut_up_and_right_lift_right_and_up);
      case GestureManifold.GESTURE_SWIPE_UP_AND_RIGHT_LIFT_SWIPE_RIGHT_AND_DOWN ->
          context.getString(R.string.title_pref_shortcut_up_and_right_lift_right_and_down);
      case GestureManifold.GESTURE_SWIPE_DOWN_AND_LEFT_LIFT_SWIPE_UP ->
          context.getString(R.string.title_pref_shortcut_down_and_left_lift_up);
      case GestureManifold.GESTURE_SWIPE_DOWN_AND_LEFT_LIFT_SWIPE_DOWN ->
          context.getString(R.string.title_pref_shortcut_down_and_left_lift_down);
      case GestureManifold.GESTURE_SWIPE_DOWN_AND_LEFT_LIFT_SWIPE_LEFT ->
          context.getString(R.string.title_pref_shortcut_down_and_left_lift_left);
      case GestureManifold.GESTURE_SWIPE_DOWN_AND_LEFT_LIFT_SWIPE_RIGHT ->
          context.getString(R.string.title_pref_shortcut_down_and_left_lift_right);
      case GestureManifold.GESTURE_SWIPE_DOWN_AND_LEFT_LIFT_SWIPE_UP_AND_DOWN ->
          context.getString(R.string.title_pref_shortcut_down_and_left_lift_up_and_down);
      case GestureManifold.GESTURE_SWIPE_DOWN_AND_LEFT_LIFT_SWIPE_DOWN_AND_UP ->
          context.getString(R.string.title_pref_shortcut_down_and_left_lift_down_and_up);
      case GestureManifold.GESTURE_SWIPE_DOWN_AND_LEFT_LIFT_SWIPE_LEFT_AND_RIGHT ->
          context.getString(R.string.title_pref_shortcut_down_and_left_lift_left_and_right);
      case GestureManifold.GESTURE_SWIPE_DOWN_AND_LEFT_LIFT_SWIPE_RIGHT_AND_LEFT ->
          context.getString(R.string.title_pref_shortcut_down_and_left_lift_right_and_left);
      case GestureManifold.GESTURE_SWIPE_DOWN_AND_LEFT_LIFT_SWIPE_UP_AND_LEFT ->
          context.getString(R.string.title_pref_shortcut_down_and_left_lift_up_and_left);
      case GestureManifold.GESTURE_SWIPE_DOWN_AND_LEFT_LIFT_SWIPE_UP_AND_RIGHT ->
          context.getString(R.string.title_pref_shortcut_down_and_left_lift_up_and_right);
      case GestureManifold.GESTURE_SWIPE_DOWN_AND_LEFT_LIFT_SWIPE_DOWN_AND_LEFT ->
          context.getString(R.string.title_pref_shortcut_down_and_left_lift_down_and_left);
      case GestureManifold.GESTURE_SWIPE_DOWN_AND_LEFT_LIFT_SWIPE_DOWN_AND_RIGHT ->
          context.getString(R.string.title_pref_shortcut_down_and_left_lift_down_and_right);
      case GestureManifold.GESTURE_SWIPE_DOWN_AND_LEFT_LIFT_SWIPE_LEFT_AND_UP ->
          context.getString(R.string.title_pref_shortcut_down_and_left_lift_left_and_up);
      case GestureManifold.GESTURE_SWIPE_DOWN_AND_LEFT_LIFT_SWIPE_LEFT_AND_DOWN ->
          context.getString(R.string.title_pref_shortcut_down_and_left_lift_left_and_down);
      case GestureManifold.GESTURE_SWIPE_DOWN_AND_LEFT_LIFT_SWIPE_RIGHT_AND_UP ->
          context.getString(R.string.title_pref_shortcut_down_and_left_lift_right_and_up);
      case GestureManifold.GESTURE_SWIPE_DOWN_AND_LEFT_LIFT_SWIPE_RIGHT_AND_DOWN ->
          context.getString(R.string.title_pref_shortcut_down_and_left_lift_right_and_down);
      case GestureManifold.GESTURE_SWIPE_DOWN_AND_RIGHT_LIFT_SWIPE_UP ->
          context.getString(R.string.title_pref_shortcut_down_and_right_lift_up);
      case GestureManifold.GESTURE_SWIPE_DOWN_AND_RIGHT_LIFT_SWIPE_DOWN ->
          context.getString(R.string.title_pref_shortcut_down_and_right_lift_down);
      case GestureManifold.GESTURE_SWIPE_DOWN_AND_RIGHT_LIFT_SWIPE_LEFT ->
          context.getString(R.string.title_pref_shortcut_down_and_right_lift_left);
      case GestureManifold.GESTURE_SWIPE_DOWN_AND_RIGHT_LIFT_SWIPE_RIGHT ->
          context.getString(R.string.title_pref_shortcut_down_and_right_lift_right);
      case GestureManifold.GESTURE_SWIPE_DOWN_AND_RIGHT_LIFT_SWIPE_UP_AND_DOWN ->
          context.getString(R.string.title_pref_shortcut_down_and_right_lift_up_and_down);
      case GestureManifold.GESTURE_SWIPE_DOWN_AND_RIGHT_LIFT_SWIPE_DOWN_AND_UP ->
          context.getString(R.string.title_pref_shortcut_down_and_right_lift_down_and_up);
      case GestureManifold.GESTURE_SWIPE_DOWN_AND_RIGHT_LIFT_SWIPE_LEFT_AND_RIGHT ->
          context.getString(R.string.title_pref_shortcut_down_and_right_lift_left_and_right);
      case GestureManifold.GESTURE_SWIPE_DOWN_AND_RIGHT_LIFT_SWIPE_RIGHT_AND_LEFT ->
          context.getString(R.string.title_pref_shortcut_down_and_right_lift_right_and_left);
      case GestureManifold.GESTURE_SWIPE_DOWN_AND_RIGHT_LIFT_SWIPE_UP_AND_LEFT ->
          context.getString(R.string.title_pref_shortcut_down_and_right_lift_up_and_left);
      case GestureManifold.GESTURE_SWIPE_DOWN_AND_RIGHT_LIFT_SWIPE_UP_AND_RIGHT ->
          context.getString(R.string.title_pref_shortcut_down_and_right_lift_up_and_right);
      case GestureManifold.GESTURE_SWIPE_DOWN_AND_RIGHT_LIFT_SWIPE_DOWN_AND_LEFT ->
          context.getString(R.string.title_pref_shortcut_down_and_right_lift_down_and_left);
      case GestureManifold.GESTURE_SWIPE_DOWN_AND_RIGHT_LIFT_SWIPE_DOWN_AND_RIGHT ->
          context.getString(R.string.title_pref_shortcut_down_and_right_lift_down_and_right);
      case GestureManifold.GESTURE_SWIPE_DOWN_AND_RIGHT_LIFT_SWIPE_LEFT_AND_UP ->
          context.getString(R.string.title_pref_shortcut_down_and_right_lift_left_and_up);
      case GestureManifold.GESTURE_SWIPE_DOWN_AND_RIGHT_LIFT_SWIPE_LEFT_AND_DOWN ->
          context.getString(R.string.title_pref_shortcut_down_and_right_lift_left_and_down);
      case GestureManifold.GESTURE_SWIPE_DOWN_AND_RIGHT_LIFT_SWIPE_RIGHT_AND_UP ->
          context.getString(R.string.title_pref_shortcut_down_and_right_lift_right_and_up);
      case GestureManifold.GESTURE_SWIPE_DOWN_AND_RIGHT_LIFT_SWIPE_RIGHT_AND_DOWN ->
          context.getString(R.string.title_pref_shortcut_down_and_right_lift_right_and_down);
      case GestureManifold.GESTURE_SWIPE_LEFT_AND_UP_LIFT_SWIPE_UP ->
          context.getString(R.string.title_pref_shortcut_left_and_up_lift_up);
      case GestureManifold.GESTURE_SWIPE_LEFT_AND_UP_LIFT_SWIPE_DOWN ->
          context.getString(R.string.title_pref_shortcut_left_and_up_lift_down);
      case GestureManifold.GESTURE_SWIPE_LEFT_AND_UP_LIFT_SWIPE_LEFT ->
          context.getString(R.string.title_pref_shortcut_left_and_up_lift_left);
      case GestureManifold.GESTURE_SWIPE_LEFT_AND_UP_LIFT_SWIPE_RIGHT ->
          context.getString(R.string.title_pref_shortcut_left_and_up_lift_right);
      case GestureManifold.GESTURE_SWIPE_LEFT_AND_UP_LIFT_SWIPE_UP_AND_DOWN ->
          context.getString(R.string.title_pref_shortcut_left_and_up_lift_up_and_down);
      case GestureManifold.GESTURE_SWIPE_LEFT_AND_UP_LIFT_SWIPE_DOWN_AND_UP ->
          context.getString(R.string.title_pref_shortcut_left_and_up_lift_down_and_up);
      case GestureManifold.GESTURE_SWIPE_LEFT_AND_UP_LIFT_SWIPE_LEFT_AND_RIGHT ->
          context.getString(R.string.title_pref_shortcut_left_and_up_lift_left_and_right);
      case GestureManifold.GESTURE_SWIPE_LEFT_AND_UP_LIFT_SWIPE_RIGHT_AND_LEFT ->
          context.getString(R.string.title_pref_shortcut_left_and_up_lift_right_and_left);
      case GestureManifold.GESTURE_SWIPE_LEFT_AND_UP_LIFT_SWIPE_UP_AND_LEFT ->
          context.getString(R.string.title_pref_shortcut_left_and_up_lift_up_and_left);
      case GestureManifold.GESTURE_SWIPE_LEFT_AND_UP_LIFT_SWIPE_UP_AND_RIGHT ->
          context.getString(R.string.title_pref_shortcut_left_and_up_lift_up_and_right);
      case GestureManifold.GESTURE_SWIPE_LEFT_AND_UP_LIFT_SWIPE_DOWN_AND_LEFT ->
          context.getString(R.string.title_pref_shortcut_left_and_up_lift_down_and_left);
      case GestureManifold.GESTURE_SWIPE_LEFT_AND_UP_LIFT_SWIPE_DOWN_AND_RIGHT ->
          context.getString(R.string.title_pref_shortcut_left_and_up_lift_down_and_right);
      case GestureManifold.GESTURE_SWIPE_LEFT_AND_UP_LIFT_SWIPE_LEFT_AND_UP ->
          context.getString(R.string.title_pref_shortcut_left_and_up_lift_left_and_up);
      case GestureManifold.GESTURE_SWIPE_LEFT_AND_UP_LIFT_SWIPE_LEFT_AND_DOWN ->
          context.getString(R.string.title_pref_shortcut_left_and_up_lift_left_and_down);
      case GestureManifold.GESTURE_SWIPE_LEFT_AND_UP_LIFT_SWIPE_RIGHT_AND_UP ->
          context.getString(R.string.title_pref_shortcut_left_and_up_lift_right_and_up);
      case GestureManifold.GESTURE_SWIPE_LEFT_AND_UP_LIFT_SWIPE_RIGHT_AND_DOWN ->
          context.getString(R.string.title_pref_shortcut_left_and_up_lift_right_and_down);
      case GestureManifold.GESTURE_SWIPE_LEFT_AND_DOWN_LIFT_SWIPE_UP ->
          context.getString(R.string.title_pref_shortcut_left_and_down_lift_up);
      case GestureManifold.GESTURE_SWIPE_LEFT_AND_DOWN_LIFT_SWIPE_DOWN ->
          context.getString(R.string.title_pref_shortcut_left_and_down_lift_down);
      case GestureManifold.GESTURE_SWIPE_LEFT_AND_DOWN_LIFT_SWIPE_LEFT ->
          context.getString(R.string.title_pref_shortcut_left_and_down_lift_left);
      case GestureManifold.GESTURE_SWIPE_LEFT_AND_DOWN_LIFT_SWIPE_RIGHT ->
          context.getString(R.string.title_pref_shortcut_left_and_down_lift_right);
      case GestureManifold.GESTURE_SWIPE_LEFT_AND_DOWN_LIFT_SWIPE_UP_AND_DOWN ->
          context.getString(R.string.title_pref_shortcut_left_and_down_lift_up_and_down);
      case GestureManifold.GESTURE_SWIPE_LEFT_AND_DOWN_LIFT_SWIPE_DOWN_AND_UP ->
          context.getString(R.string.title_pref_shortcut_left_and_down_lift_down_and_up);
      case GestureManifold.GESTURE_SWIPE_LEFT_AND_DOWN_LIFT_SWIPE_LEFT_AND_RIGHT ->
          context.getString(R.string.title_pref_shortcut_left_and_down_lift_left_and_right);
      case GestureManifold.GESTURE_SWIPE_LEFT_AND_DOWN_LIFT_SWIPE_RIGHT_AND_LEFT ->
          context.getString(R.string.title_pref_shortcut_left_and_down_lift_right_and_left);
      case GestureManifold.GESTURE_SWIPE_LEFT_AND_DOWN_LIFT_SWIPE_UP_AND_LEFT ->
          context.getString(R.string.title_pref_shortcut_left_and_down_lift_up_and_left);
      case GestureManifold.GESTURE_SWIPE_LEFT_AND_DOWN_LIFT_SWIPE_UP_AND_RIGHT ->
          context.getString(R.string.title_pref_shortcut_left_and_down_lift_up_and_right);
      case GestureManifold.GESTURE_SWIPE_LEFT_AND_DOWN_LIFT_SWIPE_DOWN_AND_LEFT ->
          context.getString(R.string.title_pref_shortcut_left_and_down_lift_down_and_left);
      case GestureManifold.GESTURE_SWIPE_LEFT_AND_DOWN_LIFT_SWIPE_DOWN_AND_RIGHT ->
          context.getString(R.string.title_pref_shortcut_left_and_down_lift_down_and_right);
      case GestureManifold.GESTURE_SWIPE_LEFT_AND_DOWN_LIFT_SWIPE_LEFT_AND_UP ->
          context.getString(R.string.title_pref_shortcut_left_and_down_lift_left_and_up);
      case GestureManifold.GESTURE_SWIPE_LEFT_AND_DOWN_LIFT_SWIPE_LEFT_AND_DOWN ->
          context.getString(R.string.title_pref_shortcut_left_and_down_lift_left_and_down);
      case GestureManifold.GESTURE_SWIPE_LEFT_AND_DOWN_LIFT_SWIPE_RIGHT_AND_UP ->
          context.getString(R.string.title_pref_shortcut_left_and_down_lift_right_and_up);
      case GestureManifold.GESTURE_SWIPE_LEFT_AND_DOWN_LIFT_SWIPE_RIGHT_AND_DOWN ->
          context.getString(R.string.title_pref_shortcut_left_and_down_lift_right_and_down);
      case GestureManifold.GESTURE_SWIPE_RIGHT_AND_UP_LIFT_SWIPE_UP ->
          context.getString(R.string.title_pref_shortcut_right_and_up_lift_up);
      case GestureManifold.GESTURE_SWIPE_RIGHT_AND_UP_LIFT_SWIPE_DOWN ->
          context.getString(R.string.title_pref_shortcut_right_and_up_lift_down);
      case GestureManifold.GESTURE_SWIPE_RIGHT_AND_UP_LIFT_SWIPE_LEFT ->
          context.getString(R.string.title_pref_shortcut_right_and_up_lift_left);
      case GestureManifold.GESTURE_SWIPE_RIGHT_AND_UP_LIFT_SWIPE_RIGHT ->
          context.getString(R.string.title_pref_shortcut_right_and_up_lift_right);
      case GestureManifold.GESTURE_SWIPE_RIGHT_AND_UP_LIFT_SWIPE_UP_AND_DOWN ->
          context.getString(R.string.title_pref_shortcut_right_and_up_lift_up_and_down);
      case GestureManifold.GESTURE_SWIPE_RIGHT_AND_UP_LIFT_SWIPE_DOWN_AND_UP ->
          context.getString(R.string.title_pref_shortcut_right_and_up_lift_down_and_up);
      case GestureManifold.GESTURE_SWIPE_RIGHT_AND_UP_LIFT_SWIPE_LEFT_AND_RIGHT ->
          context.getString(R.string.title_pref_shortcut_right_and_up_lift_left_and_right);
      case GestureManifold.GESTURE_SWIPE_RIGHT_AND_UP_LIFT_SWIPE_RIGHT_AND_LEFT ->
          context.getString(R.string.title_pref_shortcut_right_and_up_lift_right_and_left);
      case GestureManifold.GESTURE_SWIPE_RIGHT_AND_UP_LIFT_SWIPE_UP_AND_LEFT ->
          context.getString(R.string.title_pref_shortcut_right_and_up_lift_up_and_left);
      case GestureManifold.GESTURE_SWIPE_RIGHT_AND_UP_LIFT_SWIPE_UP_AND_RIGHT ->
          context.getString(R.string.title_pref_shortcut_right_and_up_lift_up_and_right);
      case GestureManifold.GESTURE_SWIPE_RIGHT_AND_UP_LIFT_SWIPE_DOWN_AND_LEFT ->
          context.getString(R.string.title_pref_shortcut_right_and_up_lift_down_and_left);
      case GestureManifold.GESTURE_SWIPE_RIGHT_AND_UP_LIFT_SWIPE_DOWN_AND_RIGHT ->
          context.getString(R.string.title_pref_shortcut_right_and_up_lift_down_and_right);
      case GestureManifold.GESTURE_SWIPE_RIGHT_AND_UP_LIFT_SWIPE_LEFT_AND_UP ->
          context.getString(R.string.title_pref_shortcut_right_and_up_lift_left_and_up);
      case GestureManifold.GESTURE_SWIPE_RIGHT_AND_UP_LIFT_SWIPE_LEFT_AND_DOWN ->
          context.getString(R.string.title_pref_shortcut_right_and_up_lift_left_and_down);
      case GestureManifold.GESTURE_SWIPE_RIGHT_AND_UP_LIFT_SWIPE_RIGHT_AND_UP ->
          context.getString(R.string.title_pref_shortcut_right_and_up_lift_right_and_up);
      case GestureManifold.GESTURE_SWIPE_RIGHT_AND_UP_LIFT_SWIPE_RIGHT_AND_DOWN ->
          context.getString(R.string.title_pref_shortcut_right_and_up_lift_right_and_down);
      case GestureManifold.GESTURE_SWIPE_RIGHT_AND_DOWN_LIFT_SWIPE_UP ->
          context.getString(R.string.title_pref_shortcut_right_and_down_lift_up);
      case GestureManifold.GESTURE_SWIPE_RIGHT_AND_DOWN_LIFT_SWIPE_DOWN ->
          context.getString(R.string.title_pref_shortcut_right_and_down_lift_down);
      case GestureManifold.GESTURE_SWIPE_RIGHT_AND_DOWN_LIFT_SWIPE_LEFT ->
          context.getString(R.string.title_pref_shortcut_right_and_down_lift_left);
      case GestureManifold.GESTURE_SWIPE_RIGHT_AND_DOWN_LIFT_SWIPE_RIGHT ->
          context.getString(R.string.title_pref_shortcut_right_and_down_lift_right);
      case GestureManifold.GESTURE_SWIPE_RIGHT_AND_DOWN_LIFT_SWIPE_UP_AND_DOWN ->
          context.getString(R.string.title_pref_shortcut_right_and_down_lift_up_and_down);
      case GestureManifold.GESTURE_SWIPE_RIGHT_AND_DOWN_LIFT_SWIPE_DOWN_AND_UP ->
          context.getString(R.string.title_pref_shortcut_right_and_down_lift_down_and_up);
      case GestureManifold.GESTURE_SWIPE_RIGHT_AND_DOWN_LIFT_SWIPE_LEFT_AND_RIGHT ->
          context.getString(R.string.title_pref_shortcut_right_and_down_lift_left_and_right);
      case GestureManifold.GESTURE_SWIPE_RIGHT_AND_DOWN_LIFT_SWIPE_RIGHT_AND_LEFT ->
          context.getString(R.string.title_pref_shortcut_right_and_down_lift_right_and_left);
      case GestureManifold.GESTURE_SWIPE_RIGHT_AND_DOWN_LIFT_SWIPE_UP_AND_LEFT ->
          context.getString(R.string.title_pref_shortcut_right_and_down_lift_up_and_left);
      case GestureManifold.GESTURE_SWIPE_RIGHT_AND_DOWN_LIFT_SWIPE_UP_AND_RIGHT ->
          context.getString(R.string.title_pref_shortcut_right_and_down_lift_up_and_right);
      case GestureManifold.GESTURE_SWIPE_RIGHT_AND_DOWN_LIFT_SWIPE_DOWN_AND_LEFT ->
          context.getString(R.string.title_pref_shortcut_right_and_down_lift_down_and_left);
      case GestureManifold.GESTURE_SWIPE_RIGHT_AND_DOWN_LIFT_SWIPE_DOWN_AND_RIGHT ->
          context.getString(R.string.title_pref_shortcut_right_and_down_lift_down_and_right);
      case GestureManifold.GESTURE_SWIPE_RIGHT_AND_DOWN_LIFT_SWIPE_LEFT_AND_UP ->
          context.getString(R.string.title_pref_shortcut_right_and_down_lift_left_and_up);
      case GestureManifold.GESTURE_SWIPE_RIGHT_AND_DOWN_LIFT_SWIPE_LEFT_AND_DOWN ->
          context.getString(R.string.title_pref_shortcut_right_and_down_lift_left_and_down);
      case GestureManifold.GESTURE_SWIPE_RIGHT_AND_DOWN_LIFT_SWIPE_RIGHT_AND_UP ->
          context.getString(R.string.title_pref_shortcut_right_and_down_lift_right_and_up);
      case GestureManifold.GESTURE_SWIPE_RIGHT_AND_DOWN_LIFT_SWIPE_RIGHT_AND_DOWN ->
          context.getString(R.string.title_pref_shortcut_right_and_down_lift_right_and_down);
      case GestureManifold.GESTURE_HOLD_1_FINGER_TAP ->
          context.getString(R.string.title_pref_shortcut_hold_1finger_1tap);
      case GestureManifold.GESTURE_HOLD_1_FINGER_DOUBLE_TAP ->
          context.getString(R.string.title_pref_shortcut_hold_1finger_2tap);
      case GestureManifold.GESTURE_HOLD_1_FINGER_TRIPLE_TAP ->
          context.getString(R.string.title_pref_shortcut_hold_1finger_3tap);
      case GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_UP ->
          context.getString(R.string.title_pref_shortcut_hold_1finger_swipe_up);
      case GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_DOWN ->
          context.getString(R.string.title_pref_shortcut_hold_1finger_swipe_down);
      case GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_LEFT ->
          context.getString(R.string.title_pref_shortcut_hold_1finger_swipe_left);
      case GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_RIGHT ->
          context.getString(R.string.title_pref_shortcut_hold_1finger_swipe_right);
      case GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_UP_AND_DOWN ->
          context.getString(R.string.title_pref_shortcut_hold_1finger_swipe_up_and_down);
      case GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_DOWN_AND_UP ->
          context.getString(R.string.title_pref_shortcut_hold_1finger_swipe_down_and_up);
      case GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_LEFT_AND_RIGHT ->
          context.getString(R.string.title_pref_shortcut_hold_1finger_swipe_left_and_right);
      case GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_RIGHT_AND_LEFT ->
          context.getString(R.string.title_pref_shortcut_hold_1finger_swipe_right_and_left);
      case GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_UP_AND_LEFT ->
          context.getString(R.string.title_pref_shortcut_hold_1finger_swipe_up_and_left);
      case GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_UP_AND_RIGHT ->
          context.getString(R.string.title_pref_shortcut_hold_1finger_swipe_up_and_right);
      case GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_DOWN_AND_LEFT ->
          context.getString(R.string.title_pref_shortcut_hold_1finger_swipe_down_and_left);
      case GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_DOWN_AND_RIGHT ->
          context.getString(R.string.title_pref_shortcut_hold_1finger_swipe_down_and_right);
      case GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_LEFT_AND_UP ->
          context.getString(R.string.title_pref_shortcut_hold_1finger_swipe_left_and_up);
      case GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_LEFT_AND_DOWN ->
          context.getString(R.string.title_pref_shortcut_hold_1finger_swipe_left_and_down);
      case GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_RIGHT_AND_UP ->
          context.getString(R.string.title_pref_shortcut_hold_1finger_swipe_right_and_up);
      case GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_RIGHT_AND_DOWN ->
          context.getString(R.string.title_pref_shortcut_hold_1finger_swipe_right_and_down);
      case GestureManifold.GESTURE_HOLD_2_FINGER_TAP ->
          context.getString(R.string.title_pref_shortcut_hold_2finger_1tap);
      case GestureManifold.GESTURE_HOLD_2_FINGER_DOUBLE_TAP ->
          context.getString(R.string.title_pref_shortcut_hold_2finger_2tap);
      case GestureManifold.GESTURE_HOLD_2_FINGER_TRIPLE_TAP ->
          context.getString(R.string.title_pref_shortcut_hold_2finger_3tap);
      case GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_UP ->
          context.getString(R.string.title_pref_shortcut_hold_2finger_swipe_up);
      case GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_DOWN ->
          context.getString(R.string.title_pref_shortcut_hold_2finger_swipe_down);
      case GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_LEFT ->
          context.getString(R.string.title_pref_shortcut_hold_2finger_swipe_left);
      case GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_RIGHT ->
          context.getString(R.string.title_pref_shortcut_hold_2finger_swipe_right);
      case GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_UP_AND_DOWN ->
          context.getString(R.string.title_pref_shortcut_hold_2finger_swipe_up_and_down);
      case GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_DOWN_AND_UP ->
          context.getString(R.string.title_pref_shortcut_hold_2finger_swipe_down_and_up);
      case GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_LEFT_AND_RIGHT ->
          context.getString(R.string.title_pref_shortcut_hold_2finger_swipe_left_and_right);
      case GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_RIGHT_AND_LEFT ->
          context.getString(R.string.title_pref_shortcut_hold_2finger_swipe_right_and_left);
      case GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_UP_AND_LEFT ->
          context.getString(R.string.title_pref_shortcut_hold_2finger_swipe_up_and_left);
      case GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_UP_AND_RIGHT ->
          context.getString(R.string.title_pref_shortcut_hold_2finger_swipe_up_and_right);
      case GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_DOWN_AND_LEFT ->
          context.getString(R.string.title_pref_shortcut_hold_2finger_swipe_down_and_left);
      case GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_DOWN_AND_RIGHT ->
          context.getString(R.string.title_pref_shortcut_hold_2finger_swipe_down_and_right);
      case GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_LEFT_AND_UP ->
          context.getString(R.string.title_pref_shortcut_hold_2finger_swipe_left_and_up);
      case GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_LEFT_AND_DOWN ->
          context.getString(R.string.title_pref_shortcut_hold_2finger_swipe_left_and_down);
      case GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_RIGHT_AND_UP ->
          context.getString(R.string.title_pref_shortcut_hold_2finger_swipe_right_and_up);
      case GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_RIGHT_AND_DOWN ->
          context.getString(R.string.title_pref_shortcut_hold_2finger_swipe_right_and_down);
      case GestureManifold.GESTURE_HOLD_3_FINGER_TAP ->
          context.getString(R.string.title_pref_shortcut_hold_3finger_1tap);
      case GestureManifold.GESTURE_HOLD_3_FINGER_DOUBLE_TAP ->
          context.getString(R.string.title_pref_shortcut_hold_3finger_2tap);
      case GestureManifold.GESTURE_HOLD_3_FINGER_TRIPLE_TAP ->
          context.getString(R.string.title_pref_shortcut_hold_3finger_3tap);
      case GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_UP ->
          context.getString(R.string.title_pref_shortcut_hold_3finger_swipe_up);
      case GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_DOWN ->
          context.getString(R.string.title_pref_shortcut_hold_3finger_swipe_down);
      case GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_LEFT ->
          context.getString(R.string.title_pref_shortcut_hold_3finger_swipe_left);
      case GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_RIGHT ->
          context.getString(R.string.title_pref_shortcut_hold_3finger_swipe_right);
      case GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_UP_AND_DOWN ->
          context.getString(R.string.title_pref_shortcut_hold_3finger_swipe_up_and_down);
      case GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_DOWN_AND_UP ->
          context.getString(R.string.title_pref_shortcut_hold_3finger_swipe_down_and_up);
      case GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_LEFT_AND_RIGHT ->
          context.getString(R.string.title_pref_shortcut_hold_3finger_swipe_left_and_right);
      case GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_RIGHT_AND_LEFT ->
          context.getString(R.string.title_pref_shortcut_hold_3finger_swipe_right_and_left);
      case GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_UP_AND_LEFT ->
          context.getString(R.string.title_pref_shortcut_hold_3finger_swipe_up_and_left);
      case GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_UP_AND_RIGHT ->
          context.getString(R.string.title_pref_shortcut_hold_3finger_swipe_up_and_right);
      case GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_DOWN_AND_LEFT ->
          context.getString(R.string.title_pref_shortcut_hold_3finger_swipe_down_and_left);
      case GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_DOWN_AND_RIGHT ->
          context.getString(R.string.title_pref_shortcut_hold_3finger_swipe_down_and_right);
      case GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_LEFT_AND_UP ->
          context.getString(R.string.title_pref_shortcut_hold_3finger_swipe_left_and_up);
      case GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_LEFT_AND_DOWN ->
          context.getString(R.string.title_pref_shortcut_hold_3finger_swipe_left_and_down);
      case GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_RIGHT_AND_UP ->
          context.getString(R.string.title_pref_shortcut_hold_3finger_swipe_right_and_up);
      case GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_RIGHT_AND_DOWN ->
          context.getString(R.string.title_pref_shortcut_hold_3finger_swipe_right_and_down);
      case GestureManifold.GESTURE_HOLD_EDGE_SWIPE_DOWN_FROM_TOP ->
          context.getString(R.string.title_pref_shortcut_hold_edge_top_down);
      case GestureManifold.GESTURE_HOLD_EDGE_SWIPE_UP_FROM_BOTTOM ->
          context.getString(R.string.title_pref_shortcut_hold_edge_bottom_up);
      case GestureManifold.GESTURE_HOLD_EDGE_SWIPE_RIGHT_FROM_LEFT ->
          context.getString(R.string.title_pref_shortcut_hold_edge_left_right);
      case GestureManifold.GESTURE_HOLD_EDGE_SWIPE_LEFT_FROM_RIGHT ->
          context.getString(R.string.title_pref_shortcut_hold_edge_right_left);
      case GestureManifold.GESTURE_HOLD_EDGE_SWIPE_UP_ALONG_LEFT ->
          context.getString(R.string.title_pref_shortcut_hold_edge_along_left_up);
      case GestureManifold.GESTURE_HOLD_EDGE_SWIPE_DOWN_ALONG_LEFT ->
          context.getString(R.string.title_pref_shortcut_hold_edge_along_left_down);
      case GestureManifold.GESTURE_HOLD_EDGE_SWIPE_UP_ALONG_RIGHT ->
          context.getString(R.string.title_pref_shortcut_hold_edge_along_right_up);
      case GestureManifold.GESTURE_HOLD_EDGE_SWIPE_DOWN_ALONG_RIGHT ->
          context.getString(R.string.title_pref_shortcut_hold_edge_along_right_down);
      case GestureManifold.GESTURE_HOLD_EDGE_SWIPE_LEFT_ALONG_TOP ->
          context.getString(R.string.title_pref_shortcut_hold_edge_along_top_left);
      case GestureManifold.GESTURE_HOLD_EDGE_SWIPE_RIGHT_ALONG_TOP ->
          context.getString(R.string.title_pref_shortcut_hold_edge_along_top_right);
      case GestureManifold.GESTURE_HOLD_EDGE_SWIPE_LEFT_ALONG_BOTTOM ->
          context.getString(R.string.title_pref_shortcut_hold_edge_along_bottom_left);
      case GestureManifold.GESTURE_HOLD_EDGE_SWIPE_RIGHT_ALONG_BOTTOM ->
          context.getString(R.string.title_pref_shortcut_hold_edge_along_bottom_right);
      case GestureManifold.GESTURE_HOLD_CORNER_TOP_LEFT_TAP ->
          context.getString(R.string.title_pref_shortcut_hold_corner_top_left_tap);
      case GestureManifold.GESTURE_HOLD_CORNER_TOP_LEFT_DOUBLE_TAP ->
          context.getString(R.string.title_pref_shortcut_hold_corner_top_left_double_tap);
      case GestureManifold.GESTURE_HOLD_CORNER_TOP_LEFT_TRIPLE_TAP ->
          context.getString(R.string.title_pref_shortcut_hold_corner_top_left_triple_tap);
      case GestureManifold.GESTURE_HOLD_CORNER_TOP_RIGHT_TAP ->
          context.getString(R.string.title_pref_shortcut_hold_corner_top_right_tap);
      case GestureManifold.GESTURE_HOLD_CORNER_TOP_RIGHT_DOUBLE_TAP ->
          context.getString(R.string.title_pref_shortcut_hold_corner_top_right_double_tap);
      case GestureManifold.GESTURE_HOLD_CORNER_TOP_RIGHT_TRIPLE_TAP ->
          context.getString(R.string.title_pref_shortcut_hold_corner_top_right_triple_tap);
      case GestureManifold.GESTURE_HOLD_CORNER_BOTTOM_LEFT_TAP ->
          context.getString(R.string.title_pref_shortcut_hold_corner_bottom_left_tap);
      case GestureManifold.GESTURE_HOLD_CORNER_BOTTOM_LEFT_DOUBLE_TAP ->
          context.getString(R.string.title_pref_shortcut_hold_corner_bottom_left_double_tap);
      case GestureManifold.GESTURE_HOLD_CORNER_BOTTOM_LEFT_TRIPLE_TAP ->
          context.getString(R.string.title_pref_shortcut_hold_corner_bottom_left_triple_tap);
      case GestureManifold.GESTURE_HOLD_CORNER_BOTTOM_RIGHT_TAP ->
          context.getString(R.string.title_pref_shortcut_hold_corner_bottom_right_tap);
      case GestureManifold.GESTURE_HOLD_CORNER_BOTTOM_RIGHT_DOUBLE_TAP ->
          context.getString(R.string.title_pref_shortcut_hold_corner_bottom_right_double_tap);
      case GestureManifold.GESTURE_HOLD_CORNER_BOTTOM_RIGHT_TRIPLE_TAP ->
          context.getString(R.string.title_pref_shortcut_hold_corner_bottom_right_triple_tap);
      case GestureManifold.GESTURE_HOLD_2_FINGER_ROTATE_CLOCKWISE ->
          context.getString(R.string.title_pref_shortcut_hold_2finger_rotate_clockwise);
      case GestureManifold.GESTURE_HOLD_2_FINGER_ROTATE_COUNTERCLOCKWISE ->
          context.getString(R.string.title_pref_shortcut_hold_2finger_rotate_counterclockwise);
      case GESTURE_SWIPE_UP_AND_HOLD ->
          context.getString(R.string.title_pref_shortcut_up_and_hold);
      case GESTURE_SWIPE_DOWN_AND_HOLD ->
          context.getString(R.string.title_pref_shortcut_down_and_hold);
      case GESTURE_SWIPE_LEFT_AND_HOLD ->
          context.getString(R.string.title_pref_shortcut_left_and_hold);
      case GESTURE_SWIPE_RIGHT_AND_HOLD ->
          context.getString(R.string.title_pref_shortcut_right_and_hold);
      case GESTURE_SWIPE_UP_AND_DOWN_AND_HOLD ->
          context.getString(R.string.title_pref_shortcut_up_and_down_and_hold);
      case GESTURE_SWIPE_DOWN_AND_UP_AND_HOLD ->
          context.getString(R.string.title_pref_shortcut_down_and_up_and_hold);
      case GESTURE_SWIPE_LEFT_AND_RIGHT_AND_HOLD ->
          context.getString(R.string.title_pref_shortcut_left_and_right_and_hold);
      case GESTURE_SWIPE_RIGHT_AND_LEFT_AND_HOLD ->
          context.getString(R.string.title_pref_shortcut_right_and_left_and_hold);
      case GESTURE_SWIPE_UP_AND_LEFT_AND_HOLD ->
          context.getString(R.string.title_pref_shortcut_up_and_left_and_hold);
      case GESTURE_SWIPE_UP_AND_RIGHT_AND_HOLD ->
          context.getString(R.string.title_pref_shortcut_up_and_right_and_hold);
      case GESTURE_SWIPE_DOWN_AND_LEFT_AND_HOLD ->
          context.getString(R.string.title_pref_shortcut_down_and_left_and_hold);
      case GESTURE_SWIPE_DOWN_AND_RIGHT_AND_HOLD ->
          context.getString(R.string.title_pref_shortcut_down_and_right_and_hold);
      case GESTURE_SWIPE_LEFT_AND_UP_AND_HOLD ->
          context.getString(R.string.title_pref_shortcut_left_and_up_and_hold);
      case GESTURE_SWIPE_LEFT_AND_DOWN_AND_HOLD ->
          context.getString(R.string.title_pref_shortcut_left_and_down_and_hold);
      case GESTURE_SWIPE_RIGHT_AND_UP_AND_HOLD ->
          context.getString(R.string.title_pref_shortcut_right_and_up_and_hold);
      case GESTURE_SWIPE_RIGHT_AND_DOWN_AND_HOLD ->
          context.getString(R.string.title_pref_shortcut_right_and_down_and_hold);
      case GESTURE_TOUCH_EXPLORATION ->
          FeatureSupport.supportGestureMotionEvents()
              ? context.getString(R.string.gesture_name_touch_explore)
              : null;
      case GESTURE_PASSTHROUGH ->
          FeatureSupport.supportGestureMotionEvents()
              ? context.getString(R.string.gesture_name_pass_through)
              : null;
      case AccessibilityService.GESTURE_UNKNOWN ->
          FeatureSupport.supportGestureMotionEvents()
              ? context.getString(R.string.gesture_name_unknown)
              : null;
      case AccessibilityService.GESTURE_DOUBLE_TAP ->
          FeatureSupport.supportGestureMotionEvents()
              ? context.getString(R.string.gesture_name_double_tap)
              : null;
      case AccessibilityService.GESTURE_DOUBLE_TAP_AND_HOLD ->
          FeatureSupport.supportGestureMotionEvents()
              ? context.getString(R.string.gesture_name_double_tap_and_hold)
              : null;
      case AccessibilityService.GESTURE_2_FINGER_TRIPLE_TAP_AND_HOLD ->
          FeatureSupport.supportGestureMotionEvents()
              ? context.getString(R.string.gesture_name_2finger_3tap_hold)
              : null;
      case GESTURE_2_FINGER_SINGLE_TAP_AND_HOLD ->
          FeatureSupport.supportGestureMotionEvents()
              ? context.getString(R.string.gesture_name_2finger_tap_hold)
              : null;
      case AccessibilityService.GESTURE_3_FINGER_SINGLE_TAP_AND_HOLD ->
          FeatureSupport.supportGestureMotionEvents()
              ? context.getString(R.string.gesture_name_3finger_tap_hold)
              : null;
      case AccessibilityService.GESTURE_3_FINGER_TRIPLE_TAP_AND_HOLD ->
          FeatureSupport.supportGestureMotionEvents()
              ? context.getString(R.string.gesture_name_3finger_3tap_hold)
              : null;
      case GESTURE_FAKED_SPLIT_TYPING -> context.getString(R.string.shortcut_value_split_typing);
      default -> null;
    };
  }

  @Nullable
  public static String getFingerprintGestureString(Context context, int fingerprintGestureId) {
    return switch (fingerprintGestureId) {
      case FingerprintGestureController.FINGERPRINT_GESTURE_SWIPE_UP ->
          context.getString(R.string.title_pref_shortcut_fingerprint_up);
      case FingerprintGestureController.FINGERPRINT_GESTURE_SWIPE_DOWN ->
          context.getString(R.string.title_pref_shortcut_fingerprint_down);
      case FingerprintGestureController.FINGERPRINT_GESTURE_SWIPE_RIGHT ->
          context.getString(R.string.title_pref_shortcut_fingerprint_right);
      case FingerprintGestureController.FINGERPRINT_GESTURE_SWIPE_LEFT ->
          context.getString(R.string.title_pref_shortcut_fingerprint_left);
      default -> null;
    };
  }

  @Nullable
  @SuppressLint("NullTernary") // existing logic
  private static String getGestureStringForXR(Context context, int gestureId) {
    return switch (gestureId) {
      case AccessibilityService.GESTURE_SWIPE_UP ->
          context.getString(R.string.title_pref_shortcut_up_xr);
      case AccessibilityService.GESTURE_SWIPE_DOWN ->
          context.getString(R.string.title_pref_shortcut_down_xr);
      case AccessibilityService.GESTURE_SWIPE_LEFT ->
          context.getString(R.string.title_pref_shortcut_left_xr);
      case AccessibilityService.GESTURE_SWIPE_RIGHT ->
          context.getString(R.string.title_pref_shortcut_right_xr);
      case AccessibilityService.GESTURE_2_FINGER_SINGLE_TAP ->
          context.getString(R.string.title_pref_shortcut_2finger_1tap_xr);
      case AccessibilityService.GESTURE_3_FINGER_SWIPE_LEFT ->
          context.getString(R.string.title_pref_shortcut_3finger_swipe_left_xr);
      case AccessibilityService.GESTURE_3_FINGER_SWIPE_RIGHT ->
          context.getString(R.string.title_pref_shortcut_3finger_swipe_right_xr);
      case AccessibilityService.GESTURE_3_FINGER_SINGLE_TAP ->
          context.getString(R.string.title_pref_shortcut_3finger_1tap_xr);
      case AccessibilityService.GESTURE_DOUBLE_TAP ->
          FeatureSupport.supportGestureMotionEvents()
              ? context.getString(R.string.gesture_name_double_tap_xr)
              : null;
      case AccessibilityService.GESTURE_DOUBLE_TAP_AND_HOLD ->
          FeatureSupport.supportGestureMotionEvents()
              ? context.getString(R.string.gesture_name_double_tap_and_hold_xr)
              : null;
      default -> null;
    };
  }

  /** Keeps different kind of gestures for a TalkBack action, and prioritizes gestures. */
  private static class GestureCollector {
    List<SandFlyGesture> defaultGestures = new ArrayList<>();
    List<SandFlyGesture> customizedGestures = new ArrayList<>();

    void addDefaultGesture(SandFlyGesture gesture) {
      defaultGestures.add(gesture);
    }

    void addCustomizedGesture(SandFlyGesture gesture) {
      customizedGestures.add(gesture);
    }

    /**
     * Returns the gesture id with the highest priority, it will return null if no suitable gesture
     * in the collector.
     */
    @Nullable
    SandFlyGesture getPrioritizedGesture() {
      // Priority : default multi-finger gesture -> default single-finger gesture -> customized
      // multi-finger gesture -> customized single-finger gesture -> fingerprint.
      if (!defaultGestures.isEmpty()) {
        Collections.sort(defaultGestures, new GestureComparator());
        return defaultGestures.get(0);
      }

      if (!customizedGestures.isEmpty()) {
        Collections.sort(customizedGestures, new GestureComparator());
        return customizedGestures.get(0);
      }

      return null;
    }
  }

  /**
   * Comparator for {@link SandFlyGesture}. Will sort gestures by following order: Multi-finger
   * gesture > Single-finger gesture > Fingerprint.
   */
  private static class GestureComparator implements Comparator<SandFlyGesture> {
    @Override
    public int compare(SandFlyGesture g1, SandFlyGesture g2) {
      return Integer.compare(g1.gestureType, g2.gestureType);
    }
  }
}
