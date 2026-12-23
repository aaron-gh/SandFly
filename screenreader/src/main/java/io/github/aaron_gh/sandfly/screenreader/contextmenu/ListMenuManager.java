/*
 * Copyright (C) 2015 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package io.github.aaron_gh.sandfly.screenreader.contextmenu;

import static android.view.ViewGroup.LayoutParams.WRAP_CONTENT;
import static android.widget.LinearLayout.HORIZONTAL;
import static android.widget.LinearLayout.VERTICAL;
import static io.github.aaron_gh.sandfly.screenreader.Feedback.Focus.Action.CACHE;
import static io.github.aaron_gh.sandfly.screenreader.Feedback.Focus.Action.CLEAR_CACHED;
import static io.github.aaron_gh.sandfly.screenreader.Feedback.Focus.Action.MUTE_NEXT_FOCUS;
import static io.github.aaron_gh.sandfly.screenreader.Feedback.Focus.Action.RESTORE_ON_NEXT_WINDOW;
import static io.github.aaron_gh.sandfly.screenreader.Feedback.Speech.Action.SAVE_LAST;
import static io.github.aaron_gh.sandfly.screenreader.contextmenu.ListMenuManager.MenuId.COMMANDS;
import static io.github.aaron_gh.sandfly.screenreader.contextmenu.ListMenuManager.MenuId.CONTEXT;
import static io.github.aaron_gh.sandfly.screenreader.contextmenu.ListMenuManager.MenuId.CUSTOM_ACTION;
import static io.github.aaron_gh.sandfly.screenreader.contextmenu.ListMenuManager.MenuId.EDITING;
import static io.github.aaron_gh.sandfly.screenreader.contextmenu.ListMenuManager.MenuId.BRAILLE_COMMAND_PROFILE;
import static io.github.aaron_gh.sandfly.screenreader.contextmenu.ListMenuManager.MenuId.GESTURE_PROFILE;
import static io.github.aaron_gh.sandfly.screenreader.contextmenu.ListMenuManager.MenuId.LANGUAGE;
import static io.github.aaron_gh.sandfly.screenreader.contextmenu.ListMenuManager.MenuId.SETTINGS_PROFILE;
import static io.github.aaron_gh.sandfly.screenreader.contextmenu.ListMenuManager.MenuId.SPLIT_SCREEN;
import static io.github.aaron_gh.sandfly.screenreader.contextmenu.ListMenuManager.MenuId.TEXT_ENTITIES;
import static io.github.aaron_gh.sandfly.screenreader.contextmenu.ListMenuManager.MenuId.VOICE_PROFILE;
import static io.github.aaron_gh.sandfly.screenreader.eventprocessor.EventState.EVENT_SKIP_FOCUS_SYNC_FROM_VIEW_FOCUSED;

import android.accessibilityservice.AccessibilityService;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.view.ContextThemeWrapper;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewGroup.LayoutParams;
import android.view.accessibility.AccessibilityEvent;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import androidx.annotation.VisibleForTesting;
import androidx.core.content.res.ResourcesCompat;
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat;
import io.github.aaron_gh.sandfly.screenreader.ActorState;
import io.github.aaron_gh.sandfly.screenreader.Feedback;
import io.github.aaron_gh.sandfly.screenreader.Pipeline;
import io.github.aaron_gh.sandfly.screenreader.R;
import io.github.aaron_gh.sandfly.screenreader.SandFlyService;
import io.github.aaron_gh.sandfly.screenreader.actor.DimScreenActor;
import io.github.aaron_gh.sandfly.screenreader.commands.CommandMenus;
import io.github.aaron_gh.sandfly.screenreader.commands.ListGrid;
import io.github.aaron_gh.sandfly.screenreader.commands.Commands;
import io.github.aaron_gh.sandfly.screenreader.analytics.SandFlyAnalytics;
import io.github.aaron_gh.sandfly.screenreader.contextmenu.ContextMenuItem.DeferredType;
import io.github.aaron_gh.sandfly.screenreader.contextmenu.radial.RadialMenuController;
import io.github.aaron_gh.sandfly.screenreader.eventprocessor.EventState;
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.AccessibilityFocusMonitor;
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.record.FocusActionRecord;
import io.github.aaron_gh.sandfly.screenreader.gesture.GestureHints;
import io.github.aaron_gh.sandfly.screenreader.gesture.GestureShortcutMapping;
import io.github.aaron_gh.sandfly.screenreader.macros.Macros;
import io.github.aaron_gh.sandfly.screenreader.menurules.NodeMenuRuleProcessor;
import io.github.aaron_gh.sandfly.utils.AccessibilityEventListener;
import io.github.aaron_gh.sandfly.utils.AccessibilityServiceCompatUtils;
import io.github.aaron_gh.sandfly.utils.DisplayUtils;
import io.github.aaron_gh.sandfly.utils.FormFactorUtils;
import io.github.aaron_gh.sandfly.utils.Performance.EventId;
import io.github.aaron_gh.sandfly.utils.SettingsUtils;
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils;
import io.github.aaron_gh.sandfly.utils.input.WindowEventInterpreter;
import io.github.aaron_gh.sandfly.utils.input.WindowEventInterpreter.EventInterpretation;
import io.github.aaron_gh.sandfly.utils.input.WindowEventInterpreter.WindowEventHandler;
import io.github.aaron_gh.sandfly.utils.material.A11yAlertDialogWrapper;
import io.github.aaron_gh.sandfly.utils.monitor.ScreenMonitor;
import io.github.aaron_gh.sandfly.utils.output.FeedbackItem;
import io.github.aaron_gh.sandfly.utils.output.SpeechController;
import io.github.aaron_gh.sandfly.utils.output.SpeechController.SpeakOptions;
import io.github.aaron_gh.sandfly.utils.widget.DialogUtils;
import io.github.aaron_gh.sandfly.libraries.utils.log.LogUtils;
import com.google.common.collect.ImmutableList;
import com.google.errorprone.annotations.CanIgnoreReturnValue;
import java.util.ArrayList;
import java.util.List;
import java.util.function.IntConsumer;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;

/**
 * Controls list-style context menus.
 *
 * <p>Some context menu actions need to restore focus from last active window, for instance, "Read
 * from next", and some would be reset with {@link AccessibilityEvent#TYPE_WINDOWS_CHANGED}, for
 * example, "Navigation granularity", so we need to do these actions in target active window. We
 * rely on event {@link AccessibilityEvent#TYPE_VIEW_ACCESSIBILITY_FOCUSED} to check the target
 * active window is active because focusmanagement select initial accessibility focus when window
 * state changes.
 */
