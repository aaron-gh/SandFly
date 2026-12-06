package io.github.aaron_gh.sandfly.screenreader.actor;

import static android.accessibilityservice.AccessibilityService.GLOBAL_ACTION_ACCESSIBILITY_ALL_APPS;

import android.accessibilityservice.AccessibilityService;
import android.view.accessibility.AccessibilityNodeInfo.AccessibilityAction;
import io.github.aaron_gh.sandfly.screenreader.ActorStateWritable;
import io.github.aaron_gh.sandfly.screenreader.SandFlyService;
import io.github.aaron_gh.sandfly.screenreader.clipboard.ClipboardHistoryOverlay;
import io.github.aaron_gh.sandfly.screenreader.screengrid.ScreenGrid;
import io.github.aaron_gh.sandfly.screenreader.contextmenu.ListMenuManager;
import io.github.aaron_gh.sandfly.screenreader.notificationlist.NotificationListActivity;
import io.github.aaron_gh.sandfly.screenreader.overview.OverviewActivity;
import io.github.aaron_gh.sandfly.screenreader.overview.PreviousApp;
import io.github.aaron_gh.sandfly.screenreader.overview.SplitScreen;
import io.github.aaron_gh.sandfly.screenreader.overview.SystemOverviewRedirect;
import io.github.aaron_gh.sandfly.screenreader.quicksettings.QuickSettingsActivity;
import io.github.aaron_gh.sandfly.utils.FeatureSupport;
import com.google.common.collect.ImmutableList;
import java.util.Arrays;
import java.util.List;

/** System/global action performer */
public final class SystemActionPerformer {

  private final AccessibilityService service;

  // Keep list in sync with global action constants defined in AccessibilityService:
  // android/frameworks/base/core/java/android/accessibilityservice/AccessibilityService.java
  // Use new constants when available
  public static final int GLOBAL_ACTION_KEYCODE_HEADSETHOOK = 10;
  public static final int GLOBAL_ACTION_ACCESSIBILITY_BUTTON = 11;
  public static final int GLOBAL_ACTION_ACCESSIBILITY_BUTTON_CHOOSER = 12;
  public static final int GLOBAL_ACTION_ACCESSIBILITY_SHORTCUT = 13;
  private static final int GLOBAL_ACTION_ACCESSIBILITY_ALL_APPS_LEGACY = 100;

  /**
   * Opens the system's notification shade even when Backtalk's notification list takes the place
   * of {@link AccessibilityService#GLOBAL_ACTION_NOTIFICATIONS}. Not an Android action.
   */
  public static final int GLOBAL_ACTION_SYSTEM_NOTIFICATIONS = -4;

  /**
   * Opens the system's quick settings even when SandFly's quick settings panel takes the place of
   * {@link AccessibilityService#GLOBAL_ACTION_QUICK_SETTINGS}. Not an Android action.
   */
  public static final int GLOBAL_ACTION_SYSTEM_QUICK_SETTINGS = -5;

  /**
   * Opens the system's overview even when SandFly's overview takes the place of {@link
   * AccessibilityService#GLOBAL_ACTION_RECENTS}. Not an Android action.
   */
  public static final int GLOBAL_ACTION_SYSTEM_OVERVIEW = -6;

  public static final ImmutableList<Integer> EXCLUDED_ACTIONS =
      ImmutableList.copyOf(
          Arrays.asList(
              // GLOBAL_ACTION_TOGGLE_SPLIT_SCREEN is not included by default in getSystemActions()
              // Dedicated default gestures assignments
              AccessibilityService.GLOBAL_ACTION_BACK, // 1
              AccessibilityService.GLOBAL_ACTION_HOME, // 2
              AccessibilityService.GLOBAL_ACTION_RECENTS, // 3
              AccessibilityService.GLOBAL_ACTION_NOTIFICATIONS, // 4
              GLOBAL_ACTION_KEYCODE_HEADSETHOOK, // 10
              GLOBAL_ACTION_ACCESSIBILITY_BUTTON, // 11
              GLOBAL_ACTION_ACCESSIBILITY_BUTTON_CHOOSER, // 12
              GLOBAL_ACTION_ACCESSIBILITY_ALL_APPS_LEGACY, // 100
              // Available using hardware keys
              AccessibilityService.GLOBAL_ACTION_POWER_DIALOG, // 6
              AccessibilityService.GLOBAL_ACTION_LOCK_SCREEN, // 8
              AccessibilityService.GLOBAL_ACTION_TAKE_SCREENSHOT, // 9
              GLOBAL_ACTION_ACCESSIBILITY_SHORTCUT, // 13
              AccessibilityService.GLOBAL_ACTION_DPAD_UP, // 16
              AccessibilityService.GLOBAL_ACTION_DPAD_DOWN, // 17
              AccessibilityService.GLOBAL_ACTION_DPAD_LEFT, // 18
              AccessibilityService.GLOBAL_ACTION_DPAD_RIGHT, // 19
              AccessibilityService.GLOBAL_ACTION_DPAD_CENTER)); // 20

  /** Actor-state passed in from pipeline. */
  private ActorStateWritable actorState;

