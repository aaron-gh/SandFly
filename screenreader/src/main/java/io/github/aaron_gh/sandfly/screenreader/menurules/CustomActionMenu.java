/*
 * Copyright (C) 2014 Google Inc.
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

import static io.github.aaron_gh.sandfly.screenreader.analytics.SandFlyAnalytics.MENU_ITEM_UNKNOWN;
import static io.github.aaron_gh.sandfly.screenreader.analytics.SandFlyAnalytics.MENU_TYPE_CUSTOM_ACTION;
import static io.github.aaron_gh.sandfly.utils.Performance.EVENT_ID_UNTRACKED;

import android.content.Context;
import android.os.Build;
import android.os.Build.VERSION_CODES;
import android.text.TextUtils;
import android.view.Menu;
import android.view.MenuItem;
import android.view.accessibility.AccessibilityNodeInfo;
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat;
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat.AccessibilityActionCompat;
import io.github.aaron_gh.sandfly.screenreader.Feedback;
import io.github.aaron_gh.sandfly.screenreader.Pipeline;
import io.github.aaron_gh.sandfly.screenreader.R;
import io.github.aaron_gh.sandfly.screenreader.analytics.SandFlyAnalytics;
import io.github.aaron_gh.sandfly.screenreader.contextmenu.AbstractOnContextMenuItemClickListener;
import io.github.aaron_gh.sandfly.screenreader.contextmenu.ContextMenu;
import io.github.aaron_gh.sandfly.screenreader.contextmenu.ContextMenuItem;
import io.github.aaron_gh.sandfly.screenreader.contextmenu.ContextMenuItem.DeferredType;
import io.github.aaron_gh.sandfly.screenreader.SandFlyService;
import io.github.aaron_gh.sandfly.screenreader.applauncher.AppNameSearch;
import io.github.aaron_gh.sandfly.screenreader.applauncher.HomeScreenApps;
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.HomeScreenPages;
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.PictureInPictureItem;
import io.github.aaron_gh.sandfly.screenreader.gesture.OpenAppActions;
import io.github.aaron_gh.sandfly.screenreader.listreading.ListReading;
import io.github.aaron_gh.sandfly.screenreader.macros.MacroRunner;
import io.github.aaron_gh.sandfly.screenreader.macros.Macros;
import io.github.aaron_gh.sandfly.screenreader.overview.RecentTasks;
import io.github.aaron_gh.sandfly.screenreader.scripting.ScriptItemAction;
import io.github.aaron_gh.sandfly.screenreader.scripting.Scripts;
import io.github.aaron_gh.sandfly.utils.AccessibilityNodeInfoUtils;
import io.github.aaron_gh.sandfly.utils.FeatureSupport;
import io.github.aaron_gh.sandfly.utils.Performance.EventId;
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils;
import io.github.aaron_gh.sandfly.libraries.utils.log.LogUtils;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.checkerframework.checker.nullness.qual.Nullable;

/** Adds custom actions to the talkback context menu. */
public class CustomActionMenu implements NodeMenu {
  public static final int CUSTOM_ACTION_GROUP_ID = 1;
  private static final int SCRIPT_ACTION_ID = 0x5c000000;
  private static final int MACRO_ACTION_ID = 0x5a000000;
  /** Macros with a Show in Actions only when condition, which select Actions automatically. */
  private static final int CONDITIONED_MACRO_ACTION_ID = 0x59000000;
  private static final int OPEN_IN_SPLIT_ACTION_ID = 0x5bffffff;
  private static final int LIST_READING_ACTION_ID = 0x5bfffffe;
  private static final int PIP_CONTROL_ACTION_ID = 0x5b000000;
  private static final String TAG = "CustomActionMenu";
  private final Pipeline.FeedbackReturner pipeline;
  SandFlyAnalytics analytics;

  public CustomActionMenu(Pipeline.FeedbackReturner pipeline, SandFlyAnalytics analytics) {
    this.pipeline = pipeline;
    this.analytics = analytics;
  }

  @Override
  public boolean accept(Context context, AccessibilityNodeInfoCompat node) {
    return acceptCustomActionMenu(node)
        || !Scripts.itemActions(node).isEmpty()
        || PictureInPictureItem.isItem(node)
        || !macrosOf(context, node).isEmpty()
        || listOf(context, node) != null;
  }

