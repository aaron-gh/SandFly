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

import static io.github.aaron_gh.sandfly.screenreader.Feedback.EditText.Action.COPY;
import static io.github.aaron_gh.sandfly.screenreader.Feedback.EditText.Action.CURSOR_TO_BEGINNING;
import static io.github.aaron_gh.sandfly.screenreader.Feedback.EditText.Action.CURSOR_TO_END;
import static io.github.aaron_gh.sandfly.screenreader.Feedback.EditText.Action.CUT;
import static io.github.aaron_gh.sandfly.screenreader.Feedback.EditText.Action.END_SELECT;
import static io.github.aaron_gh.sandfly.screenreader.Feedback.EditText.Action.PASTE;
import static io.github.aaron_gh.sandfly.screenreader.Feedback.EditText.Action.SELECT_ALL;
import static io.github.aaron_gh.sandfly.screenreader.Feedback.EditText.Action.START_SELECT;
import static io.github.aaron_gh.sandfly.screenreader.analytics.SandFlyAnalytics.MENU_TYPE_EDIT_OPTIONS;
import static io.github.aaron_gh.sandfly.utils.Performance.EVENT_ID_UNTRACKED;

import android.content.Context;
import android.text.TextUtils;
import android.view.Menu;
import android.view.MenuItem;
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat;
import io.github.aaron_gh.sandfly.screenreader.ActorState;
import io.github.aaron_gh.sandfly.screenreader.Feedback;
import io.github.aaron_gh.sandfly.screenreader.Pipeline;
import io.github.aaron_gh.sandfly.screenreader.R;
import io.github.aaron_gh.sandfly.screenreader.SandFlyService;
import io.github.aaron_gh.sandfly.screenreader.granularediting.GranularEditing;
import io.github.aaron_gh.sandfly.screenreader.math.MathEditor;
import io.github.aaron_gh.sandfly.screenreader.analytics.SandFlyAnalytics;
import io.github.aaron_gh.sandfly.screenreader.contextmenu.AbstractOnContextMenuItemClickListener;
import io.github.aaron_gh.sandfly.screenreader.contextmenu.ContextMenu;
import io.github.aaron_gh.sandfly.screenreader.contextmenu.ContextMenuItem;
import io.github.aaron_gh.sandfly.screenreader.contextmenu.ContextMenuItem.DeferredType;
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.AccessibilityFocusMonitor;
import io.github.aaron_gh.sandfly.utils.AccessibilityNodeInfoUtils;
import io.github.aaron_gh.sandfly.utils.FormFactorUtils;
import io.github.aaron_gh.sandfly.utils.Performance.EventId;
import io.github.aaron_gh.sandfly.utils.Role;
import java.util.ArrayList;
import java.util.List;

/** Adds edit options to the talkback context menu. */
public class EditingAndSelectingMenu implements NodeMenu {
  private final Pipeline.FeedbackReturner pipeline;
  private final ActorState actorState;
  private final AccessibilityFocusMonitor accessibilityFocusMonitor;
  SandFlyAnalytics analytics;
  private final boolean isAndroidWear;

  public EditingAndSelectingMenu(
      Pipeline.FeedbackReturner pipeline,
      ActorState actorState,
      AccessibilityFocusMonitor accessibilityFocusMonitor,
      SandFlyAnalytics analytics) {
    this.pipeline = pipeline;
    this.actorState = actorState;
    this.accessibilityFocusMonitor = accessibilityFocusMonitor;
    this.analytics = analytics;
    isAndroidWear = FormFactorUtils.isAndroidWear();
  }

  @Override
  public boolean accept(Context context, AccessibilityNodeInfoCompat node) {
    if (isDirectEditOrSelectableText(node)) {
      return true;
    }
    return accessibilityFocusMonitor.getEditingNodeFromFocusedKeyboard(node) != null;
  }

  private static boolean isDirectEditOrSelectableText(AccessibilityNodeInfoCompat node) {
    // An edit box offers its editing options while it has accessibility focus, without having to
    // be in it first.
    return Role.getRole(node) == Role.ROLE_EDIT_TEXT
        || AccessibilityNodeInfoUtils.isNonEditableSelectableText(node);
  }

  @Override
  public List<ContextMenuItem> getMenuItemsForNode(
      Context context, AccessibilityNodeInfoCompat node, boolean includeAncestors) {
    List<ContextMenuItem> editingItems = new ArrayList<>();
    AccessibilityNodeInfoCompat editingNode =
        accessibilityFocusMonitor.getEditingNodeFromFocusedKeyboard(node);
    if (editingNode != null) {
      // Apply edit options on the editing node, instead of the focused node, which can itself be a
      // text field, such as the search field of a keyboard.
      populateEditingAndSelectingMenuItemsForNode(context, editingNode, editingItems);
    } else if (isDirectEditOrSelectableText(node)) {
      populateEditingAndSelectingMenuItemsForNode(context, node, editingItems);
    }
    return editingItems;
  }

