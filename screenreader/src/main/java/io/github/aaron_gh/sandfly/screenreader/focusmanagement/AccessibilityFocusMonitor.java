/*
 * Copyright (C) 2019 The Android Open Source Project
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

package io.github.aaron_gh.sandfly.screenreader.focusmanagement;

import static android.view.accessibility.AccessibilityNodeInfo.FOCUS_ACCESSIBILITY;
import static android.view.accessibility.AccessibilityNodeInfo.FOCUS_INPUT;

import android.accessibilityservice.AccessibilityService;
import android.view.accessibility.AccessibilityWindowInfo;
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat;
import androidx.core.view.accessibility.AccessibilityWindowInfoCompat;
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.record.AccessibilityFocusActionHistory;
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.record.FocusActionRecord;
import io.github.aaron_gh.sandfly.utils.AccessibilityNodeInfoUtils;
import io.github.aaron_gh.sandfly.utils.AccessibilityServiceCompatUtils;
import io.github.aaron_gh.sandfly.utils.ClassLoadingCache;
import io.github.aaron_gh.sandfly.utils.Filter;
import io.github.aaron_gh.sandfly.utils.FocusFinder;
import io.github.aaron_gh.sandfly.utils.FormFactorUtils;
import io.github.aaron_gh.sandfly.utils.Role;
import io.github.aaron_gh.sandfly.libraries.utils.log.LogUtils;
import java.util.function.Function;
import org.checkerframework.checker.nullness.qual.Nullable;

/** Monitors the current accessibility-focus location, for both event-interpreters and actors. */
public class AccessibilityFocusMonitor {

  private static final String TAG = "AccessibilityFocusMonitor";

  public static final Filter<AccessibilityNodeInfoCompat> NUMBER_PICKER_FILTER_FOR_ADJUST =
      Filter.node(
          (node) ->
              (node != null)
                  && ClassLoadingCache.checkInstanceOf(
                      node.getClassName(), android.widget.NumberPicker.class));
  private final AccessibilityService service;
  private final FocusFinder focusFinder;
  private final AccessibilityFocusActionHistory.Reader history;

  private static final Filter<AccessibilityNodeInfoCompat> FILTER_VISIBLE_EDIT_TEXT_ROLE =
      new Filter<AccessibilityNodeInfoCompat>() {
        @Override
        public boolean accept(AccessibilityNodeInfoCompat node) {
          return node.isVisibleToUser() && Role.getRole(node) == Role.ROLE_EDIT_TEXT;
        }
      };

  public AccessibilityFocusMonitor(
      AccessibilityService service,
      FocusFinder focusFinder,
      AccessibilityFocusActionHistory.Reader history) {
    this.service = service;
    this.focusFinder = focusFinder;
    this.history = history;
  }

  /**
   * Returns accessibility focused node if it's visible on screen. Otherwise returns input focused
   * edit field if{@code returnInputFocusedEditFieldIfNullOrInvisible} is set to {@code true}.
   * Called by DirectionNavigationInterpreter.
   *
   * <p><strong>Note:</strong>
   *
   * <ul>
   *   <li>The returned node might not pass {@link
   *       AccessibilityNodeInfoUtils#shouldFocusNode(AccessibilityNodeInfoCompat)}, the caller
   *       should validate the result if needed.
   * </ul>
   */
  public @Nullable AccessibilityNodeInfoCompat getAccessibilityFocus(boolean useInputFocusIfEmpty) {
    return getAccessibilityFocus(useInputFocusIfEmpty, /* requireEditable= */ true);
  }

  /** Returns the last accessibility focus action SandFly performed, or null. */
  public @Nullable FocusActionRecord getLastFocusActionRecord() {
    return (history == null) ? null : history.getLastFocusActionRecord();
  }

  /**
   * Returns whether SandFly focused another node than {@code node} after {@code time}, by {@link
   * android.os.SystemClock#uptimeMillis()}.
   */
  public boolean hasFocusedOther(AccessibilityNodeInfoCompat node, long time) {
    return history != null && history.hasFocusedOther(node, time);
  }

  /** Return true if currently there's a focused node on screen. */
  public boolean hasAccessibilityFocus(boolean useInputFocusIfEmpty) {
    return getAccessibilityFocus(useInputFocusIfEmpty) != null;
  }