public class ListMenuManager implements WindowEventHandler, AccessibilityEventListener {
  private static final String TAG = "ListMenuManager";

  /** Event types that are handled by ListMenuManager. */
  private static final int MASK_EVENTS_HANDLED_BY_LIST_MENU_MANAGER =
      AccessibilityEvent.TYPE_VIEW_ACCESSIBILITY_FOCUSED;

  private static final int INVALID_RES_ID = -1;

  private final SandFlyService service;
  private final Pipeline.FeedbackReturner pipeline;
  private final ActorState actorState;
  private final NodeMenuRuleProcessor nodeMenuRuleProcessor;
  private final AccessibilityFocusMonitor accessibilityFocusMonitor;
  private final SandFlyAnalytics analytics;
  private int menuShown;
  private final ContextMenuItemClickProcessor menuClickProcessor;
  private @Nullable DeferredAction deferredAction;
  private @Nullable A11yAlertDialogWrapper currentDialog;
  private MenuActionInterceptor menuActionInterceptor;
  private long lastMenuDismissUptimeMs;
  private AccessibilityNodeInfoCompat currentNode;
  private ContextMenu contextMenu;
  private @Nullable MenuId menuId;
  // What COMMANDS menus show.
  private List<CommandMenus.Node> commandNodes = ImmutableList.of();
  private @Nullable String commandMenuTitle;
  private boolean openSingleItem;
  // Whether the COMMANDS menu to show, and its submenus, show as a grid, and its column count.
  private boolean commandsAsGrid;
  private int commandsGridColumns = ListGrid.AUTOMATIC;
  // Whether the menu shown, and its submenus, show as a grid, and its column count.
  private boolean asGrid;
  private int gridColumns = ListGrid.AUTOMATIC;
  // What CHOICES menus show.
  private List<String> choices = ImmutableList.of();
  private @Nullable String choicesTitle;
  private @Nullable IntConsumer onChosen;
  private final RadialMenuController radialMenu;
  private @Nullable EventId radialMenuEventId;

  /** Id to identify the menu content. */
  public enum MenuId {
    CONTEXT,
    CUSTOM_ACTION,
    LANGUAGE,
    VOICE_PROFILE,
    GESTURE_PROFILE,
    BRAILLE_COMMAND_PROFILE,
    SETTINGS_PROFILE,
    SPLIT_SCREEN,
    EDITING,
    TEXT_ENTITIES,
    COMMANDS,
    CHOICES,
  }

  public ListMenuManager(
      SandFlyService service,
      Pipeline.FeedbackReturner pipeline,
      ActorState actorState,
      AccessibilityFocusMonitor accessibilityFocusMonitor,
      NodeMenuRuleProcessor nodeMenuRuleProcessor,
      SandFlyAnalytics analytics) {
    this.service = service;
    this.pipeline = pipeline;
    this.actorState = actorState;
    this.nodeMenuRuleProcessor = nodeMenuRuleProcessor;
    this.accessibilityFocusMonitor = accessibilityFocusMonitor;
    this.analytics = analytics;
    menuClickProcessor = new ContextMenuItemClickProcessor(service, pipeline, analytics);
    radialMenu =
        new RadialMenuController(
            service,
            pipeline,
            actorState,
            new RadialMenuController.Listener() {
              @Override
              public void onItemSelected(ContextMenuItem item) {
                onMenuItemClicked(item, radialMenuEventId);
              }

              @Override
              public void onCancelled() {
                if (menuActionInterceptor != null) {
                  menuActionInterceptor.onCancelButtonClicked();
                }
                lastMenuDismissUptimeMs = SystemClock.uptimeMillis();
                pipeline.returnFeedback(radialMenuEventId, Feedback.focus(CLEAR_CACHED));
                clearMenu();
              }
            });
  }

  @CanIgnoreReturnValue
  public boolean showMenu(MenuId menuId, EventId eventId) {
    return showMenu(menuId, eventId, INVALID_RES_ID);
  }

