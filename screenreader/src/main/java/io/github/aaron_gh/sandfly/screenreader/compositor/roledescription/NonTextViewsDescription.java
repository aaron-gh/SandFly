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
package io.github.aaron_gh.sandfly.screenreader.compositor.roledescription;

import android.content.Context;
import android.text.TextUtils;
import android.view.accessibility.AccessibilityEvent;
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat;
import io.github.aaron_gh.sandfly.screenreader.R;
import io.github.aaron_gh.sandfly.screenreader.compositor.AccessibilityNodeFeedbackUtils;
import io.github.aaron_gh.sandfly.screenreader.compositor.GlobalVariables;
import io.github.aaron_gh.sandfly.screenreader.imagecaption.ImageContents;
import io.github.aaron_gh.sandfly.utils.AccessibilityNodeInfoUtils;
import io.github.aaron_gh.sandfly.utils.Role;

/**
 * Role description for non-text-view {@link Role.ROLE_IMAGE} and {@link Role.ROLE_IMAGE_BUTTON}.
 */
public final class NonTextViewsDescription implements RoleDescription {

  private final ImageContents imageContents;

  NonTextViewsDescription(ImageContents imageContents) {
    this.imageContents = imageContents;
  }

  @Override
  public CharSequence nodeName(
      AccessibilityNodeInfoCompat node, Context context, GlobalVariables globalVariables) {
    return AccessibilityNodeFeedbackUtils.getNodeTextOrLabelOrIdDescription(
        node, context, imageContents, globalVariables);
  }

  @Override
  public CharSequence nodeRole(
      AccessibilityNodeInfoCompat node, Context context, GlobalVariables globalVariables) {
    if (!globalVariables.getSpeakRoles() || node == null) {
      return "";
    }
    if (globalVariables.isRoleSaidBySound(node)) {
      return "";
    }
    CharSequence role = roleText(node, context, globalVariables);
    if (!TextUtils.isEmpty(role) && !globalVariables.isItemTypeSpoken(node)) {
      return "";
    }
    return role;
  }

  private CharSequence roleText(
      AccessibilityNodeInfoCompat node, Context context, GlobalVariables globalVariables) {
    CharSequence nodeRoleDescription =
        AccessibilityNodeFeedbackUtils.getNodeRoleDescription(node, context, globalVariables);
    if (!TextUtils.isEmpty(nodeRoleDescription)) {
      return nodeRoleDescription;
    }

    // An image with no name of its own that the texts inside it name, like a file row of Samsung
    // My Files, which the app reports as an image, reads as those texts, without "Image" or
    // "Button".
    if (TextUtils.isEmpty(
            AccessibilityNodeFeedbackUtils.getNodeTextOrLabelDescription(
                node, context, imageContents, globalVariables))
        && AccessibilityNodeInfoUtils.hasNonActionableSpeakingChildren(node)) {
      return "";
    }

    if (Role.getRole(node) == Role.ROLE_IMAGE
        && AccessibilityNodeInfoUtils.supportsAction(
            node, AccessibilityNodeInfoCompat.ACTION_SELECT)) {
      return node.isAccessibilityFocused() ? context.getString(R.string.value_image) : "";
    } else {
      return AccessibilityNodeFeedbackUtils.getNodeRoleName(node, context);
    }
  }

  @Override
  public CharSequence nodeState(
      AccessibilityEvent event,
      AccessibilityNodeInfoCompat node,
      Context context,
      GlobalVariables globalVariables) {
    CharSequence nodeStateDescription =
        AccessibilityNodeFeedbackUtils.getNodeStateDescription(node, context, globalVariables);
    if (!TextUtils.isEmpty(nodeStateDescription)) {
      return nodeStateDescription;
    }

    CharSequence nodeTextOrLabelOrId =
        AccessibilityNodeFeedbackUtils.getNodeTextOrLabelOrIdDescription(
            node, context, imageContents, globalVariables);
    if (TextUtils.isEmpty(nodeTextOrLabelOrId)
        && !AccessibilityNodeInfoUtils.hasNonActionableSpeakingChildren(node)) {
      return context.getString(R.string.value_unlabelled);
    }
    return "";
  }
}