  /**
   * Returns accessibility focused node if it's visible on screen. Otherwise returns current focused
   * field if {@code requireEditable} is set as {@code false} and {@code
   * returnInputFocusedEditFieldIfNullOrInvisible} is set to {@code true}. Called by
   * FocusProcessorForLogicalNavigation.
   *
   * <p>More info see javadoc on {@code getAccessibilityFocus(boolean)}
   */
  public @Nullable AccessibilityNodeInfoCompat getAccessibilityFocus(
      boolean useInputFocusIfEmpty, boolean requireEditable) {
    return getAccessibilityFocus(useInputFocusIfEmpty, requireEditable, /* isCurrent= */ null);
  }

  /**
   * Same as {@link #getAccessibilityFocus(boolean, boolean)}, except that Android's cached copy of
   * the accessibility-focused node is taken as it is, without asking the app whether the node is
   * still there, when {@code isCurrent} accepts the copy.
   */
  public @Nullable AccessibilityNodeInfoCompat getAccessibilityFocus(
      boolean useInputFocusIfEmpty,
      boolean requireEditable,
      @Nullable Filter<AccessibilityNodeInfoCompat> isCurrent) {
    return getAccessibilityFocus(useInputFocusIfEmpty, requireEditable, isCurrent, null);
  }

  @Nullable AccessibilityNodeInfoCompat getAccessibilityFocus(
      boolean useInputFocusIfEmpty,
      boolean requireEditable,
      @Nullable Filter<AccessibilityNodeInfoCompat> isCurrent,
      @Nullable Function<AccessibilityNodeInfoCompat, AccessibilityNodeInfoCompat> refreshedNode) {
    // First, see if we've already placed accessibility focus.
    AccessibilityNodeInfoCompat a11yFocusedNode =
        (isCurrent == null)
            ? focusFinder.findFocusCompat(FOCUS_ACCESSIBILITY)
            : refreshedNode == null
                ? focusFinder.findAccessibilityFocus(isCurrent)
                : focusFinder.findAccessibilityFocus(isCurrent, refreshedNode);

    if ((a11yFocusedNode != null) && AccessibilityNodeInfoUtils.isVisible(a11yFocusedNode)) {
      return a11yFocusedNode;
    }

    if (!useInputFocusIfEmpty) {
      return null;
    }

    // TODO: If there's no focused node, we should either mimic following
    // focus from new window or try to be smart for things like list views.
    AccessibilityNodeInfoCompat inputFocusedNode = getInputFocus();
    if (inputFocusedNode != null) {
      boolean isEditable =
          inputFocusedNode.isEditable() || Role.getRole(inputFocusedNode) == Role.ROLE_EDIT_TEXT;
      if (inputFocusedNode.isFocused() && (!requireEditable || isEditable)) {
        return inputFocusedNode;
      }
    } else {
      LogUtils.w(TAG, "getAccessibilityFocus, inputFocusedNode is null");
    }

    // If we can't find the focused node but the keyboard is showing, return the last editable.
    // This will occur if the input-focused view is actually a virtual view (e.g. in WebViews).
    // Note: need to refresh() in order to verify that the node is still available on-screen.
    FocusActionRecord record = history.getLastEditableFocusActionRecord();

    AccessibilityNodeInfoCompat lastFocusedEditFieldInHistory =
        (record == null) ? null : record.getFocusedNode();

    if ((lastFocusedEditFieldInHistory != null) && lastFocusedEditFieldInHistory.refresh()) {
      // TODO: Shall we check the presence of IME window?
      // IME window check below is copied from legacy CursorController. What if the device is
      // connected to bluetooth keyboard?
      if (AccessibilityServiceCompatUtils.isInputWindowOnScreen(service)) {
        return lastFocusedEditFieldInHistory;
      } else {
        LogUtils.d(TAG, "getAccessibilityFocus, no ime window on the screen");
      }
    }
    LogUtils.e(TAG, "getAccessibilityFocus, couldn't fallback from lastFocusedEditFieldInHistory");
    return null;
  }