  /** Opens the custom menu whose command is {@code command}. */
  public boolean showCustomMenu(String command, EventId eventId) {
    CommandMenus.Menu menu =
        CommandMenus.expandedMenu(
            SharedPreferencesUtils.getSharedPreferences(service), CommandMenus.idOf(command));
    if (menu == null) {
      return false;
    }
    commandNodes = menu.getItems();
    commandMenuTitle = menu.getName();
    openSingleItem = false;
    SharedPreferences prefs = SharedPreferencesUtils.getSharedPreferences(service);
    commandsAsGrid = ListGrid.isMenu(prefs, menu.getId());
    commandsGridColumns = ListGrid.menuColumns(prefs, menu.getId());
    return showMenu(COMMANDS, eventId);
  }

  /** Opens the menu of the macros in the macro folder whose command is {@code command}. */
  public boolean showMacroFolder(String command, EventId eventId) {
    CommandMenus.Submenu folder =
        Macros.folderMenu(SharedPreferencesUtils.getSharedPreferences(service), command);
    if (folder == null) {
      return false;
    }
    commandNodes = folder.getChildren();
    commandMenuTitle = folder.getName();
    openSingleItem = false;
    SharedPreferences prefs = SharedPreferencesUtils.getSharedPreferences(service);
    commandsAsGrid = ListGrid.isFolder(prefs, folder.getId());
    commandsGridColumns = ListGrid.folderColumns(prefs, folder.getId());
    return showMenu(COMMANDS, eventId);
  }

  /**
   * Runs a command that only a menu item performs: opens the item's submenu, or does what the item
   * does when it has none.
   */
  public boolean showMenuItemCommand(String command, EventId eventId) {
    commandNodes = ImmutableList.of(new CommandMenus.Command(command));
    commandMenuTitle = Commands.label(service, command);
    openSingleItem = true;
    // The item's submenu shows as it does in the SandFly menu.
    SharedPreferences prefs = SharedPreferencesUtils.getSharedPreferences(service);
    commandsAsGrid = ListGrid.isMenu(prefs, CommandMenus.SANDFLY_MENU);
    commandsGridColumns = ListGrid.menuColumns(prefs, CommandMenus.SANDFLY_MENU);
    return showMenu(COMMANDS, eventId);
  }

  /**
   * Opens a menu of {@code choices}. Once it has closed, {@code onChosen} gets the index of the one
   * chosen, if any.
   */
  public boolean showChoices(
      String title, List<String> choices, IntConsumer onChosen, EventId eventId) {
    this.choices = choices;
    choicesTitle = title;
    this.onChosen = onChosen;
    return showMenu(MenuId.CHOICES, eventId);
  }

  @CanIgnoreReturnValue
  public boolean showMenu(MenuId menuId, EventId eventId, int failureStringResId) {
    if (FormFactorUtils.isAndroidXr() && this.menuId == menuId && this.menuId == CONTEXT) {
      // If a request to show context menu is triggered while the menu is already showing, dismiss
      // the menu. This is to prevent the user from having to navigate through the whole menu just
      // to close it.
      dismissAll();
      return false;
    }

    // Disables watermark if menu shows.
    disableSandFlyExitWatermark();

    /*
     * We get the last utterance at the time of menu creation.
     * The utterances produced by the user navigating the menu will go into the history.
     * Which would break last utterance functionality.
     */
    pipeline.returnFeedback(eventId, Feedback.speech(SAVE_LAST));
    dismissAll();
    pipeline.returnFeedback(eventId, Feedback.focus(CACHE));
    this.menuId = menuId;
    if (menuId == CONTEXT) {
      SharedPreferences prefs = SharedPreferencesUtils.getSharedPreferences(service);
      asGrid = ListGrid.isMenu(prefs, CommandMenus.SANDFLY_MENU);
      gridColumns = ListGrid.menuColumns(prefs, CommandMenus.SANDFLY_MENU);
    } else {
      asGrid = menuId == COMMANDS && commandsAsGrid;
      gridColumns = commandsGridColumns;
    }
    commandsAsGrid = false;
    commandsGridColumns = ListGrid.AUTOMATIC;

    contextMenu = new ContextMenu(service);
    contextMenu.setDefaultListener(
        (item) -> {
          // This check for item == null seems to be redundant, but it is a preventive step for
          // null pointer exception.
          if (item == null) {
            return true;
          } else if (item.hasSubMenu()) {
            EventState.getInstance().setFlag(EVENT_SKIP_FOCUS_SYNC_FROM_VIEW_FOCUSED);
            ContextMenu subMenu = (ContextMenu) item.getSubMenu();
            CharSequence[] subMenuItems = getItemsFromMenu(subMenu);
            showDialogMenu(subMenu.getTitle(), subMenuItems, subMenu, eventId);

            if (menuId == CONTEXT || menuId == COMMANDS) {
              for (int i = 0; i < subMenu.size(); i++) {
                if (menuClickProcessor.isItemSupported(subMenu.getItem(i))) {
                  subMenu
                      .getItem(i)
                      .setOnMenuItemClickListener(menuClickProcessor::onMenuItemClicked);
                }
              }
            }
          } else {
            EventState.getInstance().clearFlag(EVENT_SKIP_FOCUS_SYNC_FROM_VIEW_FOCUSED);
            menuClickProcessor.onMenuItemClicked(item);
          }

          return true;
        });
    clearCurrentNode();
    currentNode = accessibilityFocusMonitor.getAccessibilityFocus(/* useInputFocusIfEmpty= */ true);

    prepareMenu(contextMenu, menuId);

    if (contextMenu.size() == 0) {
      String text =
          (failureStringResId == INVALID_RES_ID)
              ? service.getString(R.string.title_local_breakout_no_items)
              : service.getString(failureStringResId);
      pipeline.returnFeedback(
          eventId,
          Feedback.speech(
              text,
              SpeakOptions.create()
                  .setQueueMode(SpeechController.QUEUE_MODE_FLUSH_ALL)
                  .setFlags(
                      FeedbackItem.FLAG_NO_HISTORY
                          | FeedbackItem.FLAG_FORCE_FEEDBACK_ALL)));
      return false;
    }
    if (menuId == COMMANDS && openSingleItem && contextMenu.size() == 1) {
      ContextMenuItem only = contextMenu.getItem(0);
      if (!only.hasSubMenu()) {
        boolean performed = only.onClickPerformed();
        clearMenu();
        return performed;
      }
      ListSubMenu subMenu = (ListSubMenu) only.getSubMenu();
      subMenu.setDefaultListener(contextMenu.getDefaultListener());
      contextMenu = subMenu;
    }
    if (menuId == CONTEXT) {
      analytics.onGlobalContextMenuOpen(/* isListStyle= */ true);
    }
    showDialogMenu(contextMenu.getTitle(), getItemsFromMenu(contextMenu), contextMenu, eventId);
    if (menuId == CONTEXT
        && currentDialog != null
        && !SettingsUtils.allowLinksOutOfSettings(service)) {
      String titleContentDescription = menuTitleContentDescription();
      if (FormFactorUtils.isAndroidTv()) {
        new Handler(Looper.getMainLooper())
            .post(() -> attachContentDescriptionOnTitle(currentDialog, titleContentDescription));
      } else {
        attachContentDescriptionOnTitle(currentDialog, titleContentDescription);
      }
    }
    return true;
  }