  /**
   * The list whose new items Read new items in this list reads for {@code node}: the list it is in,
   * or the list itself. Null outside a list, in SandFly, and before the device is first unlocked.
   */
  private static @Nullable AccessibilityNodeInfoCompat listOf(
      Context context, AccessibilityNodeInfoCompat node) {
    if (TextUtils.equals(node.getPackageName(), context.getPackageName())
        || !ListReading.isAvailable(context)) {
      return null;
    }
    return ListReading.listAround(node);
  }

  /**
   * Whether {@code item} is Read new items in this list or Stop reading new items in this list,
   * which every item in a list lists.
   */
  public static boolean isListReadingItem(ContextMenuItem item) {
    return item.getGroupId() == CUSTOM_ACTION_GROUP_ID
        && item.getItemId() == LIST_READING_ACTION_ID;
  }

  /**
   * The user's macros listed in the Actions menu of {@code node}'s app, without those whose
   * Actions condition isn't met now.
   */
  private static List<Macros.Macro> macrosOf(Context context, AccessibilityNodeInfoCompat node) {
    List<Macros.Macro> macros =
        Macros.inActionsOf(
            SharedPreferencesUtils.getSharedPreferences(context), node.getPackageName());
    SandFlyService service = SandFlyService.getInstance();
    if (macros.isEmpty() || service == null) {
      return macros;
    }
    return MacroRunner.shownInActions(service, node, macros);
  }

  /**
   * Whether {@code item} runs one of the user's macros without a Show in Actions only when
   * condition, which every item of an app can list. Macros with a condition aren't counted.
   */
  public static boolean isMacroItem(ContextMenuItem item) {
    return item.getGroupId() == CUSTOM_ACTION_GROUP_ID
        && item.getItemId() >= MACRO_ACTION_ID
        && item.getItemId() < MACRO_ACTION_ID + MAX_MACRO_ITEMS;
  }

  private static final int MAX_MACRO_ITEMS = 0x10000;

  private static boolean acceptCustomActionMenu(AccessibilityNodeInfoCompat node) {
    List<AccessibilityActionCompat> actions = node.getActionList();
    return (actions != null && !actions.isEmpty());
  }

  @Override
  public List<ContextMenuItem> getMenuItemsForNode(
      Context context, AccessibilityNodeInfoCompat node, boolean includeAncestors) {
    List<ContextMenuItem> customItems = new ArrayList<>();
    List<ScriptItemAction> scriptActions = Scripts.itemActions(node);
    addScriptItems(context, scriptActions, /* first= */ true, customItems);
    HashSet<AccessibilityNodeInfoCompat> visitedNodes = new HashSet<>();
    if (acceptCustomActionMenu(node)) {
      // The app's actions go in a list of their own: the search up the ancestors stops at the first
      // node that has any, and the scripts' actions placed first aren't the app's.
      List<ContextMenuItem> appItems = new ArrayList<>();
      populateCustomMenuItemsForNode(context, node, appItems, includeAncestors, visitedNodes);
      customItems.addAll(appItems);
    }
    addOpenInSplitItem(context, node, customItems);
    addPictureInPictureControls(context, node, customItems);
    addScriptItems(context, scriptActions, /* first= */ false, customItems);
    addMacroItems(context, node, customItems);
    addListReadingItem(context, node, customItems);
    return customItems;
  }

  /** Adds Read new items in this list, or Stop reading new items in this list, in a list. */
  private void addListReadingItem(
      Context context, AccessibilityNodeInfoCompat node, List<ContextMenuItem> menu) {
    AccessibilityNodeInfoCompat list = listOf(context, node);
    if (list == null) {
      return;
    }
    String label = ListReading.actionLabel(context, list);
    if (label == null) {
      return;
    }
    ContextMenuItem item =
        ContextMenu.createMenuItem(
            context, CUSTOM_ACTION_GROUP_ID, LIST_READING_ACTION_ID, Menu.NONE, label);
    item.setOnMenuItemClickListener(
        clicked -> {
          ListReading.toggle(context, list, pipeline);
          return true;
        });
    item.setDeferredType(DeferredType.WINDOWS_STABLE);
    item.setSkipRefocusEvents(true);
    item.setCheckable(false);
    menu.add(item);
  }