  /**
   * get node with class type is Role.ROLE_SEEK_CONTROL or Role.ROLE_NUMBER_PICKER.
   *
   * @return Either the SeekBar or NumberPicker node info, null otherwise.
   */
  public @Nullable AccessibilityNodeInfoCompat getSupportedAdjustableNode() {
    // get current focus node
    AccessibilityNodeInfoCompat focusNode =
        getAccessibilityFocus(/* useInputFocusIfEmpty= */ false);

    if (Role.getRole(focusNode) == Role.ROLE_SEEK_CONTROL) {
      return focusNode;
    }

    // The focused node for the NumberPicker is the child node(Button or EditText), so it has to
    // customize the node matching rule for NumberPicker here.
    return AccessibilityNodeInfoUtils.getMatchingAncestor(
        focusNode, NUMBER_PICKER_FILTER_FOR_ADJUST);
  }

  /**
   * Returns the visible editing node when the given {@link AccessibilityNodeInfoCompat} is focused
   * and on an IME window.
   */
  public @Nullable AccessibilityNodeInfoCompat getEditingNodeFromFocusedKeyboard(
      AccessibilityNodeInfoCompat accessibilityFocusNode) {
    if (accessibilityFocusNode == null) {
      return null;
    }

    if (FormFactorUtils.isAndroidWear()) {
      // The editing node in the IME window has higher order than the one in the app window because
      // the IME window might fully cover the app window on WearOS. So, the editing node would be
      // visible in the IME window, rather than the app window.
      AccessibilityWindowInfoCompat focusNodeWindowInfo =
          AccessibilityNodeInfoUtils.getWindow(accessibilityFocusNode);
      if (focusNodeWindowInfo != null
          && focusNodeWindowInfo.getType() == AccessibilityWindowInfo.TYPE_INPUT_METHOD) {
        AccessibilityNodeInfoCompat editingNodeOnIme =
            AccessibilityNodeInfoUtils.getSelfOrMatchingDescendant(
                focusNodeWindowInfo.getRoot(), FILTER_VISIBLE_EDIT_TEXT_ROLE);
        if (editingNodeOnIme != null) {
          LogUtils.d(TAG, "Get the editing node from IME on Wear. node=%s", editingNodeOnIme);
          return editingNodeOnIme;
        }
      }
    }

    if (AccessibilityNodeInfoUtils.isSelfOrAncestorFocused(accessibilityFocusNode)
        && AccessibilityNodeInfoUtils.isKeyboard(accessibilityFocusNode)) {
      AccessibilityNodeInfoCompat inputFocus = getInputFocus();
      if (inputFocus != null
          && inputFocus.isVisibleToUser()
          && AccessibilityNodeInfoUtils.isEditField(inputFocus)) {
        LogUtils.d(TAG, "Get the editing node from input focus. node=%s", inputFocus);
        return inputFocus;
      }
    }
    LogUtils.d(TAG, "Failed to get the editing node.");
    return null;
  }

  /**
   * Returns the node that currently has input focus.
   *
   * <p>Uses the {@link FocusFinder}.
   */
  public @Nullable AccessibilityNodeInfoCompat getInputFocus() {
    return focusFinder.findFocusCompat(FOCUS_INPUT);
  }

  /**
   * For some actions which are not directly operated on the Accessibility focused node, especially
   * for EditText with IME popped. This method
   *
   * @param node Node of the focused node.
   * @return the actionable node related to the focused node which can be either EditText or view
   *     node inside keyboard.
   */
  public @Nullable AccessibilityNodeInfoCompat getNodeForEditingActions(
      AccessibilityNodeInfoCompat node) {
    if (node == null) {
      return null;
    }
    // Also editors other than EditText that the app marks editable, such as code editors.
    if (AccessibilityNodeInfoUtils.isEditField(node)) {
      return node;
    }
    return getEditingNodeFromFocusedKeyboard(node);
  }

  /**
   * The text field that editing commands act on: the one from {@link #getNodeForEditingActions},
   * or else the text field with input focus, or else the first text field of the active window in
   * reading order. Focus doesn't move.
   */
  public @Nullable AccessibilityNodeInfoCompat getTextFieldForEditingCommands(
      @Nullable AccessibilityNodeInfoCompat node) {
    @Nullable AccessibilityNodeInfoCompat field = getNodeForEditingActions(node);
    if (field != null) {
      return field;
    }
    return EditCommandField.find(
        getInputFocus(), () -> AccessibilityServiceCompatUtils.getRootInActiveWindow(service));
  }
}