  /**
   * The menu title as read in setup, which says to swipe right to explore the menu. If swiping right
   * no longer moves to the next item, it names the user's gesture for that instead.
   */
  private String menuTitleContentDescription() {
    GestureShortcutMapping mapping = service.getGestureShortcutMapping();
    if (mapping == null
        || GestureHints.isAssigned(
            service,
            mapping,
            AccessibilityService.GESTURE_SWIPE_RIGHT,
            service.getString(R.string.shortcut_value_next))) {
      return service.getString(R.string.sandfly_menu_title_content_description);
    }
    return service.getString(R.string.sandfly_menu_title)
        + "\n\n"
        + GestureHints.actionLine(service, mapping, R.string.shortcut_value_next);
  }

  private void prepareMenu(ContextMenu menu, MenuId menuId) {
    if (menuId == CONTEXT) {
      SandFlyMenuProcessor sandflyMenuProcessor =
          new SandFlyMenuProcessor(
              service, actorState, pipeline, nodeMenuRuleProcessor, currentNode);
      sandflyMenuProcessor.prepareMenu(
          menu,
          CommandMenus.items(
              service,
              SharedPreferencesUtils.getSharedPreferences(service),
              CommandMenus.SANDFLY_MENU));
      menu.setTitle(service.getString(R.string.sandfly_menu_title));
    } else if (menuId == COMMANDS) {
      new SandFlyMenuProcessor(service, actorState, pipeline, nodeMenuRuleProcessor, currentNode)
          .prepareMenu(menu, commandNodes);
      menu.setTitle(commandMenuTitle);
    } else if (menuId == CUSTOM_ACTION) {
      final AccessibilityNodeInfoCompat currentNode =
          accessibilityFocusMonitor.getAccessibilityFocus(/* useInputFocusIfEmpty= */ true);
      if (currentNode == null) {
        return;
      }
      nodeMenuRuleProcessor.prepareRuleMenuForNode(menu, currentNode, R.id.custom_action_menu);

      menu.setTitle(service.getString(R.string.title_custom_action));
    } else if (menuId == LANGUAGE) {
      // Menu for language switcher
      LanguageMenuProcessor.prepareLanguageMenu(service, pipeline, actorState, menu);
      menu.setTitle(service.getString(R.string.language_options));
    } else if (menuId == VOICE_PROFILE) {
      VoiceProfileMenuProcessor.prepareVoiceProfileMenu(service, pipeline, menu);
      menu.setTitle(service.getString(R.string.title_selector_voice_profile));
    } else if (menuId == GESTURE_PROFILE) {
      GestureProfileMenuProcessor.prepareGestureProfileMenu(service, pipeline, menu);
      menu.setTitle(service.getString(R.string.title_gesture_profile));
    } else if (menuId == BRAILLE_COMMAND_PROFILE) {
      BrailleCommandProfileMenuProcessor.prepareMenu(service, pipeline, menu);
      menu.setTitle(service.getString(R.string.title_braille_command_profile));
    } else if (menuId == SETTINGS_PROFILE) {
      SettingsProfileMenuProcessor.prepareSettingsProfileMenu(service, pipeline, menu);
      menu.setTitle(service.getString(R.string.title_settings_profile));
    } else if (menuId == SPLIT_SCREEN) {
      SplitScreenMenuProcessor.prepareSplitScreenMenu(service, pipeline, menu);
      menu.setTitle(service.getString(R.string.title_split_screen));
    } else if (menuId == EDITING) {
      EditingMenuProcessor.prepareEditingMenu(service, menu, currentNode);
      menu.setTitle(service.getString(R.string.title_editing_menu));
    } else if (menuId == TEXT_ENTITIES) {
      final AccessibilityNodeInfoCompat currentNode =
          accessibilityFocusMonitor.getAccessibilityFocus(/* useInputFocusIfEmpty= */ true);
      if (currentNode == null) {
        return;
      }
      nodeMenuRuleProcessor.prepareRuleMenuForNode(menu, currentNode, R.id.text_entities_menu);
      menu.setTitle(service.getString(R.string.title_text_entities));
    } else if (menuId == MenuId.CHOICES) {
      IntConsumer chosen = onChosen;
      for (int i = 0; i < choices.size(); i++) {
        int index = i;
        ContextMenuItem item =
            ContextMenu.createMenuItem(
                service, Menu.NONE, Menu.NONE, Menu.NONE, choices.get(i));
        item.setOnMenuItemClickListener(
            clicked -> {
              chosen.accept(index);
              return true;
            });
        item.setDeferredType(DeferredType.WINDOWS_STABLE);
        menu.add(item);
      }
      menu.setTitle(choicesTitle);
    }
  }