  /** Adds the user's macros for the node's app, and for all apps, that are shown in Actions. */
  private static void addMacroItems(
      Context context, AccessibilityNodeInfoCompat node, List<ContextMenuItem> menu) {
    List<Macros.Macro> macros = macrosOf(context, node);
    for (int i = 0; i < macros.size() && i < MAX_MACRO_ITEMS; i++) {
      Macros.Macro macro = macros.get(i);
      String id = macro.getId();
      int base =
          macro.getActionsCondition().getClauses().isEmpty()
              ? MACRO_ACTION_ID
              : CONDITIONED_MACRO_ACTION_ID;
      ContextMenuItem item =
          ContextMenu.createMenuItem(
              context, CUSTOM_ACTION_GROUP_ID, base + i, Menu.NONE, macro.getName());
      item.setOnMenuItemClickListener(
          clicked -> {
            MacroRunner.run(id, /* sayNotMet= */ true);
            return true;
          });
      item.setDeferredType(DeferredType.WINDOWS_STABLE);
      item.setSkipRefocusEvents(true);
      item.setCheckable(false);
      menu.add(item);
    }
  }

  /** Adds Open in split screen to an app's icon in the launcher. */
  private void addOpenInSplitItem(
      Context context, AccessibilityNodeInfoCompat node, List<ContextMenuItem> menu) {
    SandFlyService service = SandFlyService.getInstance();
    if (service == null
        || !HomeScreenPages.isHomePackage(context, node.getPackageName())
        || !RecentTasks.isAvailable(context)) {
      return;
    }
    OpenAppActions.App app = HomeScreenApps.find(node.getText(), node.getContentDescription());
    if (app == null) {
      return;
    }
    ContextMenuItem item =
        ContextMenu.createMenuItem(
            context,
            CUSTOM_ACTION_GROUP_ID,
            OPEN_IN_SPLIT_ACTION_ID,
            Menu.NONE,
            context.getString(R.string.split_screen_open));
    item.setOnMenuItemClickListener(
        clicked -> {
          AppNameSearch.openInSplit(service, pipeline, app);
          return true;
        });
    item.setDeferredType(DeferredType.WINDOWS_STABLE);
    item.setSkipRefocusEvents(true);
    item.setCheckable(false);
    menu.add(item);
  }

  /**
   * Adds the controls of a picture-in-picture window and of its menu to the window's item, which
   * swipes focus as one item.
   */
  private void addPictureInPictureControls(
      Context context, AccessibilityNodeInfoCompat node, List<ContextMenuItem> menu) {
    SandFlyService service = SandFlyService.getInstance();
    if (service == null || !PictureInPictureItem.isItem(node)) {
      return;
    }
    List<PictureInPictureItem.Control> controls = PictureInPictureItem.controls(service, node);
    for (int i = 0; i < controls.size(); i++) {
      PictureInPictureItem.Control control = controls.get(i);
      ContextMenuItem item =
          ContextMenu.createMenuItem(
              context,
              CUSTOM_ACTION_GROUP_ID,
              PIP_CONTROL_ACTION_ID + i,
              Menu.NONE,
              control.getLabel());
      item.setOnMenuItemClickListener(
          clicked ->
              pipeline.returnFeedback(
                  EVENT_ID_UNTRACKED,
                  Feedback.nodeAction(control.getNode(), AccessibilityNodeInfoCompat.ACTION_CLICK)
                      .vibration(R.array.view_clicked_pattern)));
      item.setDeferredType(DeferredType.WINDOWS_STABLE);
      item.setSkipRefocusEvents(true);
      item.setCheckable(false);
      menu.add(item);
    }
  }

  /**
   * Adds the scripts' actions that go before the app's actions when {@code first}, or the others,
   * which go after them.
   */
  private static void addScriptItems(
      Context context, List<ScriptItemAction> actions, boolean first, List<ContextMenuItem> menu) {
    for (int i = 0; i < actions.size(); i++) {
      ScriptItemAction action = actions.get(i);
      if (action.getFirst() != first) {
        continue;
      }
      ContextMenuItem item =
          ContextMenu.createMenuItem(
              context, CUSTOM_ACTION_GROUP_ID, SCRIPT_ACTION_ID + i, Menu.NONE, action.getTitle());
      item.setOnMenuItemClickListener(
          clicked -> {
            action.run();
            return true;
          });
      item.setDeferredType(DeferredType.WINDOWS_STABLE);
      item.setSkipRefocusEvents(true);
      item.setCheckable(false);
      menu.add(item);
    }
  }

