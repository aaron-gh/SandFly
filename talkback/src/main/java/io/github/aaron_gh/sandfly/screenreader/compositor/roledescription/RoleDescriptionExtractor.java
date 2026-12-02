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
package com.google.android.accessibility.talkback.compositor.roledescription;

import android.content.Context;
import android.text.TextUtils;
import android.view.accessibility.AccessibilityEvent;
import androidx.annotation.IntDef;
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat;
import com.google.android.accessibility.talkback.compositor.AccessibilityNodeFeedbackUtils;
import com.google.android.accessibility.talkback.compositor.CompositorUtils;
import com.google.android.accessibility.talkback.compositor.GlobalVariables;
import com.google.android.accessibility.talkback.imagecaption.ImageContents;
import com.google.android.accessibility.utils.AccessibilityNodeInfoUtils;
import com.google.android.accessibility.utils.ConcurrentNodeQueries;
import com.google.android.accessibility.utils.Role;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.util.ArrayList;
import java.util.List;

/** Class provides Compositor node role description text. */
public class RoleDescriptionExtractor {

  /** IDs of description orders in verbosity setting. */
  @IntDef({
    DESC_ORDER_ROLE_NAME_STATE_POSITION,
    DESC_ORDER_STATE_NAME_ROLE_POSITION,
    DESC_ORDER_NAME_ROLE_STATE_POSITION,
    DESC_ORDER_NAME_STATE_ROLE_POSITION,
    DESC_ORDER_ROLE_STATE_NAME_POSITION,
    DESC_ORDER_STATE_ROLE_NAME_POSITION
  })
  @Retention(RetentionPolicy.SOURCE)
  public @interface DescriptionOrder {}

  public static final int DESC_ORDER_ROLE_NAME_STATE_POSITION = 0;
  public static final int DESC_ORDER_STATE_NAME_ROLE_POSITION = 1;
  public static final int DESC_ORDER_NAME_ROLE_STATE_POSITION = 2;
  public static final int DESC_ORDER_NAME_STATE_ROLE_POSITION = 3;
  public static final int DESC_ORDER_ROLE_STATE_NAME_POSITION = 4;
  public static final int DESC_ORDER_STATE_ROLE_NAME_POSITION = 5;

  /**
   * Places of the description of an item, such as the summary of a settings row, among its name,
   * type and state in the description order.
   */
  @IntDef({
    DESCRIPTION_AFTER_NAME,
    DESCRIPTION_FIRST,
    DESCRIPTION_AFTER_ROLE,
    DESCRIPTION_AFTER_STATE
  })
  @Retention(RetentionPolicy.SOURCE)
  public @interface DescriptionPosition {}

  public static final int DESCRIPTION_AFTER_NAME = 0;
  public static final int DESCRIPTION_FIRST = 1;
  public static final int DESCRIPTION_AFTER_ROLE = 2;
  public static final int DESCRIPTION_AFTER_STATE = 3;

  /** Returns whether {@code descriptionOrder} speaks the state before the name. */
  public static boolean isStateBeforeName(@DescriptionOrder int descriptionOrder) {
    return descriptionOrder == DESC_ORDER_STATE_NAME_ROLE_POSITION
        || descriptionOrder == DESC_ORDER_ROLE_STATE_NAME_POSITION
        || descriptionOrder == DESC_ORDER_STATE_ROLE_NAME_POSITION;
  }