  protected void showDialogMenu(
      String title, CharSequence[] items, final ContextMenu menu, EventId eventId) {
    if (items == null || items.length == 0) {
      return;
    }

    if (RadialMenuController.isEnabled(service)) {
      radialMenuEventId = eventId;
      radialMenu.show(title, menu);
      return;
    }

    // TODO Get displayId by GestureEvent or else, or explicitly choose displayId
    // Support multi-display
    final Context displayContext =
        DisplayUtils.getDisplayContextByWindow(
            service, AccessibilityServiceCompatUtils.getActiveWidow(service));
    boolean isDimming = actorState.getDimScreen().hidesOwnWindows();
    A11yAlertDialogWrapper.Builder builder;
    if (isDimming) {
      builder =
          A11yAlertDialogWrapper.materialDialogBuilder(displayContext, R.style.BlackAlertDialog);
    } else {
      builder = A11yAlertDialogWrapper.materialDialogBuilder(displayContext);
    }
    builder = builder.setTitle(title);
    View customView =
        prepareCustomView(
            items,
            isDimming,
            (position) -> onMenuItemClicked(menu.getItem(position), eventId));

    builder = builder.setView(customView);
    builder =
        builder.setNegativeButton(
            R.string.sandfly_menu_close_button_text,
            (dialog, which) -> {
              if (menuActionInterceptor != null) {
                menuActionInterceptor.onCancelButtonClicked();
              }

              dialog.dismiss();
              clearMenu();
            });
    builder = builder.setCancelable(true);
    A11yAlertDialogWrapper.Builder finalBuilder = builder;
    if (FormFactorUtils.isAndroidTv()) {
      new Handler(Looper.getMainLooper()).post(() -> openAlert(finalBuilder, isDimming));
    } else {
      openAlert(finalBuilder, isDimming);
    }
  }

  /** Runs the item that the user selected in the list or circle menu. */
  private void onMenuItemClicked(ContextMenuItem menuItem, EventId eventId) {
    if (!menuItem.isEnabled()) {
      return;
    }

    if (menuActionInterceptor != null) {
      if (menuActionInterceptor.onInterceptMenuClick(menuItem)) {
        // If the click was intercepted, stop processing the
        // event.
        return;
      }
    }

    // The circle menu does not take accessibility focus, so there is no focus to restore or mute.
    boolean fromRadialMenu = radialMenu.isShowing();

    if (menuItem.shouldRestoreFocusOnScreenChange() && !fromRadialMenu) {
      pipeline.returnFeedback(eventId, Feedback.focus(RESTORE_ON_NEXT_WINDOW));
    }

    DeferredType deferredType = menuItem.getDeferActionType();
    if (deferredType != DeferredType.NONE) {
      // Defer the action only if we are about to close the menu.
      deferredAction =
          fromRadialMenu
              ? new DeferredAction(menuItem, deferredType)
              : createDeferredAction(menuItem, deferredType);
    } else {
      deferredAction = null;
    }
    analytics.onGlobalContextMenuAction(menuItem.getItemId());

    if (menuItem.needToSkipNextFocusAnnouncement() && !fromRadialMenu) {
      pipeline.returnFeedback(eventId, Feedback.focus(MUTE_NEXT_FOCUS));
    }

    boolean dialogShowing = currentDialog != null && currentDialog.isShowing();
    // A submenu replaces the items of the circle menu, so the circle stays open for it.
    if (dialogShowing || (fromRadialMenu && !menuItem.hasSubMenu())) {
      // Skip the window state announcements if a skip is requested...
      // - whether or not there is any saved node to restore
      // - but only if the action doesn't pop up a new dialog (we don't want to
      //   accidentally clobber the alert dialog announcement)
      if (menuItem.needToSkipNextWindowAnnouncement()) {
        EventState.getInstance()
            .setFlag(EventState.EVENT_SKIP_WINDOWS_CHANGED_PROCESSING_AFTER_CURSOR_CONTROL);
        EventState.getInstance()
            .setFlag(EventState.EVENT_SKIP_WINDOW_STATE_CHANGED_PROCESSING_AFTER_CURSOR_CONTROL);
      }
      if (dialogShowing) {
        currentDialog.dismiss();
      } else {
        radialMenu.dismiss();
        lastMenuDismissUptimeMs = SystemClock.uptimeMillis();
      }
    }

    // Perform the action last (i.e. we want to make it almost like we're performing the
    // deferred action with a 0-ms delay).
    // A circle menu that the item opens goes where this one was.
    if (deferredAction == null) {
      if (fromRadialMenu) {
        radialMenu.runAtLastCenter(menuItem::onClickPerformed);
      } else {
        menuItem.onClickPerformed();
      }
    } else if (fromRadialMenu) {
      // Focus and windows do not change when the circle menu closes, so run the action after a
      // short delay instead of waiting for them.
      final DeferredAction action = deferredAction;
      new Handler(Looper.getMainLooper())
          .postDelayed(
              () -> {
                if (deferredAction == action) {
                  deferredAction = null;
                  radialMenu.runAtLastCenter(action.menuItem::onClickPerformed);
                }
              },
              RadialMenuController.DEFERRED_ACTION_DELAY_MS);
    } else if (deferredAction.type == DeferredType.WINDOWS_STABLE) {
      runWhenWindowsStableTimesOut(deferredAction);
    }
  }