  /**
   * Populates a menu with the context menu items for a node, searching up its ancestor hierarchy if
   * the current node has no editing actions.
   *
   * @param context The parent context.
   * @param node The node to process
   */
  private void populateEditingAndSelectingMenuItemsForNode(
      Context context, AccessibilityNodeInfoCompat node, List<ContextMenuItem> items) {
    if (Role.getRole(node) == Role.ROLE_EDIT_TEXT
        && AccessibilityNodeInfoUtils.supportsAnyAction(
            node,
            AccessibilityNodeInfoCompat.ACTION_SET_SELECTION,
            AccessibilityNodeInfoCompat.ACTION_PREVIOUS_AT_MOVEMENT_GRANULARITY)) {
      ContextMenuItem moveToBeginning =
          ContextMenu.createMenuItem(
              context,
              Menu.NONE,
              R.id.edittext_breakout_move_to_beginning,
              Menu.NONE,
              context.getString(R.string.title_edittext_breakout_move_to_beginning));
      items.add(moveToBeginning);
    }

    if (Role.getRole(node) == Role.ROLE_EDIT_TEXT
        && AccessibilityNodeInfoUtils.supportsAnyAction(
            node,
            AccessibilityNodeInfoCompat.ACTION_SET_SELECTION,
            AccessibilityNodeInfoCompat.ACTION_NEXT_AT_MOVEMENT_GRANULARITY)) {
      ContextMenuItem moveToEnd =
          ContextMenu.createMenuItem(
              context,
              Menu.NONE,
              R.id.edittext_breakout_move_to_end,
              Menu.NONE,
              context.getString(R.string.title_edittext_breakout_move_to_end));
      items.add(moveToEnd);
    }

    // TODO: We can remove the condition of form factor if action supported logic is completed at
    //  the wear framework side.
    if (!isAndroidWear
        && Role.getRole(node) == Role.ROLE_EDIT_TEXT
        && AccessibilityNodeInfoUtils.supportsAnyAction(
            node, AccessibilityNodeInfoCompat.ACTION_CUT)) {
      ContextMenuItem cut =
          ContextMenu.createMenuItem(
              context,
              Menu.NONE,
              R.id.edittext_breakout_cut,
              Menu.NONE,
              context.getString(android.R.string.cut));
      items.add(cut);
    }

    // An edit box with no selection copies all its text.
    if (!isAndroidWear
        && (AccessibilityNodeInfoUtils.supportsAnyAction(
                node, AccessibilityNodeInfoCompat.ACTION_COPY)
            || hasCopyableText(node))) {
      ContextMenuItem copy =
          ContextMenu.createMenuItem(
              context,
              Menu.NONE,
              R.id.edittext_breakout_copy,
              Menu.NONE,
              context.getString(android.R.string.copy));
      items.add(copy);
    }

    // Apps offer Paste only in the field with input focus, which Paste gives the edit box first.
    if (!isAndroidWear
        && Role.getRole(node) == Role.ROLE_EDIT_TEXT
        && (AccessibilityNodeInfoUtils.supportsAnyAction(
                node, AccessibilityNodeInfoCompat.ACTION_PASTE)
            || (node.isEditable() && !node.isFocused()))) {
      ContextMenuItem paste =
          ContextMenu.createMenuItem(
              context,
              Menu.NONE,
              R.id.edittext_breakout_paste,
              Menu.NONE,
              context.getString(android.R.string.paste));
      items.add(paste);
    }

    if (!isAndroidWear
        && AccessibilityNodeInfoUtils.supportsAnyAction(
            node, AccessibilityNodeInfoCompat.ACTION_SET_SELECTION)
        && AccessibilityNodeInfoUtils.getText(node) != null) {
      ContextMenuItem select =
          ContextMenu.createMenuItem(
              context,
              Menu.NONE,
              R.id.edittext_breakout_select_all,
              Menu.NONE,
              context.getString(android.R.string.selectAll));
      items.add(select);
    }

    if (!node.isPassword()) {
      items.add(
          ContextMenu.createMenuItem(
              context,
              Menu.NONE,
              R.id.edittext_breakout_granular_editing,
              Menu.NONE,
              context.getString(R.string.granular_editing_title)));
      items.add(
          ContextMenu.createMenuItem(
              context,
              Menu.NONE,
              R.id.edittext_breakout_insert_math,
              Menu.NONE,
              context.getString(R.string.math_editor_title)));
    }

    // TODO Use a checkable menu item once supported.
    if (!isAndroidWear) {
      final ContextMenuItem selectionMode;
      if (actorState.getDirectionNavigation().isSelectionModeActive()) {
        selectionMode =
            ContextMenu.createMenuItem(
                context,
                Menu.NONE,
                R.id.edittext_breakout_end_selection_mode,
                Menu.NONE,
                context.getString(R.string.title_edittext_breakout_end_selection_mode));
      } else {
        selectionMode =
            ContextMenu.createMenuItem(
                context,
                Menu.NONE,
                R.id.edittext_breakout_start_selection_mode,
                Menu.NONE,
                context.getString(R.string.title_edittext_breakout_start_selection_mode));
      }
      items.add(selectionMode);
    }

    EditingMenuItemClickListener listener =
        new EditingMenuItemClickListener(node, pipeline, analytics);
    for (ContextMenuItem item : items) {
      item.setOnMenuItemClickListener(listener);
      // Skip window and focued event for edit options, REFERTO.
      item.setSkipRefocusEvents(true);
      item.setSkipWindowEvents(true);
      item.setDeferredType(DeferredType.ACCESSIBILITY_FOCUS_RECEIVED);
    }
  }

