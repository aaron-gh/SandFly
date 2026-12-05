/*
 * Copyright (C) 2013 The Android Open Source Project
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

package io.github.aaron_gh.sandfly.screenreader.menurules;

import static io.github.aaron_gh.sandfly.screenreader.analytics.SandFlyAnalytics.MENU_TYPE_LABELING;
import static io.github.aaron_gh.sandfly.screenreader.contextmenu.SandFlyMenuProcessor.ORDER_LABELS;

import android.content.Context;
import android.view.Menu;
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat;
import io.github.aaron_gh.sandfly.screenreader.ActorState;
import io.github.aaron_gh.sandfly.screenreader.Pipeline;
import io.github.aaron_gh.sandfly.screenreader.R;
import io.github.aaron_gh.sandfly.screenreader.analytics.SandFlyAnalytics;
import io.github.aaron_gh.sandfly.screenreader.contextmenu.ContextMenu;
import io.github.aaron_gh.sandfly.screenreader.contextmenu.ContextMenuItem;
import io.github.aaron_gh.sandfly.screenreader.labeling.LabelDialogManager;
import io.github.aaron_gh.sandfly.screenreader.labeling.SandFlyLabelManager;
import io.github.aaron_gh.sandfly.utils.labeling.Label;
import io.github.aaron_gh.sandfly.utils.labeling.LabelManager;
import java.util.ArrayList;
import java.util.List;

/** Rule for generating menu item related to label. */
class RuleUnlabeledNode extends NodeMenuRule {

  private final Pipeline.FeedbackReturner pipeline;
  private final SandFlyAnalytics analytics;
  private final ActorState actorState;

  public RuleUnlabeledNode(
      Pipeline.FeedbackReturner pipeline, ActorState actorState, SandFlyAnalytics analytics) {
    super(
        R.string.pref_show_context_menu_labeling_setting_key,
        R.bool.pref_show_context_menu_labeling_default);
    this.pipeline = pipeline;
    this.analytics = analytics;
    this.actorState = actorState;
  }

  @Override
  public boolean accept(Context context, AccessibilityNodeInfoCompat node) {
    return actorState.getLabelManagerState().supportsLabel(node);
  }

  /** Items with text or a custom label get Add label too, but only unlabelled items get the hint. */
  @Override
  boolean hasHint(Context context, AccessibilityNodeInfoCompat node) {
    LabelManager.State labels = actorState.getLabelManagerState();
    return labels.needsLabel(node) && labels.getLabelIdForNode(node) == Label.NO_ID;
  }

  @Override
  public CharSequence getUserFriendlyMenuName(Context context) {
    return context.getString(R.string.title_labeling_controls);
  }

  @Override
  public List<ContextMenuItem> getMenuItemsForNode(
      Context context, AccessibilityNodeInfoCompat node, boolean includeAncestors) {
    final long viewLabelId = actorState.getLabelManagerState().getLabelIdForNode(node);
    List<ContextMenuItem> menuList = new ArrayList<>();
    ContextMenuItem item;

    if (viewLabelId == Label.NO_ID) {
      item =
          ContextMenu.createMenuItem(
              context,
              Menu.NONE,
              R.id.labeling_breakout_add_label,
              ORDER_LABELS,
              context.getString(R.string.label_dialog_title_add));
      item.setOnMenuItemClickListener(
          (menuItem) -> {
            LabelDialogManager.addLabel(
                context,
                SandFlyLabelManager.labelResourceName(node),
                /* needToRestoreFocus= */ true,
                pipeline);
            analytics.onLocalContextMenuAction(MENU_TYPE_LABELING, item.getItemId());
            return true;
          });

    } else {
      item =
          ContextMenu.createMenuItem(
              context,
              Menu.NONE,
              R.id.labeling_breakout_edit_label,
              ORDER_LABELS,
              context.getString(R.string.label_dialog_title_edit));
      item.setOnMenuItemClickListener(
          (menuItem) -> {
            LabelDialogManager.editLabel(
                context, viewLabelId, /* needToRestoreFocus= */ true, pipeline);
            analytics.onLocalContextMenuAction(MENU_TYPE_LABELING, item.getItemId());
            return true;
          });
    }
    menuList.add(item);

    return menuList;
  }

  @Override
  boolean isSubMenu() {
    return false;
  }
}
