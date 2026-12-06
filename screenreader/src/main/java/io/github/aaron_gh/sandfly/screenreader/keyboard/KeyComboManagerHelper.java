/*
 * Copyright (C) 2025 Google Inc.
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

package io.github.aaron_gh.sandfly.screenreader.keyboard;

import android.content.Context;
import android.content.SharedPreferences;
import androidx.annotation.Nullable;
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat;
import io.github.aaron_gh.sandfly.screenreader.R;
import io.github.aaron_gh.sandfly.screenreader.flags.FeatureFlagReader;
import io.github.aaron_gh.sandfly.utils.AccessibilityNodeInfoUtils;
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableSet;

/** Helper class for KeyComboManager. */
public class KeyComboManagerHelper {

  /**
   * Chrome role for list box. The role string should come from `ToString(ax::mojom::Role role)` at
   * ui/accessibility/ax_enum_util.cc in the Chromium repo.
   * https://source.chromium.org/chromium/chromium/src/+/main:ui/accessibility/ax_enum_util.cc?q=%22ToString(ax::mojom::Role%20role)%22%20f:ui%2Faccessibility%2Fax_enum_util.cc
   */
  private static final String CHROME_ROLE_LIST_BOX = "listBox";

  /**
   * Chrome role for menu bar. The role string should come from `ToString(ax::mojom::Role role)` at
   * ui/accessibility/ax_enum_util.cc in the Chromium repo.
   * https://source.chromium.org/chromium/chromium/src/+/main:ui/accessibility/ax_enum_util.cc?q=%22ToString(ax::mojom::Role%20role)%22%20f:ui%2Faccessibility%2Fax_enum_util.cc
   */
  private static final String CHROME_ROLE_MENU_BAR = "menuBar";

  /**
   * Chrome roles of web controls that take arrow keys themselves: a select element or combo box,
   * and a spin button. Role strings as for {@link #CHROME_ROLE_LIST_BOX}.
   */
  private static final ImmutableSet<String> CHROME_ROLES_USING_ARROW_KEYS =
      ImmutableSet.of("comboBoxSelect", "comboBoxMenuButton", "comboBoxGrouping", "spinButton");

  /**
   * Chrome roles of web containers whose items arrow keys move between: tree views, interactive
   * grids and menus. Role strings as for {@link #CHROME_ROLE_LIST_BOX}.
   */
  private static final ImmutableList<String> CHROME_CONTAINER_ROLES_USING_ARROW_KEYS =
      ImmutableList.of("tree", "treeGrid", "grid", "menu");

  /**
   * Chrome roles of web containers whose items arrow keys move between once the user interacts with
   * them, which reaching them doesn't turn browse mode off for. Role strings as for {@link
   * #CHROME_ROLE_LIST_BOX}.
   */
  private static final ImmutableList<String> CHROME_INTERACTIVE_CONTAINER_ROLES =
      ImmutableList.of("radioGroup", "tabList");

  /** Returns true if smart browse mode is enabled. */
  public static boolean isSmartBrowseModeEnabled(Context context) {
    SharedPreferences sharedPreferences = SharedPreferencesUtils.getSharedPreferences(context);
    return FeatureFlagReader.enableSmartBrowseMode(context)
        && sharedPreferences.getBoolean(
            context.getString(R.string.pref_smart_browse_mode_key),
            context.getResources().getBoolean(R.bool.pref_smart_browse_mode_default));
  }

  /**
   * Returns true if browse mode should be turned off.
   *
   * @param sourceNode The source node of the accessibility focused event or input focused event.
   * @param inputFocusNode The input focus node if the source node came from the accessibility
   *     focused event.
   */
  public static boolean shouldTurnOffBrowseMode(
      AccessibilityNodeInfoCompat sourceNode,
      @Nullable AccessibilityNodeInfoCompat inputFocusedNode) {
    // Turn off browse mode if the input focus is still in an editable one. In this case, users
    // should be able to keep typing, so browse mode should be turned off.
    if (inputFocusedNode != null && inputFocusedNode.isFocused() && inputFocusedNode.isEditable()) {
      return true;
    }

    return shouldTurnOffBrowseModeHelper(sourceNode);
  }