  /**
   * Populates a menu with the context menu items for a node, searching up its ancestor hierarchy if
   * the current node has no custom actions.
   *
   * @param context The parent context.
   * @param node The node to process
   * @param includeAncestors sets to {@code false} not to search its ancestor
   * @param visitedNodes keeps all traversed node
   */
  private void populateCustomMenuItemsForNode(
      Context context,
      AccessibilityNodeInfoCompat node,
      List<ContextMenuItem> menu,
      boolean includeAncestors,
      Set<AccessibilityNodeInfoCompat> visitedNodes) {
    if (node == null) {
      return;
    }
    if (visitedNodes.contains(node)) {
      LogUtils.w(TAG, "View node tree contains a loop.");
      return;
    }
    visitedNodes.add(node);

    for (AccessibilityActionCompat action : node.getActionList()) {
      CharSequence label = "";
      int id = action.getId();
      // On Android O, sometime TalkBack get fails on performing actions (mostly on notification
      // shelf). And deferring the action make the but unreproducible. REFERTO.
      boolean deferToWindowsSrable = false;

      if (AccessibilityNodeInfoUtils.isCustomAction(action)) {
        label = action.getLabel();
      } else if (id == AccessibilityNodeInfoCompat.ACTION_DISMISS) {
        label = context.getString(R.string.title_action_dismiss);
        deferToWindowsSrable = true;
      } else if (id == AccessibilityNodeInfoCompat.ACTION_EXPAND) {
        label = context.getString(R.string.title_action_expand);
        deferToWindowsSrable = true;
      } else if (id == AccessibilityNodeInfoCompat.ACTION_COLLAPSE) {
        label = context.getString(R.string.title_action_collapse);
        deferToWindowsSrable = true;
      } else if (FeatureSupport.supportDragAndDrop()) {
        if (id == AccessibilityNodeInfo.AccessibilityAction.ACTION_DRAG_START.getId()) {
          // TODO: Replace with AndroidX constants
          label =
              action.getLabel() == null
                  ? context.getString(R.string.title_action_drag_start)
                  : action.getLabel();
        } else if (id == AccessibilityNodeInfo.AccessibilityAction.ACTION_DRAG_DROP.getId()) {
          label =
              action.getLabel() == null
                  ? context.getString(R.string.title_action_drag_drop)
                  : action.getLabel();
        } else if (id == AccessibilityNodeInfo.AccessibilityAction.ACTION_DRAG_CANCEL.getId()) {
          label =
              action.getLabel() == null
                  ? context.getString(R.string.title_action_drag_cancel)
                  : action.getLabel();
        }
      }

      if (TextUtils.isEmpty(label)) {
        continue;
      }

      ContextMenuItem item =
          ContextMenu.createMenuItem(context, CUSTOM_ACTION_GROUP_ID, id, Menu.NONE, label);
      item.setOnMenuItemClickListener(
          new CustomMenuItemClickListener(id, node, pipeline, analytics));
      if ((Build.VERSION.SDK_INT == VERSION_CODES.O || Build.VERSION.SDK_INT == VERSION_CODES.O_MR1)
          && deferToWindowsSrable) {
        item.setDeferredType(DeferredType.WINDOWS_STABLE);
      }
      // Skips focus and window events for the copy action.
      if (TextUtils.equals(context.getString(R.string.title_action_copy), action.getLabel())) {
        item.setSkipRefocusEvents(true);
        item.setSkipWindowEvents(true);
      }
      item.setCheckable(false);
      menu.add(item);
    }

    if (!includeAncestors) {
      return;
    }

    if (menu.isEmpty()) {
      populateCustomMenuItemsForNode(
          context, node.getParent(), menu, /* includeAncestors= */ true, visitedNodes);
    }
  }

  /** Listener may be shared by multi-contextItems. */
  private static class CustomMenuItemClickListener extends AbstractOnContextMenuItemClickListener {
    private final int id;

    CustomMenuItemClickListener(
        int id,
        AccessibilityNodeInfoCompat node,
        Pipeline.FeedbackReturner pipeline,
        SandFlyAnalytics analytics) {
      super(node, pipeline, analytics);
      this.id = id;
    }

    @Override
    public boolean onMenuItemClick(MenuItem item) {
      try {
        EventId eventId = EVENT_ID_UNTRACKED; // Not tracking performance of menu events.
        boolean ret =
            pipeline.returnFeedback(
                eventId, Feedback.nodeAction(node, id).vibration(R.array.view_clicked_pattern));
        switch (id) {
          case AccessibilityNodeInfoCompat.ACTION_DISMISS,
              AccessibilityNodeInfoCompat.ACTION_EXPAND,
              AccessibilityNodeInfoCompat.ACTION_COLLAPSE ->
              analytics.onLocalContextMenuAction(MENU_TYPE_CUSTOM_ACTION, id);
          default -> analytics.onLocalContextMenuAction(MENU_TYPE_CUSTOM_ACTION, MENU_ITEM_UNKNOWN);
        }

        return ret;
      } finally {
        clear();
      }
    }
  }
}