  /**
   * Runs {@code action} if it is still waiting for stable windows {@link
   * #windowsStableTimeoutMs()} after the menu closed. Some launchers, such as Poco's, send no window
   * event when the menu closes, and the action waited until a touch sent one (R1172).
   */
  @VisibleForTesting
  void runWhenWindowsStableTimesOut(DeferredAction action) {
    new Handler(Looper.getMainLooper())
        .postDelayed(
            () -> {
              if (deferredAction == action) {
                executeDeferredAction();
              }
            },
            windowsStableTimeoutMs());
  }

  /** Twice the longest wait for windows to be stable after a window change. */
  @VisibleForTesting
  static long windowsStableTimeoutMs() {
    return 2 * WindowEventInterpreter.getWindowChangeDelayMs();
  }

  private void openAlert(A11yAlertDialogWrapper.Builder builder, boolean isDimming) {
    A11yAlertDialogWrapper alert = builder.create();
    alert.setOnDismissListener(
        (dialog) -> {
          lastMenuDismissUptimeMs = SystemClock.uptimeMillis();
          menuShown--;
          if (menuShown == 0) {
            currentDialog = null;
          }
        });

    DialogUtils.setWindowTypeToDialog(alert.getWindow());

    alert.show();
    // The black theme only reaches the list; the dialog around it keeps its colours.
    if (isDimming) {
      DimScreenActor.hideOwnWindow(alert.getWindow());
    }
    currentDialog = alert;
    menuShown++;
  }

  private void attachContentDescriptionOnTitle(
      A11yAlertDialogWrapper dialog, String contentDescription) {
    int titleId =
        service.getResources().getIdentifier("alertTitle", "id", service.getPackageName());
    if (titleId > 0) {
      TextView dialogTitle = dialog.getDialog().findViewById(titleId);
      if (dialogTitle != null) {
        dialogTitle.setContentDescription(contentDescription);
      }
    } else {
      LogUtils.w(TAG, "Cannot find the title TextView to add contentDescription.");
    }
  }

  private View prepareCustomView(
      CharSequence[] items, boolean isDimming, ListMenuClickListener listener) {
    Context contextTheme =
        new ContextThemeWrapper(
            service, isDimming ? R.style.BlackAlertDialog : R.style.A11yAlertDialogCustomViewTheme);
    // On TV, and for a grid, this is a RecyclerView (not a subclass of ListView).
    View menuList = asGrid ? createGridView(contextTheme) : createListView();
    menuList.setId(R.id.sandfly_menu_listview);
    menuList.setBackground(null);
    if (menuList instanceof ListView) {
      ((ListView) menuList).setDivider(null);
      ((ListView) menuList)
          .setDividerHeight(
              service
                  .getResources()
                  .getDimensionPixelSize(R.dimen.alertdialog_menuitem_divider_height));
    }
    menuList.setPaddingRelative(
        service.getResources().getDimensionPixelSize(R.dimen.alertdialog_padding_start),
        service.getResources().getDimensionPixelSize(R.dimen.alertdialog_padding_top),
        service.getResources().getDimensionPixelSize(R.dimen.alertdialog_padding_end),
        service.getResources().getDimensionPixelSize(R.dimen.alertdialog_padding_bottom));

    if (menuList instanceof ListView) {
      ArrayAdapter<CharSequence> listAdapter =
          new ArrayAdapter<>(
              contextTheme, R.layout.list_item_simple_framelayout, android.R.id.text1, items);
      ((ListView) menuList).setAdapter(listAdapter);
      ((ListView) menuList)
          .setOnItemClickListener((parent, v, position, id) -> listener.onItemClick(position));
    }
    if (menuList instanceof RecyclerView) {
      RecyclerViewAdapter recyclerAdapter =
          new RecyclerViewAdapter(ImmutableList.copyOf(items), listener);
      ((RecyclerView) menuList).setAdapter(recyclerAdapter);
      ((RecyclerView) menuList)
          .setLayoutManager(
              asGrid
                  // GridLayoutManager tells the screen reader the row and column of each item.
                  ? new GridLayoutManager(
                      menuList.getContext(), ListGrid.columns(service, gridColumns))
                  : new LinearLayoutManager(menuList.getContext()));
    }

    if (!asGrid) {
      // The grid has the theme of the dialog already.
      menuList.getContext().setTheme(R.style.A11yAlertDialogCustomViewTheme);
    }
    if (FormFactorUtils.isAndroidWear()) {
      // Support Wear rotary input
      menuList.requestFocus();
    }
    if (FormFactorUtils.isAndroidTv()) {
      menuList.requestFocus();
    }

    // Show more-menu-options text in TalkBack menu to let user know there will be more menu options
    // after device setup or unlocked.
    if (ScreenMonitor.isDeviceLocked(service) || !SettingsUtils.allowLinksOutOfSettings(service)) {
      LinearLayout menuContainer = new LinearLayout(service);
      menuContainer.setOrientation(VERTICAL);
      menuContainer.setLayoutParams(new LayoutParams(WRAP_CONTENT, WRAP_CONTENT));
      menuContainer.addView(menuList);
      menuContainer.addView(createMoreMenuOptionsText(contextTheme, isDimming));
      return menuContainer;
    }

    return menuList;
  }

