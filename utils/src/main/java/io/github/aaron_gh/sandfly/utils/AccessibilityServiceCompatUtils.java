/*
 * Copyright (C) 2012 Google Inc.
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

package io.github.aaron_gh.sandfly.utils;

import android.accessibilityservice.AccessibilityButtonController;
import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.AccessibilityServiceInfo;
import android.accessibilityservice.FingerprintGestureController;
import android.content.ComponentName;
import android.content.Context;
import android.util.SparseArray;
import android.view.Display;
import android.view.accessibility.AccessibilityManager;
import android.view.accessibility.AccessibilityNodeInfo;
import android.view.accessibility.AccessibilityWindowInfo;
import androidx.annotation.NonNull;
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat;
import io.github.aaron_gh.sandfly.utils.gestures.GestureManifold;
import io.github.aaron_gh.sandfly.utils.gestures.HoldGestureIds;
import io.github.aaron_gh.sandfly.utils.gestures.TwoStrokeSwipeIds;
import io.github.aaron_gh.sandfly.libraries.utils.log.LogUtils;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.checkerframework.checker.nullness.qual.Nullable;

/** Utility class for {@link AccessibilityService}. */
public class AccessibilityServiceCompatUtils {

  private static final String TAG = "A11yServiceCompatUtils";

  /** Holds constants in support of BrailleIme and TalkBack-on-TV. */
  public static class Constants {

    private Constants() {}

    /** The package name for the Messages app. */
    public static final String ANDROID_MESSAGES_PACKAGE_NAME = "com.google.android.apps.messaging";

    /** The package name for the Gboard app. */
    public static final String GBOARD_PACKAGE_NAME = "com.google.android.inputmethod.latin";

    /**
     * The package name for the Gboard app currently under development. It is expected to have
     * {@link #GBOARD_PACKAGE_NAME} as prefix.
     */
    public static final String GBOARD_PACKAGE_NAME_DEV = "com.google.android.inputmethod.latin.dev";

    /** The minimum version of the Gboard app that TalkBack is compatible with on TV. */
    public static final int GBOARD_MIN_SUPPORTED_VERSION = 107460889;

    /**
     * The minimum version of the Gboard app that supports voice dictation, see go/gboard-rc for
     * v15.9.1.
     */
    public static final int GBOARD_MIN_VOICE_DICTATION_VERSION = 175370065;

    private static final String ACCESSIBILITY_SUITE_PACKAGE_NAME =
        PackageManagerUtils.SANDFLY_PACKAGE;

    /** The name of the TalkBack Settings Activity. */
    public static final ComponentName SETTINGS_ACTIVITY =
        new ComponentName(
            ACCESSIBILITY_SUITE_PACKAGE_NAME, "io.github.aaron_gh.sandfly.screenreader.preference.SandFlyPreferencesActivity");

    /** The name of the TalkBack service. */
    public static final ComponentName SANDFLY_SERVICE =
        new ComponentName(
            ACCESSIBILITY_SUITE_PACKAGE_NAME, PackageManagerUtils.SANDFLY_SERVICE_NAME);

    /** The name of the TalkBack service for instrumentation test. */
    public static final ComponentName SANDFLY_SERVICE_FOR_INSTRUMENT_TEST =
        new ComponentName(
            "io.github.aaron_gh.sandfly.screenreader", PackageManagerUtils.SANDFLY_SERVICE_NAME);

    /** The name of the Braille Ime. */
    public static final ComponentName BRAILLE_KEYBOARD =
        new ComponentName(
            ACCESSIBILITY_SUITE_PACKAGE_NAME,
            "com.google.android.accessibility.brailleime.BrailleIme");

    /** The name of the Braille keyboard settings activity. */
    public static final ComponentName BRAILLE_KEYBOARD_SETTINGS =
        new ComponentName(
            ACCESSIBILITY_SUITE_PACKAGE_NAME,
            "io.github.aaron_gh.sandfly.brailleime.settings.BrailleImePreferencesActivity");

    /** The name of the Braille display settings activity. */
    public static final ComponentName BRAILLE_DISPLAY_SETTINGS =
        new ComponentName(
            ACCESSIBILITY_SUITE_PACKAGE_NAME,
            "io.github.aaron_gh.sandfly.braille.brailledisplay.settings.BrailleDisplaySettingsActivity");

    /** The name of the TalkBack Training Activity. */
    public static final ComponentName TRAINING_ACTIVITY =
        new ComponentName(
            ACCESSIBILITY_SUITE_PACKAGE_NAME,
            "io.github.aaron_gh.sandfly.screenreader.trainingcommon.TrainingActivity");
  }

  /** Returns root node of the Application window. */
  public static @Nullable AccessibilityNodeInfoCompat getRootInActiveWindow(
      AccessibilityService service) {
    if (service == null) {
      return null;
    }

    AccessibilityNodeInfo root = rootInActiveWindow(service);
    if (root == null) {
      return null;
    }
    return AccessibilityNodeInfoUtils.toCompat(root);
  }

  /**
   * Returns {@link AccessibilityService#getRootInActiveWindow()}, or null when it throws, as it can
   * for a window that is closing or still starting.
   */
  private static @Nullable AccessibilityNodeInfo rootInActiveWindow(AccessibilityService service) {
    try {
      return service.getRootInActiveWindow();
    } catch (SecurityException | IllegalStateException e) {
      LogUtils.e(TAG, "Exception occurred at AccessibilityService#getRootInActiveWindow(): %s", e);
      return null;
    }
  }

  public static @Nullable String getActiveWindowPackageName(AccessibilityService service) {
    @Nullable AccessibilityNodeInfoCompat rootNode = getRootInActiveWindow(service);
    return ((rootNode == null) || (rootNode.getPackageName() == null))
        ? null
        : rootNode.getPackageName().toString();
  }

  /**
   * Gets the windows on the screen of the default display.
   *
   * @see AccessibilityService#getWindows()
   */
  public static List<AccessibilityWindowInfo> getWindows(AccessibilityService service) {
    if (service == null) {
      return Collections.emptyList();
    }
    if (BuildVersionUtils.isAtLeastN()) {
      // Use try/catch to fix REFERTO
      try {
        List<AccessibilityWindowInfo> windows = service.getWindows();
        return windows == null ? Collections.emptyList() : windows;
      } catch (SecurityException | IllegalStateException e) {
        LogUtils.e(TAG, "Exception occurred at AccessibilityService#getWindows(): %s", e);
        return Collections.emptyList();
      }
    }
    // If build version is not isAtLeastN(), there is a chance of ClassCastException or
    // NullPointerException.
    try {
      List<AccessibilityWindowInfo> windows = service.getWindows();
      return windows == null ? Collections.emptyList() : windows;
    } catch (Exception e) {
      LogUtils.e(TAG, "Exception occurred at AccessibilityService#getWindows(): %s", e);
      return Collections.emptyList();
    }
  }

  /**
   * Gets the windows on the screen of all displays.
   *
   * @see AccessibilityService#getWindowsOnAllDisplays()
   */
  @NonNull
  public static SparseArray<List<AccessibilityWindowInfo>> getWindowsOnAllDisplays(
      AccessibilityService service) {
    if (service == null) {
      return new SparseArray<>();
    }
    if (FeatureSupport.supportMultiDisplay()) {
      try {
        SparseArray<List<AccessibilityWindowInfo>> windows = service.getWindowsOnAllDisplays();
        return windows == null ? new SparseArray<>() : windows;
      } catch (SecurityException | IllegalStateException e) {
        LogUtils.e(
            TAG, "Exception occurred at AccessibilityService#getWindowsOnAllDisplays(): %s", e);
        return new SparseArray<>();
      }
    } else {
      SparseArray<List<AccessibilityWindowInfo>> windows = new SparseArray<>();
      windows.put(Display.DEFAULT_DISPLAY, getWindows(service));
      return windows;
    }
  }

