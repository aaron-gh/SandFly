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

package io.github.aaron_gh.sandfly.screenreader.menurules;

import android.content.Context;
import android.view.Menu;
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat;
import io.github.aaron_gh.sandfly.screenreader.Pipeline;
import io.github.aaron_gh.sandfly.screenreader.R;
import io.github.aaron_gh.sandfly.screenreader.contextmenu.ContextMenu;
import io.github.aaron_gh.sandfly.screenreader.contextmenu.ContextMenuItem;
import io.github.aaron_gh.sandfly.screenreader.contextmenu.ContextMenuItem.DeferredType;
import io.github.aaron_gh.sandfly.screenreader.listreading.ListReading;
import java.util.ArrayList;
import java.util.List;
import org.checkerframework.checker.nullness.qual.Nullable;

/**
 * Read new items in this list, or Stop reading new items in this list, in the SandFly menu when the
 * focused item is in a list or is one, outside SandFly.
 */
public class RuleListReading extends NodeMenuRule {
  private final Pipeline.@Nullable FeedbackReturner pipeline;

  public RuleListReading(Pipeline.@Nullable FeedbackReturner pipeline) {
    super(
        R.string.pref_show_context_menu_list_reading_setting_key,
        R.bool.pref_show_context_menu_list_reading_default);
    this.pipeline = pipeline;
  }

  @Override
  public boolean accept(Context context, AccessibilityNodeInfoCompat node) {
    return ListReading.listOf(context, node) != null;
  }

  @Override
  public List<ContextMenuItem> getMenuItemsForNode(
      Context context, AccessibilityNodeInfoCompat node, boolean includeAncestors) {
    List<ContextMenuItem> items = new ArrayList<>();
    AccessibilityNodeInfoCompat list = ListReading.listOf(context, node);
    if (list == null || (!includeAncestors && !list.equals(node))) {
      return items;
    }
    String label = ListReading.actionLabel(context, list);
    if (label == null) {
      return items;
    }
    ContextMenuItem item =
        ContextMenu.createMenuItem(context, Menu.NONE, R.id.list_reading_menu, Menu.NONE, label);
    item.setOnMenuItemClickListener(
        clicked -> {
          if (pipeline != null) {
            ListReading.toggle(context, list, pipeline);
          }
          return true;
        });
    // Said once the menu has closed, so that closing it doesn't cut the confirmation.
    item.setDeferredType(DeferredType.WINDOWS_STABLE);
    item.setSkipRefocusEvents(true);
    items.add(item);
    return items;
  }

  @Override
  CharSequence getUserFriendlyMenuName(Context context) {
    return context.getString(R.string.list_reading_action_on);
  }

  @Override
  boolean isSubMenu() {
    return false;
  }
}