  /**
   * Joins the name, role, and state of a node in {@code descriptionOrder}, leaving out repeated
   * parts.
   */
  public static CharSequence joinInOrder(
      @DescriptionOrder int descriptionOrder,
      CharSequence name,
      CharSequence role,
      CharSequence state) {
    if (CompositorUtils.isRoleWithoutPause()
        && !TextUtils.isEmpty(name)
        && !TextUtils.isEmpty(role)
        && !TextUtils.equals(name, role)) {
      CharSequence nameRole = TextUtils.concat(name, " ", role);
      CharSequence roleName = TextUtils.concat(role, " ", name);
      switch (descriptionOrder) {
        case DESC_ORDER_NAME_ROLE_STATE_POSITION -> {
          return CompositorUtils.dedupJoin(nameRole, state, "");
        }
        case DESC_ORDER_ROLE_NAME_STATE_POSITION -> {
          return CompositorUtils.dedupJoin(roleName, state, "");
        }
        case DESC_ORDER_STATE_NAME_ROLE_POSITION -> {
          return CompositorUtils.dedupJoin(state, nameRole, "");
        }
        case DESC_ORDER_STATE_ROLE_NAME_POSITION -> {
          return CompositorUtils.dedupJoin(state, roleName, "");
        }
        default -> {}
      }
    }
    return switch (descriptionOrder) {
      case DESC_ORDER_NAME_ROLE_STATE_POSITION -> CompositorUtils.dedupJoin(name, role, state);
      case DESC_ORDER_ROLE_NAME_STATE_POSITION -> CompositorUtils.dedupJoin(role, name, state);
      case DESC_ORDER_STATE_NAME_ROLE_POSITION -> CompositorUtils.dedupJoin(state, name, role);
      case DESC_ORDER_NAME_STATE_ROLE_POSITION -> CompositorUtils.dedupJoin(name, state, role);
      case DESC_ORDER_ROLE_STATE_NAME_POSITION -> CompositorUtils.dedupJoin(role, state, name);
      case DESC_ORDER_STATE_ROLE_NAME_POSITION -> CompositorUtils.dedupJoin(state, role, name);
      default -> "";
    };
  }

  /**
   * Joins the name, description, role, and state of a node in {@code descriptionOrder}, with the
   * description at {@code descriptionPosition}, leaving out repeated parts. With the description
   * after the name, it is joined to the name as part of it, as when the two can't be told apart.
   */
  public static CharSequence joinInOrder(
      @DescriptionOrder int descriptionOrder,
      @DescriptionPosition int descriptionPosition,
      CharSequence name,
      CharSequence description,
      CharSequence role,
      CharSequence state) {
    if (TextUtils.isEmpty(description)) {
      return joinInOrder(descriptionOrder, name, role, state);
    }
    if (descriptionPosition == DESCRIPTION_AFTER_NAME) {
      return joinInOrder(
          descriptionOrder, CompositorUtils.joinCharSequences(name, description), role, state);
    }
    String letters = detailLetters(descriptionOrder);
    if (letters.isEmpty()) {
      return "";
    }
    int descriptionIndex =
        switch (descriptionPosition) {
          case DESCRIPTION_AFTER_ROLE -> letters.indexOf('R') + 1;
          case DESCRIPTION_AFTER_STATE -> letters.indexOf('S') + 1;
          default -> 0;
        };
    letters = letters.substring(0, descriptionIndex) + 'D' + letters.substring(descriptionIndex);
    boolean joinNameAndRole =
        CompositorUtils.isRoleWithoutPause()
            && !TextUtils.isEmpty(name)
            && !TextUtils.isEmpty(role)
            && !TextUtils.equals(name, role);
    List<CharSequence> parts = new ArrayList<>(letters.length());
    for (int i = 0; i < letters.length(); i++) {
      char letter = letters.charAt(i);
      char next = (i + 1 < letters.length()) ? letters.charAt(i + 1) : ' ';
      if (joinNameAndRole && letter == 'N' && next == 'R') {
        parts.add(TextUtils.concat(name, " ", role));
        i++;
      } else if (joinNameAndRole && letter == 'R' && next == 'N') {
        parts.add(TextUtils.concat(role, " ", name));
        i++;
      } else {
        parts.add(
            switch (letter) {
              case 'N' -> name;
              case 'D' -> description;
              case 'R' -> role;
              default -> state;
            });
      }
    }
    return CompositorUtils.dedupJoin(parts);
  }

  /** Returns N, R and S, for the name, role and state, in {@code descriptionOrder}. */
  private static String detailLetters(@DescriptionOrder int descriptionOrder) {
    return switch (descriptionOrder) {
      case DESC_ORDER_ROLE_NAME_STATE_POSITION -> "RNS";
      case DESC_ORDER_STATE_NAME_ROLE_POSITION -> "SNR";
      case DESC_ORDER_NAME_ROLE_STATE_POSITION -> "NRS";
      case DESC_ORDER_NAME_STATE_ROLE_POSITION -> "NSR";
      case DESC_ORDER_ROLE_STATE_NAME_POSITION -> "RSN";
      case DESC_ORDER_STATE_ROLE_NAME_POSITION -> "SRN";
      default -> "";
    };
  }