  private View createListView() {
    // Watches also get a list that scrolls. A list that never scrolls relies on the dialog to
    // scroll, but the dialog gives its custom view a fixed height, so on a Galaxy Watch only the
    // first two of five items could be reached.
    if (FormFactorUtils.isAndroidTv()) {
      return new RecyclerView(service);
    }
    ListView list = new ListView(service);
    if (!FormFactorUtils.isAndroidWear()) {
      // A page scroll past the edge can rebound and scroll the newly focused row away.
      list.setOverScrollMode(View.OVER_SCROLL_NEVER);
    }
    return list;
  }

  /** A list of the items in rows of {@link ListGrid#columns} items, its cells themed by {@code theme}. */
  private View createGridView(Context theme) {
    RecyclerView grid = new RecyclerView(theme);
    if (!FormFactorUtils.isAndroidTv()) {
      // A page scroll past the edge can rebound and scroll the newly focused row away.
      grid.setOverScrollMode(View.OVER_SCROLL_NEVER);
    }
    return grid;
  }

  private View createMoreMenuOptionsText(Context contextTheme, boolean isDimming) {
    LinearLayout moreMenuOptions = new LinearLayout(service);
    moreMenuOptions.setOrientation(HORIZONTAL);
    moreMenuOptions.setLayoutParams(new LayoutParams(WRAP_CONTENT, WRAP_CONTENT));
    moreMenuOptions.setPadding(30, 60, 30, 30);
    TextView textView = new TextView(contextTheme);
    textView.setGravity(Gravity.CENTER);
    textView.setText(R.string.sandfly_menu_more_options_text);
    // Show info icon if it is not dimming.
    if (!isDimming) {
      ImageView imageView = new ImageView(service);
      imageView.setImageDrawable(
          ResourcesCompat.getDrawable(service.getResources(), R.drawable.ic_info_24dp, null));
      moreMenuOptions.addView(imageView);
    }
    moreMenuOptions.addView(textView);
    return moreMenuOptions;
  }

  private DeferredAction createDeferredAction(
      final ContextMenuItem menuItem, final DeferredType type) {
    // Register focus event listener if needs to wait for the accessibility focus.
    if (type == DeferredType.ACCESSIBILITY_FOCUS_RECEIVED) {
      service.addEventListener(ListMenuManager.this);
    }

    DeferredAction action = new DeferredAction(menuItem, type);
    return action;
  }

  public CharSequence[] getItemsFromMenu(Menu menu) {
    int size = menu.size();
    List<CharSequence> items = new ArrayList<>();
    for (int i = 0; i < size; i++) {
      MenuItem item = menu.getItem(i);
      if (item != null && item.isVisible()) {
        items.add(item.getTitle());
      }
    }

    return items.toArray(new CharSequence[items.size()]);
  }

  private void executeDeferredActionByType(DeferredType deferType) {
    if (deferredAction == null) {
      return;
    }

    if (deferredAction.type == deferType) {
      executeDeferredAction();
      if (deferType == DeferredType.ACCESSIBILITY_FOCUS_RECEIVED) {
        service.postRemoveEventListener(this);
      }
    }
  }

  @VisibleForTesting
  @Nullable ContextMenu getContextMenu() {
    return contextMenu;
  }

  @VisibleForTesting
  void executeDeferredAction() {
    final DeferredAction action = deferredAction;
    new Handler().post(() -> action.menuItem.onClickPerformed());
    deferredAction = null;
  }

  public boolean isMenuShowing() {
    return (currentDialog != null && currentDialog.isShowing()) || radialMenu.isShowing();
  }

  /**
   * Moves the circle menu's focus with fingers that were still down when it opened, as after a
   * double tap and hold. Does nothing if the menu is not open.
   */
  /** Returns whether the circle menu is open. */
  public boolean isCircleMenuShowing() {
    return radialMenu.isShowing();
  }

  public void followHeldTouch(float x, float y, boolean lifted) {
    if (radialMenu.isShowing()) {
      radialMenu.followHeldTouch(x, y, lifted);
    }
  }

  /**
   * Closes the circle menu when a gesture is detected while it is open, so that sliding in the
   * circle does not also perform gestures. Returns whether the gesture should be ignored.
   */
  public boolean consumeGestureForRadialMenu() {
    if (!radialMenu.isShowing()) {
      return false;
    }
    radialMenu.cancel();
    return true;
  }