  public SystemActionPerformer(AccessibilityService service) {
    this.service = service;
  }

  public boolean performAction(int id) {
    if (actorState != null) {
      actorState.setLastSystemAction(id);
    }
    ListMenuManager menuManager =
        (service instanceof SandFlyService) ? ((SandFlyService) service).getMenuManager() : null;
    if (menuManager != null && menuManager.isMenuShowing()) {
      if (id == AccessibilityService.GLOBAL_ACTION_BACK) {
        menuManager.dismissAll();
        return true;
      }
      if (opensOtherScreen(id)) {
        menuManager.dismissAll();
      }
    }
    if (ClipboardHistoryOverlay.onGlobalAction(id)) {
      return true;
    }
    if (ScreenGrid.onGlobalAction(id)) {
      return true;
    }
    if (id == AccessibilityService.GLOBAL_ACTION_BACK && service instanceof SandFlyService) {
      SplitScreen splitScreen = ((SandFlyService) service).getSplitScreen();
      if (splitScreen != null
          && splitScreen.runInLastFocusedApp(() -> service.performGlobalAction(id))) {
        return true;
      }
    }
    if (id == GLOBAL_ACTION_SYSTEM_NOTIFICATIONS) {
      return service.performGlobalAction(AccessibilityService.GLOBAL_ACTION_NOTIFICATIONS);
    }
    if (id == AccessibilityService.GLOBAL_ACTION_NOTIFICATIONS
        && NotificationListActivity.openInsteadOfShade(service)) {
      return true;
    }
    if (id == GLOBAL_ACTION_SYSTEM_OVERVIEW) {
      SystemOverviewRedirect.keepSystemOverview();
      return service.performGlobalAction(AccessibilityService.GLOBAL_ACTION_RECENTS);
    }
    if (id == AccessibilityService.GLOBAL_ACTION_RECENTS && OverviewActivity.isShown()) {
      return PreviousApp.switchTo(service);
    }
    if (id == AccessibilityService.GLOBAL_ACTION_RECENTS
        && OverviewActivity.openInsteadOfSystem(service)) {
      return true;
    }
    if (id == GLOBAL_ACTION_SYSTEM_QUICK_SETTINGS) {
      return service.performGlobalAction(AccessibilityService.GLOBAL_ACTION_QUICK_SETTINGS);
    }
    if (id == AccessibilityService.GLOBAL_ACTION_QUICK_SETTINGS
        && QuickSettingsActivity.openInsteadOfSystem(service)) {
      return true;
    }

    // AccessibilityService.GLOBAL_ACTION_KEYCODE_HEADSETHOOK won't be displayed in the list until S
    // TODO remove this headset check in S
    if (FeatureSupport.supportGetSystemActions(service)
        && id != GLOBAL_ACTION_KEYCODE_HEADSETHOOK) {
      List<AccessibilityAction> actionList = service.getSystemActions();
      // Equality is by id
      if (actionList.contains(new AccessibilityAction(id, null))) {
        return service.performGlobalAction(id);
      } else if (id == GLOBAL_ACTION_ACCESSIBILITY_ALL_APPS
          && actionList.contains(
              new AccessibilityAction(GLOBAL_ACTION_ACCESSIBILITY_ALL_APPS_LEGACY, null))) {
        // It's for the legacy. All-apps action ID is changed on most Android R devices.
        return service.performGlobalAction(GLOBAL_ACTION_ACCESSIBILITY_ALL_APPS_LEGACY);
      }
    } else {
      return service.performGlobalAction(id);
    }
    return false;
  }

  /**
   * Whether an action opens another screen. SandFly's menu is an accessibility overlay, so it
   * would stay on top of that screen and keep the window focus from it.
   */
  static boolean opensOtherScreen(int id) {
    switch (id) {
      case AccessibilityService.GLOBAL_ACTION_HOME,
          AccessibilityService.GLOBAL_ACTION_RECENTS,
          AccessibilityService.GLOBAL_ACTION_NOTIFICATIONS,
          AccessibilityService.GLOBAL_ACTION_QUICK_SETTINGS,
          AccessibilityService.GLOBAL_ACTION_POWER_DIALOG,
          AccessibilityService.GLOBAL_ACTION_TOGGLE_SPLIT_SCREEN,
          AccessibilityService.GLOBAL_ACTION_LOCK_SCREEN,
          GLOBAL_ACTION_ACCESSIBILITY_BUTTON,
          GLOBAL_ACTION_ACCESSIBILITY_BUTTON_CHOOSER,
          GLOBAL_ACTION_ACCESSIBILITY_SHORTCUT,
          GLOBAL_ACTION_ACCESSIBILITY_ALL_APPS,
          GLOBAL_ACTION_ACCESSIBILITY_ALL_APPS_LEGACY,
          GLOBAL_ACTION_SYSTEM_NOTIFICATIONS,
          GLOBAL_ACTION_SYSTEM_QUICK_SETTINGS,
          GLOBAL_ACTION_SYSTEM_OVERVIEW -> {
        return true;
      }
      default -> {
        return false;
      }
    }
  }

  public void setActorState(ActorStateWritable actorState) {
    this.actorState = actorState;
  }
}