  private final Context context;
  private final ImageContents imageContents;
  private final GlobalVariables globalVariables;

  private final DefaultDescription defaultDescription;
  private final EditTextDescription editTextDescription;
  private final NonTextViewsDescription nonTextViewsDescription;
  private final PagerPageDescription pagerPageDescription;
  private final SeekBarDescription seekBarDescription;
  private final SwitchDescription switchDescription;

  public RoleDescriptionExtractor(
      Context context, ImageContents imageContents, GlobalVariables globalVariables) {
    this.context = context;
    this.imageContents = imageContents;
    this.globalVariables = globalVariables;
    defaultDescription = new DefaultDescription(imageContents);
    editTextDescription = new EditTextDescription(imageContents);
    nonTextViewsDescription = new NonTextViewsDescription(imageContents);
    pagerPageDescription = new PagerPageDescription(imageContents);
    seekBarDescription = new SeekBarDescription(imageContents);
    switchDescription = new SwitchDescription(imageContents);
  }

  /**
   * Returns the node role description text in the description order.
   *
   * @param node the node for description
   * @param event the event for description
   */
  public CharSequence nodeRoleDescriptionText(
      AccessibilityNodeInfoCompat node, AccessibilityEvent event) {
    return nodeRoleDescriptionText(node, event, globalVariables.getDescriptionOrder());
  }

  /**
   * Returns the node role description text in the description order.
   *
   * <p>Note: Returns node unlabelled state if the node needs label but doesn't have text info.
   *
   * @param node the node for description
   * @param event the event for description
   * @param descriptionOrder the order of the role description
   */
  public CharSequence nodeRoleDescriptionText(
      AccessibilityNodeInfoCompat node,
      AccessibilityEvent event,
      @DescriptionOrder int descriptionOrder) {
    CharSequence nodeUnlabelledState =
        AccessibilityNodeFeedbackUtils.getUnlabelledNodeDescription(
            Role.getRole(node), node, context, imageContents, globalVariables);
    if (!TextUtils.isEmpty(nodeUnlabelledState)) {
      return nodeUnlabelledState;
    }

    RoleDescription roleDescription = getRoleDescription(node);
    if (roleDescription.shouldIgnoreDescription(node)) {
      return "";
    }
    return joinInOrder(
        descriptionOrder,
        roleDescription.nodeName(node, context, globalVariables),
        roleDescription.nodeRole(node, context, globalVariables),
        roleDescription.nodeState(event, node, context, globalVariables));
  }

  /** Returns seek bar state description text. */
  public CharSequence getSeekBarStateDescription(
      AccessibilityNodeInfoCompat node, AccessibilityEvent event) {
    return seekBarDescription.nodeState(event, node, context, globalVariables);
  }

  /** Returns the node role description of the role. */
  RoleDescription getRoleDescription(AccessibilityNodeInfoCompat node) {
    int role = Role.getRole(node);
    switch (role) {
      case Role.ROLE_SWITCH, Role.ROLE_TOGGLE_BUTTON -> {
        return switchDescription;
      }
      case Role.ROLE_EDIT_TEXT -> {
        return editTextDescription;
      }
      case Role.ROLE_IMAGE, Role.ROLE_IMAGE_BUTTON -> {
        return nonTextViewsDescription;
      }
      case Role.ROLE_SEEK_CONTROL, Role.ROLE_PROGRESS_BAR -> {
        return seekBarDescription;
      }
      case Role.ROLE_PAGER -> {
        return pagerPageDescription;
      }
      case Role.ROLE_DROP_DOWN_LIST -> {
        return defaultDescription;
      }
      default -> {
        // If the parent node is pager, use the pager node description.
        AccessibilityNodeInfoCompat parentNode = node.getParent();
        if (parentNode != null
            && Role.getRole(parentNode) == Role.ROLE_PAGER
            && ConcurrentNodeQueries.hasExactlyOneVisibleChild(parentNode)) {
          return pagerPageDescription;
        }
        return defaultDescription;
      }
    }
  }
}
