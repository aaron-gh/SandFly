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
import io.github.aaron_gh.sandfly.screenreader.R;
import io.github.aaron_gh.sandfly.screenreader.contextmenu.ContextMenu;
import io.github.aaron_gh.sandfly.screenreader.contextmenu.ContextMenuItem;
import io.github.aaron_gh.sandfly.screenreader.contextmenu.ContextMenuItem.DeferredType;
import io.github.aaron_gh.sandfly.screenreader.screengrid.ScreenGrid;
import java.util.ArrayList;
import java.util.List;

/** Name this point, in the SandFly menu when the focused item is a cell of the screen grid. */
public class RuleScreenGridPoint extends NodeMenuRule {

  public RuleScreenGridPoint() {
    super(
        R.string.pref_show_context_menu_name_grid_point_setting_key,
        R.bool.pref_show_context_menu_name_grid_point_default);
  }

  @Override
  public boolean accept(Context context, AccessibilityNodeInfoCompat node) {
    return ScreenGrid.isCell(context, node);
  }

  @Override
  public List<ContextMenuItem> getMenuItemsForNode(
      Context context, AccessibilityNodeInfoCompat node, boolean includeAncestors) {
    List<ContextMenuItem> items = new ArrayList<>();
    if (!ScreenGrid.isCell(context, node)) {
      return items;
    }
    ContextMenuItem item =
        ContextMenu.createMenuItem(
            context,
            Menu.NONE,
            R.id.screen_grid_name_point_menu,
            Menu.NONE,
            context.getString(R.string.screen_grid_name_point));
    item.setOnMenuItemClickListener(clicked -> ScreenGrid.nameCell(context, node));
    // The dialog for the name opens once the menu has closed.
    item.setDeferredType(DeferredType.WINDOWS_STABLE);
    item.setSkipRefocusEvents(true);
    items.add(item);
    return items;
  }

  @Override
  CharSequence getUserFriendlyMenuName(Context context) {
    return context.getString(R.string.screen_grid_name_point);
  }

  @Override
  boolean isSubMenu() {
    return false;
  }
}