  /**
   * Returns true if browse mode should be turned off.
   *
   * @param sourceNode The source node of the accessibility focused event or input focused event.
   */
  public static boolean shouldTurnOffBrowseMode(AccessibilityNodeInfoCompat sourceNode) {
    return shouldTurnOffBrowseModeHelper(sourceNode);
  }

  /** Returns true if {@code node} is a text field, or in one. */
  public static boolean isTextField(AccessibilityNodeInfoCompat node) {
    return AccessibilityNodeInfoUtils.isSelfOrAncestorEditable(node)
        || AccessibilityNodeInfoUtils.isSelfOrAncestorRoleEditText(node);
  }

  /**
   * Returns true if keyboard navigation onto a text field leaves input focus where it is, so that
   * the field is read and editing starts when the user activates it or types into it: where Start
   * editing text fields of the keymap in use is On Tab or activation or On activation, and while
   * arrow key navigation is on, whose arrow keys would go to a field with input focus.
   */
  public static boolean textFieldsWaitForActivation(Context context) {
    return KeymapBehaviors.inUse(context).getTextFields() != TextFieldEditing.ON_REACHING
        || ArrowKeyNav.isOn(context);
  }

  /**
   * Returns true if Tab and Shift + Tab give the text field they reach input focus, which starts
   * editing it: unless Start editing text fields of the keymap in use is On activation.
   */
  public static boolean tabStartsEditing(Context context) {
    return KeymapBehaviors.inUse(context).getTextFields() != TextFieldEditing.ON_ACTIVATION;
  }

  /**
   * Returns true if {@code node} is a control whose arrow keys change or move within it while the
   * user interacts with it: a slider, and in web content a list box, menu, menu bar, tree, grid,
   * combo box, spin button, radio group or tab list.
   */
  public static boolean usesArrowKeys(AccessibilityNodeInfoCompat node) {
    if (shouldTurnOffBrowseModeForArrowKeys(node)) {
      return true;
    }
    for (String role : CHROME_INTERACTIVE_CONTAINER_ROLES) {
      if (AccessibilityNodeInfoUtils.isSelfOrAncestorWithChromeRole(node, role)) {
        return true;
      }
    }
    return false;
  }

  /** Returns true if {@code node} is expanded, as an open combo box or menu button is. */
  public static boolean isExpanded(AccessibilityNodeInfoCompat node) {
    return AccessibilityNodeInfoUtils.supportsAction(
        node, AccessibilityNodeInfoCompat.ACTION_COLLAPSE);
  }

  private static boolean shouldTurnOffBrowseModeHelper(AccessibilityNodeInfoCompat sourceNode) {
    // Turn off browse mode if the focused node is editable so that the user can start typing.
    return isTextField(sourceNode) || shouldTurnOffBrowseModeForArrowKeys(sourceNode);
  }

  /** Returns true if {@code sourceNode} takes the arrow keys, which browse mode would take. */
  private static boolean shouldTurnOffBrowseModeForArrowKeys(
      AccessibilityNodeInfoCompat sourceNode) {
    if (AccessibilityNodeInfoUtils.isInteractableWithArrowKeys(sourceNode)) {
      return true;
    }

    // Turn off browse mode if the focused node is in a list view of a list box or a menu bar so
    // that the user can use arrow keys to navigate the list view.
    if (AccessibilityNodeInfoUtils.isSelfOrAncestorWithChromeRole(sourceNode, CHROME_ROLE_LIST_BOX)
        || AccessibilityNodeInfoUtils.isSelfOrAncestorWithChromeRole(
            sourceNode, CHROME_ROLE_MENU_BAR)) {
      return true;
    }

    // Other web controls that move or change with arrow keys, such as tree views and combo boxes.
    CharSequence chromeRole = AccessibilityNodeInfoUtils.getChromeRole(sourceNode);
    if (chromeRole != null && CHROME_ROLES_USING_ARROW_KEYS.contains(chromeRole.toString())) {
      return true;
    }
    for (String role : CHROME_CONTAINER_ROLES_USING_ARROW_KEYS) {
      if (AccessibilityNodeInfoUtils.isSelfOrAncestorWithChromeRole(sourceNode, role)) {
        return true;
      }
    }

    return false;
  }

  private KeyComboManagerHelper() {}
}