  /**
   * Iterate through all window info list on all displays and operate the task on all of the window
   * info list.
   *
   * @param service The parent service
   * @param task The task to be performed for each element
   */
  public static void forEachWindowInfoListOnAllDisplays(
      AccessibilityService service, @NonNull Consumer<List<AccessibilityWindowInfo>> task) {
    SparseArray<List<AccessibilityWindowInfo>> windowsOnAllDisplays =
        AccessibilityServiceCompatUtils.getWindowsOnAllDisplays(service);
    final int displaySize = windowsOnAllDisplays.size();
    for (int i = 0; i < displaySize; i++) {
      task.accept(windowsOnAllDisplays.valueAt(i));
    }
  }

  public static @Nullable AccessibilityWindowInfo getActiveWidow(AccessibilityService service) {
    if (service == null) {
      return null;
    }

    AccessibilityNodeInfo rootInActiveWindow = rootInActiveWindow(service);
    if (rootInActiveWindow == null) {
      return null;
    }
    return AccessibilityNodeInfoUtils.getWindow(rootInActiveWindow);
  }

  /** Returns whether input method window is on the screen. */
  public static boolean isInputWindowOnScreen(AccessibilityService service) {
    return getOnscreenInputWindowInfo(service) != null;
  }

  /** Returns the picture-in-picture window if open, or {@code null}. */
  public static @Nullable AccessibilityWindowInfo getPipWindow(AccessibilityService service) {
    for (AccessibilityWindowInfo window : getWindows(service)) {
      if (window.isInPictureInPictureMode()) {
        return window;
      }
    }
    return null;
  }

  /**
   * Returns the active onscreen input {@link AccessibilityWindowInfo}.
   *
   * @return null if no active input window.
   */
  public static @Nullable AccessibilityWindowInfo getOnscreenInputWindowInfo(
      AccessibilityService service) {
    List<AccessibilityWindowInfo> windows = getWindows(service);
    for (AccessibilityWindowInfo window : windows) {
      if (window != null && window.getType() == AccessibilityWindowInfo.TYPE_INPUT_METHOD) {
        return window;
      }
    }
    return null;
  }

  /** Returns the {@link AccessibilityWindowInfo} associated with given {#code windowId}}. */
  public static @Nullable AccessibilityWindowInfo getWindowInfo(
      AccessibilityService service, int windowId) {
    List<AccessibilityWindowInfo> windows = getWindows(service);
    for (AccessibilityWindowInfo window : windows) {
      if (window != null && window.getId() == windowId) {
        return window;
      }
    }
    return null;
  }

  /** Returns a list of system window on the screen. */
  public static List<AccessibilityWindowInfo> getSystemWindows(AccessibilityService service) {
    List<AccessibilityWindowInfo> windows = new ArrayList<>();
    for (AccessibilityWindowInfo window : getWindows(service)) {
      if (window.getType() == AccessibilityWindowInfo.TYPE_SYSTEM) {
        windows.add(window);
      }
    }
    return windows;
  }