  public boolean isMenuExist() {
    if (currentDialog != null || radialMenu.isShowing() || deferredAction != null) {
      return true;
    }

    // TalkBack always requests an accessibility focus on next window after context menu dismissed,
    // so considering it's a part of context menus process will let the logic more stable. For
    // features which needs to check the menu exist or not, confirming of the accessibility ensures
    // the screen is under stable state.
    FocusActionRecord record = actorState.getFocusHistory().getLastFocusActionRecord();
    return (record != null) && (record.getActionTime() < lastMenuDismissUptimeMs);
  }

  private void clearCurrentNode() {
    currentNode = null;
  }

  private void dismissCurrentDialog() {
    if (currentDialog != null && currentDialog.isShowing()) {
      currentDialog.dismiss();
      currentDialog = null;
    }
  }

  private void clearMenu() {
    if (contextMenu != null) {
      contextMenu.clear();
      contextMenu = null;
      menuId = null;
    }
    clearCurrentNode();
  }

  /**
   * Disables TalkBack-exit watermark if watermark shows when TalkBack menu shows. It reduces
   * watermark UI for genuine users.
   */
  private void disableSandFlyExitWatermark() {
    if (service.getSandFlyExitController() != null
        && service.getSandFlyExitController().isSandFlyExitWatermarkShown()) {
      service.getSandFlyExitController().disableSandFlyExitWatermark(service);
    }
  }

  /** Dismisses all TalkBack menus. */
  public void dismissAll() {
    if (radialMenu.isShowing()) {
      radialMenu.dismiss();
      lastMenuDismissUptimeMs = SystemClock.uptimeMillis();
    }
    dismissCurrentDialog();
    clearMenu();
  }

  /** Dismisses TalkBack menu for orientation change if needed. */
  public void dismissForOrientationChange() {
    // The circle menu is laid out for the old screen size.
    if (radialMenu.isShowing() || currentNode == null || !currentNode.refresh()) {
      LogUtils.e(TAG, "dismiss menu due to source node is gone.");
      dismissAll();
    }
  }

  @Override
  public int getEventTypes() {
    return MASK_EVENTS_HANDLED_BY_LIST_MENU_MANAGER;
  }

  @Override
  public void onAccessibilityEvent(AccessibilityEvent event, EventId eventId) {
    if (event.getEventType() == AccessibilityEvent.TYPE_VIEW_ACCESSIBILITY_FOCUSED
        && deferredAction != null) {
      executeDeferredActionByType(DeferredType.ACCESSIBILITY_FOCUS_RECEIVED);
    }
  }

  @Override
  public void handle(EventInterpretation interpretation, @Nullable EventId eventId) {
    // Close the circle menu when the screen under it changes, but not when the menu itself appears,
    // which comes a moment after it opens and would close it under the user's finger.
    if (radialMenu.isShowing()
        && interpretation.getMainWindowsChanged()
        && !radialMenu.isOwnWindow(interpretation.getEventSourceWindow().getTitle())) {
      dismissAll();
    }
    if (deferredAction != null) {
      if (interpretation.areWindowsStable()) {
        executeDeferredActionByType(DeferredType.WINDOWS_STABLE);
      }
    }
  }

  public void onGesture(int gesture) {}

  public void setMenuActionInterceptor(MenuActionInterceptor actionInterceptor) {
    menuActionInterceptor = actionInterceptor;
  }

  /** Superclass to be extended by actions in the context menu which needs to be deferred. */
  @VisibleForTesting
  static class DeferredAction {
    final int actionId;

    /** The {@link MenuItem} action needs to be deferred. */
    final ContextMenuItem menuItem;

    /** The deferred type of this action. */
    final DeferredType type;

    DeferredAction(ContextMenuItem menuItem, DeferredType type) {
      this.menuItem = menuItem;
      this.type = type;
      actionId = menuItem.getItemId();
    }
  }

  private static class ListItemViewHolder extends RecyclerView.ViewHolder {
    private final TextView textView;

    public ListItemViewHolder(@NonNull ViewGroup itemView) {
      super(itemView);
      textView = itemView.findViewById(android.R.id.text1);
    }

    public TextView getTextView() {
      return textView;
    }
  }

  private static class RecyclerViewAdapter extends RecyclerView.Adapter<ListItemViewHolder> {
    private final ImmutableList<CharSequence> items;
    private final ListMenuClickListener listener;

    public RecyclerViewAdapter(ImmutableList<CharSequence> items, ListMenuClickListener listener) {
      this.items = items;
      this.listener = listener;
    }

    @Override
    public @NonNull ListItemViewHolder onCreateViewHolder(@NonNull ViewGroup viewGroup, int type) {
      ViewGroup view =
          (ViewGroup)
              LayoutInflater.from(viewGroup.getContext())
                  .inflate(
                      R.layout.list_item_simple_framelayout, viewGroup, /* attachToRoot= */ false);
      // An item as tall as the list would fill it once the dialog gives the list an exact height.
      view.getLayoutParams().height = WRAP_CONTENT;
      return new ListItemViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ListItemViewHolder listItemViewHolder, int i) {
      listItemViewHolder.getTextView().setText(items.get(i));
      ((ViewGroup) listItemViewHolder.getTextView().getParent())
          .setOnClickListener((v) -> listener.onItemClick(i));
    }

    @Override
    public int getItemCount() {
      return items.size();
    }
  }

  private interface ListMenuClickListener {
    void onItemClick(int index);
  }
}