  /** Returns whether {@code node} is an edit box with text of its own that may be copied. */
  private static boolean hasCopyableText(AccessibilityNodeInfoCompat node) {
    return Role.getRole(node) == Role.ROLE_EDIT_TEXT
        && !node.isPassword()
        && !node.isShowingHintText()
        && !AccessibilityNodeInfoUtils.isEmptyEditTextRegardlessOfHint(node)
        && !TextUtils.isEmpty(AccessibilityNodeInfoUtils.getText(node));
  }

  /** Listener may be shared by multi-contextItems. */
  private static class EditingMenuItemClickListener extends AbstractOnContextMenuItemClickListener {

    public EditingMenuItemClickListener(
        AccessibilityNodeInfoCompat node,
        Pipeline.FeedbackReturner pipeline,
        SandFlyAnalytics analytics) {
      super(node, pipeline, analytics);
    }

    @Override
    public boolean onMenuItemClick(MenuItem item) {
      try {
        if (item == null) {
          return true;
        }

        final int itemId = item.getItemId();
        analytics.onLocalContextMenuAction(MENU_TYPE_EDIT_OPTIONS, itemId);
        if (needsInputFocus(itemId)) {
          focusInput();
        }
        final boolean result;
        EventId eventId = EVENT_ID_UNTRACKED; // Not tracking performance for menu events.
        if (itemId == R.id.edittext_breakout_move_to_beginning) {
          result = pipeline.returnFeedback(eventId, Feedback.edit(node, CURSOR_TO_BEGINNING));
        } else if (itemId == R.id.edittext_breakout_move_to_end) {
          result = pipeline.returnFeedback(eventId, Feedback.edit(node, CURSOR_TO_END));
        } else if (itemId == R.id.edittext_breakout_cut) {
          result = pipeline.returnFeedback(eventId, Feedback.edit(node, CUT));
        } else if (itemId == R.id.edittext_breakout_copy) {
          result = pipeline.returnFeedback(eventId, Feedback.edit(node, COPY));
        } else if (itemId == R.id.edittext_breakout_paste) {
          result = pipeline.returnFeedback(eventId, Feedback.edit(node, PASTE));
        } else if (itemId == R.id.edittext_breakout_select_all
            && !TextUtils.isEmpty(AccessibilityNodeInfoUtils.getText(node))) {
          result = pipeline.returnFeedback(eventId, Feedback.edit(node, SELECT_ALL));
        } else if (itemId == R.id.edittext_breakout_granular_editing) {
          SandFlyService service = SandFlyService.getInstance();
          result = service != null && GranularEditing.open(service, node);
        } else if (itemId == R.id.edittext_breakout_insert_math) {
          SandFlyService service = SandFlyService.getInstance();
          result = service != null && MathEditor.open(service, node);
        } else if (itemId == R.id.edittext_breakout_start_selection_mode) {
          result = pipeline.returnFeedback(eventId, Feedback.edit(node, START_SELECT));
        } else if (itemId == R.id.edittext_breakout_end_selection_mode) {
          result = pipeline.returnFeedback(eventId, Feedback.edit(node, END_SELECT));
        } else {
          result = false;
        }

        if (!result) {
          pipeline.returnFeedback(eventId, Feedback.sound(R.raw.complete));
        }
        return true;
      } finally {
        clear();
      }
    }

    /**
     * Returns whether the option acts on the edit box's selection or cursor, which the app only
     * changes or uses in the field with input focus.
     */
    private static boolean needsInputFocus(int itemId) {
      return itemId == R.id.edittext_breakout_move_to_beginning
          || itemId == R.id.edittext_breakout_move_to_end
          || itemId == R.id.edittext_breakout_cut
          || itemId == R.id.edittext_breakout_paste
          || itemId == R.id.edittext_breakout_select_all
          || itemId == R.id.edittext_breakout_start_selection_mode;
    }

    /** Gives an edit box that only has accessibility focus input focus as well. */
    private void focusInput() {
      if (Role.getRole(node) == Role.ROLE_EDIT_TEXT && node.isEditable() && !node.isFocused()) {
        node.performAction(AccessibilityNodeInfoCompat.ACTION_FOCUS);
      }
    }
  }
}