  public static String gestureIdToString(int gestureId) {
    return switch (gestureId) {
      case AccessibilityService.GESTURE_SWIPE_DOWN -> "GESTURE_SWIPE_DOWN";
      case AccessibilityService.GESTURE_SWIPE_DOWN_AND_LEFT -> "GESTURE_SWIPE_DOWN_AND_LEFT";
      case AccessibilityService.GESTURE_SWIPE_DOWN_AND_RIGHT -> "GESTURE_SWIPE_DOWN_AND_RIGHT";
      case AccessibilityService.GESTURE_SWIPE_DOWN_AND_UP -> "GESTURE_SWIPE_DOWN_AND_UP";
      case AccessibilityService.GESTURE_SWIPE_LEFT -> "GESTURE_SWIPE_LEFT";
      case AccessibilityService.GESTURE_SWIPE_LEFT_AND_DOWN -> "GESTURE_SWIPE_LEFT_AND_DOWN";
      case AccessibilityService.GESTURE_SWIPE_LEFT_AND_RIGHT -> "GESTURE_SWIPE_LEFT_AND_RIGHT";
      case AccessibilityService.GESTURE_SWIPE_LEFT_AND_UP -> "GESTURE_SWIPE_LEFT_AND_UP";
      case AccessibilityService.GESTURE_SWIPE_RIGHT -> "GESTURE_SWIPE_RIGHT";
      case AccessibilityService.GESTURE_SWIPE_RIGHT_AND_DOWN -> "GESTURE_SWIPE_RIGHT_AND_DOWN";
      case AccessibilityService.GESTURE_SWIPE_RIGHT_AND_LEFT -> "GESTURE_SWIPE_RIGHT_AND_LEFT";
      case AccessibilityService.GESTURE_SWIPE_RIGHT_AND_UP -> "GESTURE_SWIPE_RIGHT_AND_UP";
      case AccessibilityService.GESTURE_SWIPE_UP -> "GESTURE_SWIPE_UP";
      case AccessibilityService.GESTURE_SWIPE_UP_AND_DOWN -> "GESTURE_SWIPE_UP_AND_DOWN";
      case AccessibilityService.GESTURE_SWIPE_UP_AND_LEFT -> "GESTURE_SWIPE_UP_AND_LEFT";
      case AccessibilityService.GESTURE_SWIPE_UP_AND_RIGHT -> "GESTURE_SWIPE_UP_AND_RIGHT";
      case AccessibilityService.GESTURE_DOUBLE_TAP -> "GESTURE_DOUBLE_TAP";
      case AccessibilityService.GESTURE_DOUBLE_TAP_AND_HOLD -> "GESTURE_DOUBLE_TAP_AND_HOLD";
      case GestureManifold.GESTURE_TRIPLE_TAP -> "GESTURE_TRIPLE_TAP";
      case GestureManifold.GESTURE_QUADRUPLE_TAP -> "GESTURE_QUADRUPLE_TAP";
      case AccessibilityService.GESTURE_2_FINGER_SINGLE_TAP -> "GESTURE_2_FINGER_SINGLE_TAP";
      case AccessibilityService.GESTURE_2_FINGER_DOUBLE_TAP -> "GESTURE_2_FINGER_DOUBLE_TAP";
      case AccessibilityService.GESTURE_2_FINGER_TRIPLE_TAP -> "GESTURE_2_FINGER_TRIPLE_TAP";
      case AccessibilityService.GESTURE_3_FINGER_SINGLE_TAP -> "GESTURE_3_FINGER_SINGLE_TAP";
      case AccessibilityService.GESTURE_3_FINGER_DOUBLE_TAP -> "GESTURE_3_FINGER_DOUBLE_TAP";
      case AccessibilityService.GESTURE_3_FINGER_TRIPLE_TAP -> "GESTURE_3_FINGER_TRIPLE_TAP";
      case AccessibilityService.GESTURE_2_FINGER_SWIPE_UP -> "GESTURE_2_FINGER_SWIPE_UP";
      case AccessibilityService.GESTURE_2_FINGER_SWIPE_DOWN -> "GESTURE_2_FINGER_SWIPE_DOWN";
      case AccessibilityService.GESTURE_2_FINGER_SWIPE_LEFT -> "GESTURE_2_FINGER_SWIPE_LEFT";
      case AccessibilityService.GESTURE_2_FINGER_SWIPE_RIGHT -> "GESTURE_2_FINGER_SWIPE_RIGHT";
      case AccessibilityService.GESTURE_3_FINGER_SWIPE_UP -> "GESTURE_3_FINGER_SWIPE_UP";
      case AccessibilityService.GESTURE_3_FINGER_SWIPE_DOWN -> "GESTURE_3_FINGER_SWIPE_DOWN";
      case AccessibilityService.GESTURE_3_FINGER_SWIPE_LEFT -> "GESTURE_3_FINGER_SWIPE_LEFT";
      case AccessibilityService.GESTURE_3_FINGER_SWIPE_RIGHT -> "GESTURE_3_FINGER_SWIPE_RIGHT";
      case AccessibilityService.GESTURE_4_FINGER_SWIPE_UP -> "GESTURE_4_FINGER_SWIPE_UP";
      case AccessibilityService.GESTURE_4_FINGER_SWIPE_DOWN -> "GESTURE_4_FINGER_SWIPE_DOWN";
      case AccessibilityService.GESTURE_4_FINGER_SWIPE_LEFT -> "GESTURE_4_FINGER_SWIPE_LEFT";
      case AccessibilityService.GESTURE_4_FINGER_DOUBLE_TAP -> "GESTURE_4_FINGER_DOUBLE_TAP";
      case AccessibilityService.GESTURE_4_FINGER_TRIPLE_TAP -> "GESTURE_4_FINGER_TRIPLE_TAP";
      case AccessibilityService.GESTURE_2_FINGER_DOUBLE_TAP_AND_HOLD ->
          "GESTURE_2_FINGER_DOUBLE_TAP_AND_HOLD";
      case AccessibilityService.GESTURE_3_FINGER_DOUBLE_TAP_AND_HOLD ->
          "GESTURE_3_FINGER_DOUBLE_TAP_AND_HOLD";
      case AccessibilityService.GESTURE_4_FINGER_DOUBLE_TAP_AND_HOLD ->
          "GESTURE_4_FINGER_DOUBLE_TAP_AND_HOLD";
      case AccessibilityService.GESTURE_2_FINGER_TRIPLE_TAP_AND_HOLD ->
          "GESTURE_2_FINGER_TRIPLE_TAP_AND_HOLD";
      case AccessibilityService.GESTURE_3_FINGER_SINGLE_TAP_AND_HOLD ->
          "GESTURE_3_FINGER_SINGLE_TAP_AND_HOLD";
      case AccessibilityService.GESTURE_3_FINGER_TRIPLE_TAP_AND_HOLD ->
          "GESTURE_3_FINGER_TRIPLE_TAP_AND_HOLD";
      case GestureManifold.GESTURE_FAKED_SPLIT_TYPING -> "GESTURE_FAKED_SPLIT_TYPING";
      case GestureManifold.GESTURE_TAP_HOLD_AND_2ND_FINGER_FORWARD_DOUBLE_TAP ->
          "GESTURE_TAP_HOLD_AND_2ND_FINGER_FORWARD_DOUBLE_TAP";
      case GestureManifold.GESTURE_TAP_HOLD_AND_2ND_FINGER_BACKWARD_DOUBLE_TAP ->
          "GESTURE_TAP_HOLD_AND_2ND_FINGER_BACKWARD_DOUBLE_TAP";
      case GestureManifold.GESTURE_2_FINGER_ROTATE_CLOCKWISE -> "GESTURE_2_FINGER_ROTATE_CLOCKWISE";
      case GestureManifold.GESTURE_2_FINGER_ROTATE_COUNTERCLOCKWISE ->
          "GESTURE_2_FINGER_ROTATE_COUNTERCLOCKWISE";
      case GestureManifold.GESTURE_3_FINGER_QUADRUPLE_TAP -> "GESTURE_3_FINGER_QUADRUPLE_TAP";
      case GestureManifold.GESTURE_EDGE_SWIPE_UP_FROM_BOTTOM -> "GESTURE_EDGE_SWIPE_UP_FROM_BOTTOM";
      case GestureManifold.GESTURE_EDGE_LONG_SWIPE_UP_FROM_BOTTOM ->
          "GESTURE_EDGE_LONG_SWIPE_UP_FROM_BOTTOM";
      case GestureManifold.GESTURE_EDGE_SWIPE_DOWN_FROM_TOP_LEFT ->
          "GESTURE_EDGE_SWIPE_DOWN_FROM_TOP_LEFT";
      case GestureManifold.GESTURE_EDGE_SWIPE_DOWN_FROM_TOP_RIGHT ->
          "GESTURE_EDGE_SWIPE_DOWN_FROM_TOP_RIGHT";
      case GestureManifold.GESTURE_2_FINGER_SCRUB -> "GESTURE_2_FINGER_SCRUB";
      case GestureManifold.GESTURE_2_FINGER_SWIPE_UP_AND_LEFT -> "GESTURE_2_FINGER_SWIPE_UP_AND_LEFT";
      case GestureManifold.GESTURE_2_FINGER_SWIPE_UP_AND_RIGHT -> "GESTURE_2_FINGER_SWIPE_UP_AND_RIGHT";
      case GestureManifold.GESTURE_2_FINGER_SWIPE_DOWN_AND_LEFT -> "GESTURE_2_FINGER_SWIPE_DOWN_AND_LEFT";
      case GestureManifold.GESTURE_2_FINGER_SWIPE_DOWN_AND_RIGHT -> "GESTURE_2_FINGER_SWIPE_DOWN_AND_RIGHT";
      case GestureManifold.GESTURE_2_FINGER_SWIPE_LEFT_AND_UP -> "GESTURE_2_FINGER_SWIPE_LEFT_AND_UP";
      case GestureManifold.GESTURE_2_FINGER_SWIPE_LEFT_AND_DOWN -> "GESTURE_2_FINGER_SWIPE_LEFT_AND_DOWN";
      case GestureManifold.GESTURE_2_FINGER_SWIPE_RIGHT_AND_UP -> "GESTURE_2_FINGER_SWIPE_RIGHT_AND_UP";
      case GestureManifold.GESTURE_2_FINGER_SWIPE_RIGHT_AND_DOWN -> "GESTURE_2_FINGER_SWIPE_RIGHT_AND_DOWN";
      case GestureManifold.GESTURE_2_FINGER_PINCH -> "GESTURE_2_FINGER_PINCH";
      case GestureManifold.GESTURE_2_FINGER_SPREAD -> "GESTURE_2_FINGER_SPREAD";
      case GestureManifold.GESTURE_3_FINGER_PINCH -> "GESTURE_3_FINGER_PINCH";
      case GestureManifold.GESTURE_3_FINGER_SPREAD -> "GESTURE_3_FINGER_SPREAD";
      case GestureManifold.GESTURE_4_FINGER_PINCH -> "GESTURE_4_FINGER_PINCH";
      case GestureManifold.GESTURE_4_FINGER_SPREAD -> "GESTURE_4_FINGER_SPREAD";
      case GestureManifold.GESTURE_EDGE_LONG_SWIPE_DOWN_FROM_TOP_LEFT ->
          "GESTURE_EDGE_LONG_SWIPE_DOWN_FROM_TOP_LEFT";
      case GestureManifold.GESTURE_EDGE_LONG_SWIPE_DOWN_FROM_TOP_RIGHT ->
          "GESTURE_EDGE_LONG_SWIPE_DOWN_FROM_TOP_RIGHT";
      case GestureManifold.GESTURE_EDGE_SWIPE_RIGHT_FROM_LEFT_TOP ->
          "GESTURE_EDGE_SWIPE_RIGHT_FROM_LEFT_TOP";
      case GestureManifold.GESTURE_EDGE_LONG_SWIPE_RIGHT_FROM_LEFT_TOP ->
          "GESTURE_EDGE_LONG_SWIPE_RIGHT_FROM_LEFT_TOP";
      case GestureManifold.GESTURE_EDGE_SWIPE_RIGHT_FROM_LEFT_BOTTOM ->
          "GESTURE_EDGE_SWIPE_RIGHT_FROM_LEFT_BOTTOM";
      case GestureManifold.GESTURE_EDGE_LONG_SWIPE_RIGHT_FROM_LEFT_BOTTOM ->
          "GESTURE_EDGE_LONG_SWIPE_RIGHT_FROM_LEFT_BOTTOM";
      case GestureManifold.GESTURE_EDGE_SWIPE_LEFT_FROM_RIGHT_TOP ->
          "GESTURE_EDGE_SWIPE_LEFT_FROM_RIGHT_TOP";
      case GestureManifold.GESTURE_EDGE_LONG_SWIPE_LEFT_FROM_RIGHT_TOP ->
          "GESTURE_EDGE_LONG_SWIPE_LEFT_FROM_RIGHT_TOP";
      case GestureManifold.GESTURE_EDGE_SWIPE_LEFT_FROM_RIGHT_BOTTOM ->
          "GESTURE_EDGE_SWIPE_LEFT_FROM_RIGHT_BOTTOM";
      case GestureManifold.GESTURE_EDGE_LONG_SWIPE_LEFT_FROM_RIGHT_BOTTOM ->
          "GESTURE_EDGE_LONG_SWIPE_LEFT_FROM_RIGHT_BOTTOM";
      case GestureManifold.GESTURE_EDGE_SWIPE_UP_ALONG_LEFT -> "GESTURE_EDGE_SWIPE_UP_ALONG_LEFT";
      case GestureManifold.GESTURE_EDGE_SWIPE_DOWN_ALONG_LEFT -> "GESTURE_EDGE_SWIPE_DOWN_ALONG_LEFT";
      case GestureManifold.GESTURE_EDGE_SWIPE_UP_ALONG_RIGHT -> "GESTURE_EDGE_SWIPE_UP_ALONG_RIGHT";
      case GestureManifold.GESTURE_EDGE_SWIPE_DOWN_ALONG_RIGHT -> "GESTURE_EDGE_SWIPE_DOWN_ALONG_RIGHT";
      case GestureManifold.GESTURE_EDGE_SWIPE_LEFT_ALONG_TOP -> "GESTURE_EDGE_SWIPE_LEFT_ALONG_TOP";
      case GestureManifold.GESTURE_EDGE_SWIPE_RIGHT_ALONG_TOP -> "GESTURE_EDGE_SWIPE_RIGHT_ALONG_TOP";
      case GestureManifold.GESTURE_EDGE_SWIPE_LEFT_ALONG_BOTTOM -> "GESTURE_EDGE_SWIPE_LEFT_ALONG_BOTTOM";
      case GestureManifold.GESTURE_EDGE_SWIPE_RIGHT_ALONG_BOTTOM -> "GESTURE_EDGE_SWIPE_RIGHT_ALONG_BOTTOM";
      case GestureManifold.GESTURE_CORNER_TOP_LEFT_TAP -> "GESTURE_CORNER_TOP_LEFT_TAP";
      case GestureManifold.GESTURE_CORNER_TOP_LEFT_DOUBLE_TAP ->
          "GESTURE_CORNER_TOP_LEFT_DOUBLE_TAP";
      case GestureManifold.GESTURE_CORNER_TOP_LEFT_TRIPLE_TAP ->
          "GESTURE_CORNER_TOP_LEFT_TRIPLE_TAP";
      case GestureManifold.GESTURE_CORNER_TOP_LEFT_DOUBLE_TAP_AND_HOLD ->
          "GESTURE_CORNER_TOP_LEFT_DOUBLE_TAP_AND_HOLD";
      case GestureManifold.GESTURE_CORNER_TOP_LEFT_TRIPLE_TAP_AND_HOLD ->
          "GESTURE_CORNER_TOP_LEFT_TRIPLE_TAP_AND_HOLD";
      case GestureManifold.GESTURE_CORNER_TOP_RIGHT_TAP -> "GESTURE_CORNER_TOP_RIGHT_TAP";
      case GestureManifold.GESTURE_CORNER_TOP_RIGHT_DOUBLE_TAP ->
          "GESTURE_CORNER_TOP_RIGHT_DOUBLE_TAP";
      case GestureManifold.GESTURE_CORNER_TOP_RIGHT_TRIPLE_TAP ->
          "GESTURE_CORNER_TOP_RIGHT_TRIPLE_TAP";
      case GestureManifold.GESTURE_CORNER_TOP_RIGHT_DOUBLE_TAP_AND_HOLD ->
          "GESTURE_CORNER_TOP_RIGHT_DOUBLE_TAP_AND_HOLD";
      case GestureManifold.GESTURE_CORNER_TOP_RIGHT_TRIPLE_TAP_AND_HOLD ->
          "GESTURE_CORNER_TOP_RIGHT_TRIPLE_TAP_AND_HOLD";
      case GestureManifold.GESTURE_CORNER_BOTTOM_LEFT_TAP -> "GESTURE_CORNER_BOTTOM_LEFT_TAP";
      case GestureManifold.GESTURE_CORNER_BOTTOM_LEFT_DOUBLE_TAP ->
          "GESTURE_CORNER_BOTTOM_LEFT_DOUBLE_TAP";
      case GestureManifold.GESTURE_CORNER_BOTTOM_LEFT_TRIPLE_TAP ->
          "GESTURE_CORNER_BOTTOM_LEFT_TRIPLE_TAP";
      case GestureManifold.GESTURE_CORNER_BOTTOM_LEFT_DOUBLE_TAP_AND_HOLD ->
          "GESTURE_CORNER_BOTTOM_LEFT_DOUBLE_TAP_AND_HOLD";
      case GestureManifold.GESTURE_CORNER_BOTTOM_LEFT_TRIPLE_TAP_AND_HOLD ->
          "GESTURE_CORNER_BOTTOM_LEFT_TRIPLE_TAP_AND_HOLD";
      case GestureManifold.GESTURE_CORNER_BOTTOM_RIGHT_TAP -> "GESTURE_CORNER_BOTTOM_RIGHT_TAP";
      case GestureManifold.GESTURE_CORNER_BOTTOM_RIGHT_DOUBLE_TAP ->
          "GESTURE_CORNER_BOTTOM_RIGHT_DOUBLE_TAP";
      case GestureManifold.GESTURE_CORNER_BOTTOM_RIGHT_TRIPLE_TAP ->
          "GESTURE_CORNER_BOTTOM_RIGHT_TRIPLE_TAP";
      case GestureManifold.GESTURE_CORNER_BOTTOM_RIGHT_DOUBLE_TAP_AND_HOLD ->
          "GESTURE_CORNER_BOTTOM_RIGHT_DOUBLE_TAP_AND_HOLD";
      case GestureManifold.GESTURE_CORNER_BOTTOM_RIGHT_TRIPLE_TAP_AND_HOLD ->
          "GESTURE_CORNER_BOTTOM_RIGHT_TRIPLE_TAP_AND_HOLD";
      case GestureManifold.GESTURE_2_FINGER_SINGLE_TAP_SWIPE_UP ->
          "GESTURE_2_FINGER_SINGLE_TAP_SWIPE_UP";
      case GestureManifold.GESTURE_2_FINGER_SINGLE_TAP_SWIPE_DOWN ->
          "GESTURE_2_FINGER_SINGLE_TAP_SWIPE_DOWN";
      case GestureManifold.GESTURE_2_FINGER_SINGLE_TAP_SWIPE_LEFT ->
          "GESTURE_2_FINGER_SINGLE_TAP_SWIPE_LEFT";
      case GestureManifold.GESTURE_2_FINGER_SINGLE_TAP_SWIPE_RIGHT ->
          "GESTURE_2_FINGER_SINGLE_TAP_SWIPE_RIGHT";
      case GestureManifold.GESTURE_2_FINGER_DOUBLE_TAP_SWIPE_UP ->
          "GESTURE_2_FINGER_DOUBLE_TAP_SWIPE_UP";
      case GestureManifold.GESTURE_2_FINGER_DOUBLE_TAP_SWIPE_DOWN ->
          "GESTURE_2_FINGER_DOUBLE_TAP_SWIPE_DOWN";
      case GestureManifold.GESTURE_2_FINGER_DOUBLE_TAP_SWIPE_LEFT ->
          "GESTURE_2_FINGER_DOUBLE_TAP_SWIPE_LEFT";
      case GestureManifold.GESTURE_2_FINGER_DOUBLE_TAP_SWIPE_RIGHT ->
          "GESTURE_2_FINGER_DOUBLE_TAP_SWIPE_RIGHT";
      case GestureManifold.GESTURE_2_FINGER_TRIPLE_TAP_SWIPE_UP ->
          "GESTURE_2_FINGER_TRIPLE_TAP_SWIPE_UP";
      case GestureManifold.GESTURE_2_FINGER_TRIPLE_TAP_SWIPE_DOWN ->
          "GESTURE_2_FINGER_TRIPLE_TAP_SWIPE_DOWN";
      case GestureManifold.GESTURE_2_FINGER_TRIPLE_TAP_SWIPE_LEFT ->
          "GESTURE_2_FINGER_TRIPLE_TAP_SWIPE_LEFT";
      case GestureManifold.GESTURE_2_FINGER_TRIPLE_TAP_SWIPE_RIGHT ->
          "GESTURE_2_FINGER_TRIPLE_TAP_SWIPE_RIGHT";
      case GestureManifold.GESTURE_3_FINGER_SINGLE_TAP_SWIPE_UP ->
          "GESTURE_3_FINGER_SINGLE_TAP_SWIPE_UP";
      case GestureManifold.GESTURE_3_FINGER_SINGLE_TAP_SWIPE_DOWN ->
          "GESTURE_3_FINGER_SINGLE_TAP_SWIPE_DOWN";
      case GestureManifold.GESTURE_3_FINGER_SINGLE_TAP_SWIPE_LEFT ->
          "GESTURE_3_FINGER_SINGLE_TAP_SWIPE_LEFT";
      case GestureManifold.GESTURE_3_FINGER_SINGLE_TAP_SWIPE_RIGHT ->
          "GESTURE_3_FINGER_SINGLE_TAP_SWIPE_RIGHT";
      case GestureManifold.GESTURE_3_FINGER_DOUBLE_TAP_SWIPE_UP ->
          "GESTURE_3_FINGER_DOUBLE_TAP_SWIPE_UP";
      case GestureManifold.GESTURE_3_FINGER_DOUBLE_TAP_SWIPE_DOWN ->
          "GESTURE_3_FINGER_DOUBLE_TAP_SWIPE_DOWN";
      case GestureManifold.GESTURE_3_FINGER_DOUBLE_TAP_SWIPE_LEFT ->
          "GESTURE_3_FINGER_DOUBLE_TAP_SWIPE_LEFT";
      case GestureManifold.GESTURE_3_FINGER_DOUBLE_TAP_SWIPE_RIGHT ->
          "GESTURE_3_FINGER_DOUBLE_TAP_SWIPE_RIGHT";
      case GestureManifold.GESTURE_3_FINGER_TRIPLE_TAP_SWIPE_UP ->
          "GESTURE_3_FINGER_TRIPLE_TAP_SWIPE_UP";
      case GestureManifold.GESTURE_3_FINGER_TRIPLE_TAP_SWIPE_DOWN ->
          "GESTURE_3_FINGER_TRIPLE_TAP_SWIPE_DOWN";
      case GestureManifold.GESTURE_3_FINGER_TRIPLE_TAP_SWIPE_LEFT ->
          "GESTURE_3_FINGER_TRIPLE_TAP_SWIPE_LEFT";
      case GestureManifold.GESTURE_3_FINGER_TRIPLE_TAP_SWIPE_RIGHT ->
          "GESTURE_3_FINGER_TRIPLE_TAP_SWIPE_RIGHT";
      case GestureManifold.GESTURE_4_FINGER_SINGLE_TAP_SWIPE_UP ->
          "GESTURE_4_FINGER_SINGLE_TAP_SWIPE_UP";
      case GestureManifold.GESTURE_4_FINGER_SINGLE_TAP_SWIPE_DOWN ->
          "GESTURE_4_FINGER_SINGLE_TAP_SWIPE_DOWN";
      case GestureManifold.GESTURE_4_FINGER_SINGLE_TAP_SWIPE_LEFT ->
          "GESTURE_4_FINGER_SINGLE_TAP_SWIPE_LEFT";
      case GestureManifold.GESTURE_4_FINGER_SINGLE_TAP_SWIPE_RIGHT ->
          "GESTURE_4_FINGER_SINGLE_TAP_SWIPE_RIGHT";
      case GestureManifold.GESTURE_4_FINGER_DOUBLE_TAP_SWIPE_UP ->
          "GESTURE_4_FINGER_DOUBLE_TAP_SWIPE_UP";
      case GestureManifold.GESTURE_4_FINGER_DOUBLE_TAP_SWIPE_DOWN ->
          "GESTURE_4_FINGER_DOUBLE_TAP_SWIPE_DOWN";
      case GestureManifold.GESTURE_4_FINGER_DOUBLE_TAP_SWIPE_LEFT ->
          "GESTURE_4_FINGER_DOUBLE_TAP_SWIPE_LEFT";
      case GestureManifold.GESTURE_4_FINGER_DOUBLE_TAP_SWIPE_RIGHT ->
          "GESTURE_4_FINGER_DOUBLE_TAP_SWIPE_RIGHT";
      case GestureManifold.GESTURE_4_FINGER_TRIPLE_TAP_SWIPE_UP ->
          "GESTURE_4_FINGER_TRIPLE_TAP_SWIPE_UP";
      case GestureManifold.GESTURE_4_FINGER_TRIPLE_TAP_SWIPE_DOWN ->
          "GESTURE_4_FINGER_TRIPLE_TAP_SWIPE_DOWN";
      case GestureManifold.GESTURE_4_FINGER_TRIPLE_TAP_SWIPE_LEFT ->
          "GESTURE_4_FINGER_TRIPLE_TAP_SWIPE_LEFT";
      case GestureManifold.GESTURE_4_FINGER_TRIPLE_TAP_SWIPE_RIGHT ->
          "GESTURE_4_FINGER_TRIPLE_TAP_SWIPE_RIGHT";
      case GestureManifold.GESTURE_2_FINGER_DOUBLE_TAP_TOP_AND_BOTTOM ->
          "GESTURE_2_FINGER_DOUBLE_TAP_TOP_AND_BOTTOM";
      case GestureManifold.GESTURE_2_FINGER_SINGLE_TAP_1_FINGER_SWIPE_UP ->
          "GESTURE_2_FINGER_SINGLE_TAP_1_FINGER_SWIPE_UP";
      case GestureManifold.GESTURE_2_FINGER_SINGLE_TAP_1_FINGER_SWIPE_DOWN ->
          "GESTURE_2_FINGER_SINGLE_TAP_1_FINGER_SWIPE_DOWN";
      case GestureManifold.GESTURE_2_FINGER_SINGLE_TAP_1_FINGER_SWIPE_LEFT ->
          "GESTURE_2_FINGER_SINGLE_TAP_1_FINGER_SWIPE_LEFT";
      case GestureManifold.GESTURE_2_FINGER_SINGLE_TAP_1_FINGER_SWIPE_RIGHT ->
          "GESTURE_2_FINGER_SINGLE_TAP_1_FINGER_SWIPE_RIGHT";
      case GestureManifold.GESTURE_2_FINGER_DOUBLE_TAP_1_FINGER_SWIPE_UP ->
          "GESTURE_2_FINGER_DOUBLE_TAP_1_FINGER_SWIPE_UP";
      case GestureManifold.GESTURE_2_FINGER_DOUBLE_TAP_1_FINGER_SWIPE_DOWN ->
          "GESTURE_2_FINGER_DOUBLE_TAP_1_FINGER_SWIPE_DOWN";
      case GestureManifold.GESTURE_2_FINGER_DOUBLE_TAP_1_FINGER_SWIPE_LEFT ->
          "GESTURE_2_FINGER_DOUBLE_TAP_1_FINGER_SWIPE_LEFT";
      case GestureManifold.GESTURE_2_FINGER_DOUBLE_TAP_1_FINGER_SWIPE_RIGHT ->
          "GESTURE_2_FINGER_DOUBLE_TAP_1_FINGER_SWIPE_RIGHT";
      case GestureManifold.GESTURE_2_FINGER_TRIPLE_TAP_1_FINGER_SWIPE_UP ->
          "GESTURE_2_FINGER_TRIPLE_TAP_1_FINGER_SWIPE_UP";
      case GestureManifold.GESTURE_2_FINGER_TRIPLE_TAP_1_FINGER_SWIPE_DOWN ->
          "GESTURE_2_FINGER_TRIPLE_TAP_1_FINGER_SWIPE_DOWN";
      case GestureManifold.GESTURE_2_FINGER_TRIPLE_TAP_1_FINGER_SWIPE_LEFT ->
          "GESTURE_2_FINGER_TRIPLE_TAP_1_FINGER_SWIPE_LEFT";
      case GestureManifold.GESTURE_2_FINGER_TRIPLE_TAP_1_FINGER_SWIPE_RIGHT ->
          "GESTURE_2_FINGER_TRIPLE_TAP_1_FINGER_SWIPE_RIGHT";
      case GestureManifold.GESTURE_SWIPE_UP_AND_DOWN_AND_UP ->
          "GESTURE_SWIPE_UP_AND_DOWN_AND_UP";
      case GestureManifold.GESTURE_SWIPE_UP_AND_DOWN_AND_LEFT ->
          "GESTURE_SWIPE_UP_AND_DOWN_AND_LEFT";
      case GestureManifold.GESTURE_SWIPE_UP_AND_DOWN_AND_RIGHT ->
          "GESTURE_SWIPE_UP_AND_DOWN_AND_RIGHT";
      case GestureManifold.GESTURE_SWIPE_UP_AND_LEFT_AND_UP ->
          "GESTURE_SWIPE_UP_AND_LEFT_AND_UP";
      case GestureManifold.GESTURE_SWIPE_UP_AND_LEFT_AND_DOWN ->
          "GESTURE_SWIPE_UP_AND_LEFT_AND_DOWN";
      case GestureManifold.GESTURE_SWIPE_UP_AND_LEFT_AND_RIGHT ->
          "GESTURE_SWIPE_UP_AND_LEFT_AND_RIGHT";
      case GestureManifold.GESTURE_SWIPE_UP_AND_RIGHT_AND_UP ->
          "GESTURE_SWIPE_UP_AND_RIGHT_AND_UP";
      case GestureManifold.GESTURE_SWIPE_UP_AND_RIGHT_AND_DOWN ->
          "GESTURE_SWIPE_UP_AND_RIGHT_AND_DOWN";
      case GestureManifold.GESTURE_SWIPE_UP_AND_RIGHT_AND_LEFT ->
          "GESTURE_SWIPE_UP_AND_RIGHT_AND_LEFT";
      case GestureManifold.GESTURE_SWIPE_DOWN_AND_UP_AND_DOWN ->
          "GESTURE_SWIPE_DOWN_AND_UP_AND_DOWN";
      case GestureManifold.GESTURE_SWIPE_DOWN_AND_UP_AND_LEFT ->
          "GESTURE_SWIPE_DOWN_AND_UP_AND_LEFT";
      case GestureManifold.GESTURE_SWIPE_DOWN_AND_UP_AND_RIGHT ->
          "GESTURE_SWIPE_DOWN_AND_UP_AND_RIGHT";
      case GestureManifold.GESTURE_SWIPE_DOWN_AND_LEFT_AND_UP ->
          "GESTURE_SWIPE_DOWN_AND_LEFT_AND_UP";
      case GestureManifold.GESTURE_SWIPE_DOWN_AND_LEFT_AND_DOWN ->
          "GESTURE_SWIPE_DOWN_AND_LEFT_AND_DOWN";
      case GestureManifold.GESTURE_SWIPE_DOWN_AND_LEFT_AND_RIGHT ->
          "GESTURE_SWIPE_DOWN_AND_LEFT_AND_RIGHT";
      case GestureManifold.GESTURE_SWIPE_DOWN_AND_RIGHT_AND_UP ->
          "GESTURE_SWIPE_DOWN_AND_RIGHT_AND_UP";
      case GestureManifold.GESTURE_SWIPE_DOWN_AND_RIGHT_AND_DOWN ->
          "GESTURE_SWIPE_DOWN_AND_RIGHT_AND_DOWN";
      case GestureManifold.GESTURE_SWIPE_DOWN_AND_RIGHT_AND_LEFT ->
          "GESTURE_SWIPE_DOWN_AND_RIGHT_AND_LEFT";
      case GestureManifold.GESTURE_SWIPE_LEFT_AND_UP_AND_DOWN ->
          "GESTURE_SWIPE_LEFT_AND_UP_AND_DOWN";
      case GestureManifold.GESTURE_SWIPE_LEFT_AND_UP_AND_LEFT ->
          "GESTURE_SWIPE_LEFT_AND_UP_AND_LEFT";
      case GestureManifold.GESTURE_SWIPE_LEFT_AND_UP_AND_RIGHT ->
          "GESTURE_SWIPE_LEFT_AND_UP_AND_RIGHT";
      case GestureManifold.GESTURE_SWIPE_LEFT_AND_DOWN_AND_UP ->
          "GESTURE_SWIPE_LEFT_AND_DOWN_AND_UP";
      case GestureManifold.GESTURE_SWIPE_LEFT_AND_DOWN_AND_LEFT ->
          "GESTURE_SWIPE_LEFT_AND_DOWN_AND_LEFT";
      case GestureManifold.GESTURE_SWIPE_LEFT_AND_DOWN_AND_RIGHT ->
          "GESTURE_SWIPE_LEFT_AND_DOWN_AND_RIGHT";
      case GestureManifold.GESTURE_SWIPE_LEFT_AND_RIGHT_AND_UP ->
          "GESTURE_SWIPE_LEFT_AND_RIGHT_AND_UP";
      case GestureManifold.GESTURE_SWIPE_LEFT_AND_RIGHT_AND_DOWN ->
          "GESTURE_SWIPE_LEFT_AND_RIGHT_AND_DOWN";
      case GestureManifold.GESTURE_SWIPE_LEFT_AND_RIGHT_AND_LEFT ->
          "GESTURE_SWIPE_LEFT_AND_RIGHT_AND_LEFT";
      case GestureManifold.GESTURE_SWIPE_RIGHT_AND_UP_AND_DOWN ->
          "GESTURE_SWIPE_RIGHT_AND_UP_AND_DOWN";
      case GestureManifold.GESTURE_SWIPE_RIGHT_AND_UP_AND_LEFT ->
          "GESTURE_SWIPE_RIGHT_AND_UP_AND_LEFT";
      case GestureManifold.GESTURE_SWIPE_RIGHT_AND_UP_AND_RIGHT ->
          "GESTURE_SWIPE_RIGHT_AND_UP_AND_RIGHT";
      case GestureManifold.GESTURE_SWIPE_RIGHT_AND_DOWN_AND_UP ->
          "GESTURE_SWIPE_RIGHT_AND_DOWN_AND_UP";
      case GestureManifold.GESTURE_SWIPE_RIGHT_AND_DOWN_AND_LEFT ->
          "GESTURE_SWIPE_RIGHT_AND_DOWN_AND_LEFT";
      case GestureManifold.GESTURE_SWIPE_RIGHT_AND_DOWN_AND_RIGHT ->
          "GESTURE_SWIPE_RIGHT_AND_DOWN_AND_RIGHT";
      case GestureManifold.GESTURE_SWIPE_RIGHT_AND_LEFT_AND_UP ->
          "GESTURE_SWIPE_RIGHT_AND_LEFT_AND_UP";
      case GestureManifold.GESTURE_SWIPE_RIGHT_AND_LEFT_AND_DOWN ->
          "GESTURE_SWIPE_RIGHT_AND_LEFT_AND_DOWN";
      case GestureManifold.GESTURE_SWIPE_RIGHT_AND_LEFT_AND_RIGHT ->
          "GESTURE_SWIPE_RIGHT_AND_LEFT_AND_RIGHT";
      case GestureManifold.GESTURE_HOLD_1_FINGER_TAP -> "GESTURE_HOLD_1_FINGER_TAP";
      case GestureManifold.GESTURE_HOLD_1_FINGER_DOUBLE_TAP -> "GESTURE_HOLD_1_FINGER_DOUBLE_TAP";
      case GestureManifold.GESTURE_HOLD_1_FINGER_TRIPLE_TAP -> "GESTURE_HOLD_1_FINGER_TRIPLE_TAP";
      case GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_UP -> "GESTURE_HOLD_1_FINGER_SWIPE_UP";
      case GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_DOWN -> "GESTURE_HOLD_1_FINGER_SWIPE_DOWN";
      case GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_LEFT -> "GESTURE_HOLD_1_FINGER_SWIPE_LEFT";
      case GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_RIGHT -> "GESTURE_HOLD_1_FINGER_SWIPE_RIGHT";
      case GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_UP_AND_DOWN -> "GESTURE_HOLD_1_FINGER_SWIPE_UP_AND_DOWN";
      case GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_DOWN_AND_UP -> "GESTURE_HOLD_1_FINGER_SWIPE_DOWN_AND_UP";
      case GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_LEFT_AND_RIGHT -> "GESTURE_HOLD_1_FINGER_SWIPE_LEFT_AND_RIGHT";
      case GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_RIGHT_AND_LEFT -> "GESTURE_HOLD_1_FINGER_SWIPE_RIGHT_AND_LEFT";
      case GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_UP_AND_LEFT -> "GESTURE_HOLD_1_FINGER_SWIPE_UP_AND_LEFT";
      case GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_UP_AND_RIGHT -> "GESTURE_HOLD_1_FINGER_SWIPE_UP_AND_RIGHT";
      case GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_DOWN_AND_LEFT -> "GESTURE_HOLD_1_FINGER_SWIPE_DOWN_AND_LEFT";
      case GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_DOWN_AND_RIGHT -> "GESTURE_HOLD_1_FINGER_SWIPE_DOWN_AND_RIGHT";
      case GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_LEFT_AND_UP -> "GESTURE_HOLD_1_FINGER_SWIPE_LEFT_AND_UP";
      case GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_LEFT_AND_DOWN -> "GESTURE_HOLD_1_FINGER_SWIPE_LEFT_AND_DOWN";
      case GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_RIGHT_AND_UP -> "GESTURE_HOLD_1_FINGER_SWIPE_RIGHT_AND_UP";
      case GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_RIGHT_AND_DOWN -> "GESTURE_HOLD_1_FINGER_SWIPE_RIGHT_AND_DOWN";
      case GestureManifold.GESTURE_HOLD_2_FINGER_TAP -> "GESTURE_HOLD_2_FINGER_TAP";
      case GestureManifold.GESTURE_HOLD_2_FINGER_DOUBLE_TAP -> "GESTURE_HOLD_2_FINGER_DOUBLE_TAP";
      case GestureManifold.GESTURE_HOLD_2_FINGER_TRIPLE_TAP -> "GESTURE_HOLD_2_FINGER_TRIPLE_TAP";
      case GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_UP -> "GESTURE_HOLD_2_FINGER_SWIPE_UP";
      case GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_DOWN -> "GESTURE_HOLD_2_FINGER_SWIPE_DOWN";
      case GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_LEFT -> "GESTURE_HOLD_2_FINGER_SWIPE_LEFT";
      case GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_RIGHT -> "GESTURE_HOLD_2_FINGER_SWIPE_RIGHT";
      case GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_UP_AND_DOWN -> "GESTURE_HOLD_2_FINGER_SWIPE_UP_AND_DOWN";
      case GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_DOWN_AND_UP -> "GESTURE_HOLD_2_FINGER_SWIPE_DOWN_AND_UP";
      case GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_LEFT_AND_RIGHT -> "GESTURE_HOLD_2_FINGER_SWIPE_LEFT_AND_RIGHT";
      case GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_RIGHT_AND_LEFT -> "GESTURE_HOLD_2_FINGER_SWIPE_RIGHT_AND_LEFT";
      case GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_UP_AND_LEFT -> "GESTURE_HOLD_2_FINGER_SWIPE_UP_AND_LEFT";
      case GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_UP_AND_RIGHT -> "GESTURE_HOLD_2_FINGER_SWIPE_UP_AND_RIGHT";
      case GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_DOWN_AND_LEFT -> "GESTURE_HOLD_2_FINGER_SWIPE_DOWN_AND_LEFT";
      case GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_DOWN_AND_RIGHT -> "GESTURE_HOLD_2_FINGER_SWIPE_DOWN_AND_RIGHT";
      case GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_LEFT_AND_UP -> "GESTURE_HOLD_2_FINGER_SWIPE_LEFT_AND_UP";
      case GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_LEFT_AND_DOWN -> "GESTURE_HOLD_2_FINGER_SWIPE_LEFT_AND_DOWN";
      case GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_RIGHT_AND_UP -> "GESTURE_HOLD_2_FINGER_SWIPE_RIGHT_AND_UP";
      case GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_RIGHT_AND_DOWN -> "GESTURE_HOLD_2_FINGER_SWIPE_RIGHT_AND_DOWN";
      case GestureManifold.GESTURE_HOLD_3_FINGER_TAP -> "GESTURE_HOLD_3_FINGER_TAP";
      case GestureManifold.GESTURE_HOLD_3_FINGER_DOUBLE_TAP -> "GESTURE_HOLD_3_FINGER_DOUBLE_TAP";
      case GestureManifold.GESTURE_HOLD_3_FINGER_TRIPLE_TAP -> "GESTURE_HOLD_3_FINGER_TRIPLE_TAP";
      case GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_UP -> "GESTURE_HOLD_3_FINGER_SWIPE_UP";
      case GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_DOWN -> "GESTURE_HOLD_3_FINGER_SWIPE_DOWN";
      case GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_LEFT -> "GESTURE_HOLD_3_FINGER_SWIPE_LEFT";
      case GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_RIGHT -> "GESTURE_HOLD_3_FINGER_SWIPE_RIGHT";
      case GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_UP_AND_DOWN -> "GESTURE_HOLD_3_FINGER_SWIPE_UP_AND_DOWN";
      case GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_DOWN_AND_UP -> "GESTURE_HOLD_3_FINGER_SWIPE_DOWN_AND_UP";
      case GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_LEFT_AND_RIGHT -> "GESTURE_HOLD_3_FINGER_SWIPE_LEFT_AND_RIGHT";
      case GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_RIGHT_AND_LEFT -> "GESTURE_HOLD_3_FINGER_SWIPE_RIGHT_AND_LEFT";
      case GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_UP_AND_LEFT -> "GESTURE_HOLD_3_FINGER_SWIPE_UP_AND_LEFT";
      case GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_UP_AND_RIGHT -> "GESTURE_HOLD_3_FINGER_SWIPE_UP_AND_RIGHT";
      case GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_DOWN_AND_LEFT -> "GESTURE_HOLD_3_FINGER_SWIPE_DOWN_AND_LEFT";
      case GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_DOWN_AND_RIGHT -> "GESTURE_HOLD_3_FINGER_SWIPE_DOWN_AND_RIGHT";
      case GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_LEFT_AND_UP -> "GESTURE_HOLD_3_FINGER_SWIPE_LEFT_AND_UP";
      case GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_LEFT_AND_DOWN -> "GESTURE_HOLD_3_FINGER_SWIPE_LEFT_AND_DOWN";
      case GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_RIGHT_AND_UP -> "GESTURE_HOLD_3_FINGER_SWIPE_RIGHT_AND_UP";
      case GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_RIGHT_AND_DOWN -> "GESTURE_HOLD_3_FINGER_SWIPE_RIGHT_AND_DOWN";
      case GestureManifold.GESTURE_HOLD_EDGE_SWIPE_DOWN_FROM_TOP -> "GESTURE_HOLD_EDGE_SWIPE_DOWN_FROM_TOP";
      case GestureManifold.GESTURE_HOLD_EDGE_SWIPE_UP_FROM_BOTTOM -> "GESTURE_HOLD_EDGE_SWIPE_UP_FROM_BOTTOM";
      case GestureManifold.GESTURE_HOLD_EDGE_SWIPE_RIGHT_FROM_LEFT -> "GESTURE_HOLD_EDGE_SWIPE_RIGHT_FROM_LEFT";
      case GestureManifold.GESTURE_HOLD_EDGE_SWIPE_LEFT_FROM_RIGHT -> "GESTURE_HOLD_EDGE_SWIPE_LEFT_FROM_RIGHT";
      case GestureManifold.GESTURE_HOLD_EDGE_SWIPE_UP_ALONG_LEFT -> "GESTURE_HOLD_EDGE_SWIPE_UP_ALONG_LEFT";
      case GestureManifold.GESTURE_HOLD_EDGE_SWIPE_DOWN_ALONG_LEFT -> "GESTURE_HOLD_EDGE_SWIPE_DOWN_ALONG_LEFT";
      case GestureManifold.GESTURE_HOLD_EDGE_SWIPE_UP_ALONG_RIGHT -> "GESTURE_HOLD_EDGE_SWIPE_UP_ALONG_RIGHT";
      case GestureManifold.GESTURE_HOLD_EDGE_SWIPE_DOWN_ALONG_RIGHT -> "GESTURE_HOLD_EDGE_SWIPE_DOWN_ALONG_RIGHT";
      case GestureManifold.GESTURE_HOLD_EDGE_SWIPE_LEFT_ALONG_TOP -> "GESTURE_HOLD_EDGE_SWIPE_LEFT_ALONG_TOP";
      case GestureManifold.GESTURE_HOLD_EDGE_SWIPE_RIGHT_ALONG_TOP -> "GESTURE_HOLD_EDGE_SWIPE_RIGHT_ALONG_TOP";
      case GestureManifold.GESTURE_HOLD_EDGE_SWIPE_LEFT_ALONG_BOTTOM -> "GESTURE_HOLD_EDGE_SWIPE_LEFT_ALONG_BOTTOM";
      case GestureManifold.GESTURE_HOLD_EDGE_SWIPE_RIGHT_ALONG_BOTTOM -> "GESTURE_HOLD_EDGE_SWIPE_RIGHT_ALONG_BOTTOM";
      case GestureManifold.GESTURE_HOLD_CORNER_TOP_LEFT_TAP -> "GESTURE_HOLD_CORNER_TOP_LEFT_TAP";
      case GestureManifold.GESTURE_HOLD_CORNER_TOP_LEFT_DOUBLE_TAP -> "GESTURE_HOLD_CORNER_TOP_LEFT_DOUBLE_TAP";
      case GestureManifold.GESTURE_HOLD_CORNER_TOP_LEFT_TRIPLE_TAP -> "GESTURE_HOLD_CORNER_TOP_LEFT_TRIPLE_TAP";
      case GestureManifold.GESTURE_HOLD_CORNER_TOP_RIGHT_TAP -> "GESTURE_HOLD_CORNER_TOP_RIGHT_TAP";
      case GestureManifold.GESTURE_HOLD_CORNER_TOP_RIGHT_DOUBLE_TAP -> "GESTURE_HOLD_CORNER_TOP_RIGHT_DOUBLE_TAP";
      case GestureManifold.GESTURE_HOLD_CORNER_TOP_RIGHT_TRIPLE_TAP -> "GESTURE_HOLD_CORNER_TOP_RIGHT_TRIPLE_TAP";
      case GestureManifold.GESTURE_HOLD_CORNER_BOTTOM_LEFT_TAP -> "GESTURE_HOLD_CORNER_BOTTOM_LEFT_TAP";
      case GestureManifold.GESTURE_HOLD_CORNER_BOTTOM_LEFT_DOUBLE_TAP -> "GESTURE_HOLD_CORNER_BOTTOM_LEFT_DOUBLE_TAP";
      case GestureManifold.GESTURE_HOLD_CORNER_BOTTOM_LEFT_TRIPLE_TAP -> "GESTURE_HOLD_CORNER_BOTTOM_LEFT_TRIPLE_TAP";
      case GestureManifold.GESTURE_HOLD_CORNER_BOTTOM_RIGHT_TAP -> "GESTURE_HOLD_CORNER_BOTTOM_RIGHT_TAP";
      case GestureManifold.GESTURE_HOLD_CORNER_BOTTOM_RIGHT_DOUBLE_TAP -> "GESTURE_HOLD_CORNER_BOTTOM_RIGHT_DOUBLE_TAP";
      case GestureManifold.GESTURE_HOLD_CORNER_BOTTOM_RIGHT_TRIPLE_TAP -> "GESTURE_HOLD_CORNER_BOTTOM_RIGHT_TRIPLE_TAP";
      case GestureManifold.GESTURE_HOLD_2_FINGER_ROTATE_CLOCKWISE -> "GESTURE_HOLD_2_FINGER_ROTATE_CLOCKWISE";
      case GestureManifold.GESTURE_HOLD_2_FINGER_ROTATE_COUNTERCLOCKWISE -> "GESTURE_HOLD_2_FINGER_ROTATE_COUNTERCLOCKWISE";
      default -> twoStrokeSwipeToString(gestureId);
    };
  }
  /** Names a two-stroke swipe after its two swipes, such as GESTURE_SWIPE_UP_LIFT_SWIPE_RIGHT. */
  private static String twoStrokeSwipeToString(int gestureId) {
    int[] parts = TwoStrokeSwipeIds.twoStrokeSwipeParts(gestureId);
    if (parts == null) {
      int zone = HoldGestureIds.zoneOf(gestureId);
      if (zone != HoldGestureIds.ANYWHERE) {
        return gestureIdToString(HoldGestureIds.anywhereOf(gestureId)) + "_IN_ZONE_" + zone;
      }
      return "(unhandled " + gestureId + ")";
    }
    return gestureIdToString(parts[0])
        + "_LIFT_"
        + gestureIdToString(parts[1]).substring("GESTURE_".length());
  }


  /**
   * Gets string representative of a fingerprint gesture.
   *
   * @param fingerprintGestureId The fingerprint gesture Id
   * @return The string representative of the fingeprint gesture
   */
  public static String fingerprintGestureIdToString(int fingerprintGestureId) {
    return switch (fingerprintGestureId) {
      case FingerprintGestureController.FINGERPRINT_GESTURE_SWIPE_LEFT ->
          "FINGERPRINT_GESTURE_SWIPE_LEFT";
      case FingerprintGestureController.FINGERPRINT_GESTURE_SWIPE_RIGHT ->
          "FINGERPRINT_GESTURE_SWIPE_RIGHT";
      case FingerprintGestureController.FINGERPRINT_GESTURE_SWIPE_UP ->
          "FINGERPRINT_GESTURE_SWIPE_UP";
      case FingerprintGestureController.FINGERPRINT_GESTURE_SWIPE_DOWN ->
          "FINGERPRINT_GESTURE_SWIPE_DOWN";
      default -> "(unhandled " + fingerprintGestureId + ")";
    };
  }

  /**
   * Returns {@code true} if a11y button is currently available.
   *
   * <p>REFERTO. Works around NPE on some Moto devices running O.
   */
  public static boolean isAccessibilityButtonAvailableCompat(
      AccessibilityButtonController controller) {
    try {
      return controller.isAccessibilityButtonAvailable();
    } catch (NullPointerException e) {
      LogUtils.e(TAG, e.toString());
      return false;
    }
  }

  /** Returns if accessibility service is enabled. */
  public static boolean isAccessibilityServiceEnabled(Context context, String packageName) {
    @Nullable AccessibilityManager manager =
        (AccessibilityManager) context.getSystemService(Context.ACCESSIBILITY_SERVICE);
    if (manager == null) {
      return false;
    }
    List<AccessibilityServiceInfo> list =
        manager.getEnabledAccessibilityServiceList(AccessibilityServiceInfo.FEEDBACK_ALL_MASK);
    if (list != null) {
      for (AccessibilityServiceInfo serviceInfo : list) {
        if (serviceInfo.getId().contains(packageName)) {
          return true;
        }
      }
    }
    return false;
  }
}
