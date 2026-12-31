/*
 * Copyright (C) 2017 The Android Open Source Project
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

package io.github.aaron_gh.sandfly.screenreader.actor;

import static androidx.core.view.accessibility.AccessibilityNodeInfoCompat.AccessibilityActionCompat.ACTION_CLICK;
import static androidx.core.view.accessibility.AccessibilityNodeInfoCompat.AccessibilityActionCompat.ACTION_LONG_CLICK;
import static io.github.aaron_gh.sandfly.screenreader.Feedback.EditText.Action.SELECT_SEGMENT;
import static io.github.aaron_gh.sandfly.screenreader.contextmenu.ListMenuManager.MenuId.CUSTOM_ACTION;
import static io.github.aaron_gh.sandfly.utils.Performance.EVENT_ID_UNTRACKED;

import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.GestureDescription;
import android.accessibilityservice.GestureDescription.StrokeDescription;
import android.accessibilityservice.TouchInteractionController;
import android.text.TextUtils;
import android.graphics.Path;
import android.graphics.Rect;
import android.os.Build;
import android.text.style.URLSpan;
import android.view.Display;
import android.view.ViewConfiguration;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;
import android.view.accessibility.AccessibilityWindowInfo;
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat;
import androidx.core.view.accessibility.AccessibilityWindowInfoCompat;
import com.google.common.collect.ImmutableSet;
import io.github.aaron_gh.sandfly.screenreader.ActorStateWritable;
import io.github.aaron_gh.sandfly.screenreader.Feedback;
import io.github.aaron_gh.sandfly.screenreader.Interpretation;
import io.github.aaron_gh.sandfly.screenreader.Pipeline;
import io.github.aaron_gh.sandfly.screenreader.R;
import io.github.aaron_gh.sandfly.screenreader.SandFlyService;
import io.github.aaron_gh.sandfly.screenreader.SandFlyService.GestureDetectionState;
import io.github.aaron_gh.sandfly.screenreader.UserInterface.UserInputEventListener;
import io.github.aaron_gh.sandfly.screenreader.actor.helper.FocusActorHelper;
import io.github.aaron_gh.sandfly.screenreader.compositor.GlobalVariables;
import io.github.aaron_gh.sandfly.screenreader.contextmenu.ListMenuManager;
import io.github.aaron_gh.sandfly.screenreader.doubletaptaps.DoubleTapTapsApps;
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.AccessibilityFocusMonitor;
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.interpreter.ScreenStateMonitor;
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.record.AccessibilityFocusActionHistory;
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.record.AccessibilityFocusActionHistory.ActivatedItem;
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.record.FocusActionInfo;
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.record.FocusActionRecord;
import io.github.aaron_gh.sandfly.screenreader.handwriting.HandwritingOverlay;
import io.github.aaron_gh.sandfly.screenreader.macros.PassThroughTouch;
import io.github.aaron_gh.sandfly.screenreader.macros.TouchHold;
import io.github.aaron_gh.sandfly.screenreader.report.ReportNotes;
import io.github.aaron_gh.sandfly.screenreader.scripting.Scripts;
import io.github.aaron_gh.sandfly.screenreader.utils.LinkUtils;
import io.github.aaron_gh.sandfly.screenreader.utils.LinkUtils.LinkSpan;
import io.github.aaron_gh.sandfly.screenreader.web.BrowseBuffers;
import io.github.aaron_gh.sandfly.screenreader.web.BrowseRoles;
import io.github.aaron_gh.sandfly.utils.AccessibilityEventUtils;
import io.github.aaron_gh.sandfly.utils.AccessibilityNodeInfoUtils;
import io.github.aaron_gh.sandfly.utils.LongItem;
import io.github.aaron_gh.sandfly.utils.AccessibilityWindowInfoUtils;
import io.github.aaron_gh.sandfly.utils.Filter;
import io.github.aaron_gh.sandfly.utils.FocusFinder;
import io.github.aaron_gh.sandfly.utils.PerformActionUtils;
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils;
import io.github.aaron_gh.sandfly.utils.Performance.EventId;
import io.github.aaron_gh.sandfly.utils.WebInterfaceUtils;
import io.github.aaron_gh.sandfly.libraries.utils.log.LogUtils;
import java.util.List;
import java.util.Locale;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;

/** FocusActor executes focus-feedback, using FocusManagerInternal. */
// TODO: Merge FocusActor with FocusManagerInternal.
public class FocusActor implements UserInputEventListener {

  private static final String TAG = "FocusActor";
  private static final int STROKE_TIME_GAP_MS = 40;

  /** The only class in TalkBack which has direct access to accessibility focus from framework. */
  private final FocusManagerInternal focusManagerInternal;

  private final AccessibilityService service;
  private final AccessibilityFocusActionHistory history;
  private final AccessibilityFocusMonitor accessibilityFocusMonitor;

  /** Actor-state passed in from pipeline, which encapsulates {@code history}. */
  private ActorStateWritable actorState;

  private final GestureDetectionState gestureDetectionState;
  private Pipeline.FeedbackReturner pipeline;
  private ListMenuManager menuManager;
  private GlobalVariables globalVariables;

  //////////////////////////////////////////////////////////////////////////////////////////////////
  // Construction

  public FocusActor(
      AccessibilityService service,
      FocusFinder focusFinder,
      ScreenStateMonitor.State screenState,
      AccessibilityFocusActionHistory accessibilityFocusActionHistory,
      AccessibilityFocusMonitor accessibilityFocusMonitor,
      GestureDetectionState gestureDetectionState,
      GlobalVariables globalVariables) {
    this.service = service;
    this.history = accessibilityFocusActionHistory;
    this.accessibilityFocusMonitor = accessibilityFocusMonitor;
    this.gestureDetectionState = gestureDetectionState;
    this.globalVariables = globalVariables;
    focusManagerInternal =
        new FocusManagerInternal(
            service, focusFinder, screenState, history, accessibilityFocusMonitor);
  }

  public void setActorState(ActorStateWritable actorState) {
    this.actorState = actorState;
    focusManagerInternal.setActorState(actorState);
  }

  public void setPipeline(Pipeline.FeedbackReturner pipeline) {
    this.pipeline = pipeline;
    focusManagerInternal.setPipeline(pipeline);
  }

  public void setFocusSetListener(FocusManagerInternal.@Nullable FocusSetListener listener) {
    focusManagerInternal.setFocusSetListener(listener);
  }

  public void setMenuManager(ListMenuManager menuManager) {
    this.menuManager = menuManager;
  }

  public AccessibilityFocusActionHistory.Reader getHistory() {
    return history.reader;
  }

  //////////////////////////////////////////////////////////////////////////////////////////////////
  // Methods

  public boolean clickCurrentFocus(EventId eventId) {
    AccessibilityNodeInfoCompat currentFocus =
        accessibilityFocusMonitor.getAccessibilityFocus(/* useInputFocusIfEmpty= */ false);
    // Activating an item stops speech, whatever Stop speech when touching the screen is set to.
    // Touching stops it only when speech has started by the time the finger goes down, and keys
    // and braille displays don't touch the screen at all.
    if (currentFocus != null && pipeline != null) {
      pipeline.returnFeedback(eventId, Feedback.part().setInterruptGentle(true));
    }
    if (currentFocus == null) {
      noteActivation("Activate: no focused item", null, false);
    }
    ActivatedItem item = focusManagerInternal.describeActivatedItem(currentFocus);
    boolean scriptTouches = Scripts.touchesToActivate(currentFocus);
    boolean taps =
        currentFocus != null
            && DoubleTapTapsApps.tapsToActivate(
                SharedPreferencesUtils.getSharedPreferences(service),
                scriptTouches,
                currentFocus.getPackageName());
    boolean activated;
    if (!taps) {
      activated = clickNode(currentFocus, eventId);
    } else if (!scriptTouches) {
      activated = clickThenTap(currentFocus, eventId);
    } else {
      activated = touchFocus(currentFocus, eventId) || clickNode(currentFocus, eventId);
    }
    if (activated && item != null) {
      focusManagerInternal.onItemActivated(item);
    }
    return activated;
  }

  /**
   * Keeps the list item that {@code event}, a {@link AccessibilityEvent#TYPE_VIEW_CLICKED}, comes
   * from, for focus to return to it after Back, when it is the item SandFly last focused and Android
   * runs the double tap itself: where SandFly doesn't detect gestures, such as before Android 13,
   * the double tap never reaches {@link #clickCurrentFocus}.
   */
  public void onViewClicked(AccessibilityEvent event) {
    if (gestureDetectionState.gestureDetector()) {
      return;
    }
    AccessibilityNodeInfoCompat source = AccessibilityEventUtils.sourceCompat(event);
    FocusActionRecord record = history.getLastFocusActionRecord();
    if (source == null || record == null || !source.equals(record.getFocusedNode())) {
      return;
    }
    ActivatedItem item = focusManagerInternal.describeActivatedItem(source);
    if (item != null) {
      focusManagerInternal.onItemActivated(item);
    }
  }

  /**
   * Activates the focused item by tapping it on the screen, for controls that ignore the click that
   * activating sends. Where it can't be tapped, it is clicked as usual.
   */
  public boolean touchClickCurrentFocus(EventId eventId) {
    AccessibilityNodeInfoCompat currentFocus =
        accessibilityFocusMonitor.getAccessibilityFocus(/* useInputFocusIfEmpty= */ false);
    if (currentFocus == null || pipeline == null) {
      return false;
    }
    pipeline.returnFeedback(eventId, Feedback.part().setInterruptGentle(true));
    ActivatedItem item = focusManagerInternal.describeActivatedItem(currentFocus);
    boolean activated = touchFocus(currentFocus, eventId) || clickNode(currentFocus, eventId);
    if (activated && item != null) {
      focusManagerInternal.onItemActivated(item);
    }
    return activated;
  }

  /**
   * Taps the centre of the part of {@code focus} on the screen, as a finger would, with touch passed
   * through to the app. On another display or while another feature holds the pass-through lock,
   * Android's own tap on accessibility focus is used where SandFly detects gestures itself; that
   * tap clicks the item first and touches it only when the click fails. Returns false before
   * Android 11 without that tap, or when the item is off the screen.
   */
  private boolean touchFocus(AccessibilityNodeInfoCompat focus, EventId eventId) {
    Rect bounds = new Rect();
    focus.getBoundsInScreen(bounds);
    return touchFocus(focus, bounds, eventId);
  }

  /** Taps {@code bounds} of {@code focus}, as {@link #touchFocus(AccessibilityNodeInfoCompat, EventId)}. */
  private boolean touchFocus(AccessibilityNodeInfoCompat focus, Rect bounds, EventId eventId) {
    if (pipeline == null) {
      return false;
    }
    int displayId = AccessibilityWindowInfoUtils.getDisplayId(focus.getWindow());
    if (service instanceof SandFlyService sandFly
        && PassThroughTouch.isSupported()
        && displayId == Display.DEFAULT_DISPLAY
        && !PassThroughTouch.isLockedElsewhere(sandFly)) {
      if (PassThroughTouch.visibleCentre(sandFly, bounds) == null) {
        return false;
      }
      pipeline.returnFeedback(eventId, Feedback.interrupt(Feedback.HINT, /* level= */ 2));
      boolean tapped = PassThroughTouch.tap(sandFly, bounds);
      LogUtils.d(TAG, "Tapped %s", bounds);
      noteActivation("Activate with a tap on the screen", focus, tapped);
      return tapped;
    }
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU
        || !gestureDetectionState.gestureDetector()) {
      return false;
    }
    TouchInteractionController controller = service.getTouchInteractionController(displayId);
    if (controller == null) {
      return false;
    }
    pipeline.returnFeedback(eventId, Feedback.interrupt(Feedback.HINT, /* level= */ 2));
    if (HandwritingOverlay.tapThrough(controller::performClick)) {
      noteActivation(
          "Activate with Android's tap on the focus through a SandFly surface", focus, true);
      return true;
    }
    controller.performClick();
    noteActivation("Activate with Android's tap on the focus", focus, true);
    return true;
  }

  /**
   * Activates {@code focus} in an app with Double tap taps the screen on. An item whose click the
   * app handles itself ({@link DoubleTapTapsApps#clicksFirst}), or the caption of a button ({@link
   * CaptionButtons}), is clicked, and tapped only when the app doesn't take the click; other items
   * are tapped. Where the item can't be tapped, it is clicked as usual.
   */
  private boolean clickThenTap(AccessibilityNodeInfoCompat focus, EventId eventId) {
    if (pipeline == null) {
      return false;
    }
    AccessibilityNodeInfoCompat target = Scripts.actionTarget(focus, false);
    // A tap on a caption misses its button, which the caption's click reaches.
    if (CaptionButtons.buttonOf(target) == null
        && !DoubleTapTapsApps.clicksFirst(
            target.getPackageName(),
            target.isClickable(),
            AccessibilityNodeInfoUtils.getActionLabelById(target, ACTION_CLICK.getId()))) {
      return touchFocus(focus, eventId) || clickNode(focus, eventId);
    }
    return sendClick(target, eventId) || touchFocus(focus, eventId) || tapForClick(target);
  }

  public boolean clickNode(AccessibilityNodeInfoCompat node, EventId eventId) {
    if (node == null || pipeline == null) {
      return false;
    }
    node = Scripts.actionTarget(node, false);
    return sendClick(node, eventId) || tapForClick(node);
  }

  /**
   * Activates {@code node} with a click the app answers: a link inside it, its click action, the
   * click action of the item around it when it is text inside an item, or the click action of the
   * button it is the caption of ({@link CaptionButtons}). Returns whether the app took the click.
   */
  /**
   * Opens or closes a tree item or row of a web page that can be expanded or collapsed with a tap
   * on it, as a finger would. Chromium's click action only selects a tree item, and its expand and
   * collapse actions don't reach the page's script, so a tree that opens its items on a click
   * stayed closed. Returns whether it tapped.
   */
  private boolean toggleWebTreeItem(AccessibilityNodeInfoCompat node, EventId eventId) {
    if (!WebInterfaceUtils.supportsWebActions(node)) {
      return false;
    }
    @Nullable String role = BrowseRoles.of(node);
    if (!TextUtils.equals(role, "treeItem") && !TextUtils.equals(role, "row")) {
      return false;
    }
    if (!PerformActionUtils.isNodeSupportAction(node, AccessibilityNodeInfoCompat.ACTION_EXPAND)
        && !PerformActionUtils.isNodeSupportAction(
            node, AccessibilityNodeInfoCompat.ACTION_COLLAPSE)) {
      return false;
    }
    return touchFocus(node, labelBounds(node), eventId);
  }

  /**
   * Where the label of tree item {@code node} is: its children before the group of its own items,
   * such as an icon and a name, or the whole item if it has no such children. The middle of an
   * open item can be one of its own items.
   */
  /** Roles of what holds a tree item's own items. */
  private static final ImmutableSet<String> TREE_GROUP_ROLES =
      ImmutableSet.of("group", "list", "tree", "treeItem");

  private static Rect labelBounds(AccessibilityNodeInfoCompat node) {
    Rect label = new Rect();
    Rect child = new Rect();
    for (int i = 0; i < node.getChildCount(); i++) {
      AccessibilityNodeInfoCompat item = node.getChild(i);
      if (item == null) {
        continue;
      }
      @Nullable String role = BrowseRoles.of(item);
      if (TREE_GROUP_ROLES.contains(role)
          || (item.getChildCount() > 0
              && TextUtils.isEmpty(item.getText())
              && !TextUtils.equals(role, "genericContainer"))) {
        // The group of the item's own items. Gecko puts the icon and name in a container.
        break;
      }
      item.getBoundsInScreen(child);
      label.union(child);
    }
    if (label.isEmpty()) {
      node.getBoundsInScreen(label);
    }
    return label;
  }

  private boolean sendClick(AccessibilityNodeInfoCompat node, EventId eventId) {
    // Drop the focused item's usage hint, which would otherwise be spoken after the item is
    // activated, ahead of the next window's name.
    pipeline.returnFeedback(eventId, Feedback.interrupt(Feedback.HINT, /* level= */ 2));

    if (globalVariables.supportClickableLinks() && tryClickLinks(node, eventId)) {
      noteActivation("Activate a link", node, true);
      return true;
    }

    if (toggleWebTreeItem(node, eventId)) {
      return true;
    }

    if (PerformActionUtils.isNodeSupportAction(node, AccessibilityNodeInfoCompat.ACTION_CLICK)) {
      boolean clicked =
          pipeline.returnFeedback(eventId, Feedback.nodeAction(node, ACTION_CLICK.getId()));
      noteActivation("Activate with the click action", node, clicked);
      if (clicked) {
        return true;
      }
    }
    AccessibilityNodeInfoCompat item = itemOfTextInside(node, ACTION_CLICK.getId());
    if (item != null) {
      boolean clicked =
          pipeline.returnFeedback(eventId, Feedback.nodeAction(item, ACTION_CLICK.getId()));
      noteActivation("Activate with the click action of the item around the text", item, clicked);
      if (clicked) {
        return true;
      }
    }
    AccessibilityNodeInfoCompat button = CaptionButtons.buttonOf(node);
    if (button != null) {
      boolean clicked =
          pipeline.returnFeedback(eventId, Feedback.nodeAction(button, ACTION_CLICK.getId()));
      noteActivation(
          "Activate with the click action of the button the caption names", button, clicked);
      if (clicked) {
        return true;
      }
    }
    return false;
  }

  /**
   * Activates {@code node} without a click the app took: Android's tap on the focus where SandFly
   * detects gestures itself, otherwise a simulated double tap.
   */
  private boolean tapForClick(AccessibilityNodeInfoCompat node) {
    if (gestureDetectionState.gestureDetector()) {
      TouchInteractionController controller =
          service.getTouchInteractionController(
              AccessibilityWindowInfoUtils.getDisplayId(node.getWindow()));
      if (controller != null) {
        // Android's tap would land on a SandFly surface over the whole screen, such as braille
        // commands, and not on the item.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
            && HandwritingOverlay.tapThrough(controller::performClick)) {
          noteActivation(
              "Activate with Android's tap on the focus through a SandFly surface", node, true);
          return true;
        }
        controller.performClick();
        noteActivation("Activate with Android's tap on the focus, no click action", node, true);
        return true;
      }
    }
    // When none of the preceding conditions are met, the last resort is simulating click event.
    boolean simulated = simulateClickOnNode(service, node);
    noteActivation("Activate with a simulated click, no click action", node, simulated);
    return simulated;
  }

  /**
   * Notes for problem reports how {@code node} was activated or long pressed, and whether the app
   * or Android took it. Notes name only the item's class and package.
   */
  private static void noteActivation(
      String how, @Nullable AccessibilityNodeInfoCompat node, boolean taken) {
    String text =
        String.format(
            Locale.ROOT,
            "%s: %s in %s, %s",
            how,
            (node == null) ? null : node.getClassName(),
            (node == null) ? null : node.getPackageName(),
            taken ? "taken" : "not taken");
    LogUtils.d(TAG, "%s", text);
    ReportNotes.activation.add(text);
  }

  public boolean doubleClickCurrentFocus(EventId eventId) {
    AccessibilityNodeInfoCompat currentFocus =
        accessibilityFocusMonitor.getAccessibilityFocus(/* useInputFocusIfEmpty= */ false);
    return doubleClickNode(currentFocus, eventId);
  }

  public boolean doubleClickNode(AccessibilityNodeInfoCompat node, EventId eventId) {
    return pipeline.returnFeedback(eventId, Feedback.edit(node, SELECT_SEGMENT))
        || simulateDoubleClickOnNode(service, node);
  }

  public boolean longClickCurrentFocus(EventId eventId) {
    AccessibilityNodeInfoCompat currentFocus =
        accessibilityFocusMonitor.getAccessibilityFocus(/* useInputFocusIfEmpty= */ false);
    return longClickNode(currentFocus, eventId, /* touchInHomeApp= */ true);
  }

  public boolean longClickNode(AccessibilityNodeInfoCompat node, EventId eventId) {
    return longClickNode(node, eventId, /* touchInHomeApp= */ false);
  }

  /**
   * Long presses {@code node} with the long click action, or with {@code touchInHomeApp}, for the
   * Touch and hold command, with a touch held on it when it is an item of the home app; see {@link
   * TouchHold#longPressInHomeApp}.
   */
  private boolean longClickNode(
      AccessibilityNodeInfoCompat node, EventId eventId, boolean touchInHomeApp) {
    if (node == null || pipeline == null) {
      return false;
    }
    node = Scripts.actionTarget(node, true);
    AccessibilityNodeInfoCompat item = itemOfTextInside(node, ACTION_LONG_CLICK.getId());
    AccessibilityNodeInfoCompat target = (item != null) ? item : node;
    if (touchInHomeApp && service instanceof SandFlyService sandFly
        && TouchHold.longPressInHomeApp(sandFly, target)) {
      noteActivation("Long press with a held touch in the home app", target, true);
      return true;
    }
    boolean pressed =
        pipeline.returnFeedback(eventId, Feedback.nodeAction(target, ACTION_LONG_CLICK.getId()));
    noteActivation(
        PerformActionUtils.isNodeSupportAction(target, ACTION_LONG_CLICK.getId())
            ? "Long press with the long click action"
            : "Long press with the long click action, not listed",
        target,
        pressed);
    return pressed;
  }

  /**
   * With Focus text inside items separately on, or in a {@link LongItem}, returns the nearest
   * ancestor of focused text that supports {@code action} when the text itself isn't actionable, so
   * that activating the text activates its item. Returns null otherwise.
   */
  private static @Nullable AccessibilityNodeInfoCompat itemOfTextInside(
      AccessibilityNodeInfoCompat node, int action) {
    if (AccessibilityNodeInfoUtils.isActionableForAccessibility(node)
        || PerformActionUtils.isNodeSupportAction(node, action)
        || !(AccessibilityNodeInfoUtils.focusesTextInsideItems()
            || LongItem.isInLongItem(node))) {
      return null;
    }
    return AccessibilityNodeInfoUtils.getMatchingAncestor(
        node,
        new Filter<AccessibilityNodeInfoCompat>() {
          @Override
          public boolean accept(AccessibilityNodeInfoCompat ancestor) {
            return AccessibilityNodeInfoUtils.isVisible(ancestor)
                && PerformActionUtils.isNodeSupportAction(ancestor, action);
          }
        });
  }

  public boolean clickCurrentHierarchical(@Nullable EventId eventId) {
    AccessibilityNodeInfoCompat currentFocus =
        accessibilityFocusMonitor.getAccessibilityFocus(/* useInputFocusIfEmpty= */ false);
    if (currentFocus == null) {
      return false;
    }
    AccessibilityNodeInfoCompat nodeToClick =
        AccessibilityNodeInfoUtils.getSelfOrMatchingAncestor(
            currentFocus, AccessibilityNodeInfoUtils.FILTER_CLICKABLE);
    return pipeline.returnFeedback(eventId, Feedback.nodeAction(nodeToClick, ACTION_CLICK.getId()));
  }

  public void clearAccessibilityFocus(EventId eventId) {
    focusManagerInternal.clearAccessibilityFocus(eventId);
  }

  /** Allows menus to prevent announcing content-focus event after edit-menu dismissed. */
  public void setMuteNextFocus() {
    focusManagerInternal.setMuteNextFocus();
  }

  /** Makes every focus set silent until called with false. */
  public void setMuteFocus(boolean mute) {
    focusManagerInternal.setMuteFocus(mute);
  }

  public void renewEnsureFocus() {
    focusManagerInternal.renewEnsureFocus();
  }

  /**
   * Gives {@code node} input focus. The input focus event that follows is not taken as the app
   * moving focus, nor is an event for another node that comes first, such as the window's first
   * item focused as the window leaves touch mode.
   */
  public void setInputFocus(@NonNull AccessibilityNodeInfoCompat node, EventId eventId) {
    focusManagerInternal.setFocus(eventId, node);
  }

  /** Passes through to FocusManagerInternal.setAccessibilityFocus() */
  public boolean setAccessibilityFocus(
      @NonNull AccessibilityNodeInfoCompat node,
      boolean forceRefocusIfAlreadyFocused,
      @NonNull FocusActionInfo focusActionInfo,
      EventId eventId) {
    return focusManagerInternal.setAccessibilityFocus(
        node, forceRefocusIfAlreadyFocused, focusActionInfo, eventId);
  }

  /**
   * Caches the current focused node especially for context menu and dialogs, which is used to
   * restore focus when context menu or dialog closes. It can work by calling {@code
   * overrideNextFocusRestorationForWindowTransition} before next window transition to invoke {@code
   * restoreFocus} when screen state changes to restore the cached focus.
   *
   * <p>If the cached focused node is null, the current focused node will be the target node for
   * restore focus.
   *
   * <p>This is a workaround to restore focus when returning from special windows or web containers,
   * other cases will fallback to standard flow to assign focus. And it is used for below cases:
   * <li>non-active window: REFERTO, restore focus on non-active window after popup
   *     window close.
   * <li>system window: REFERTO, restore focus on system window after popup window
   *     close.
   * <li>WebView: REFERTO, restore focus on a view in a web container after popup
   *     window close.
   *
   * @return true if cached node successfully, otherwise false
   */
  public boolean cacheNodeToRestoreFocus(@Nullable AccessibilityNodeInfoCompat targetNode) {
    if (targetNode != null) {
      history.cacheNodeToRestoreFocus(targetNode);
      return true;
    } else {
      targetNode =
          accessibilityFocusMonitor.getAccessibilityFocus(/* useInputFocusIfEmpty= */ false);
    }
    if (targetNode == null) {
      return false;
    }

    if (WebInterfaceUtils.isWebContainer(targetNode)) {
      history.cacheNodeToRestoreFocus(targetNode);
      return true;
    }

    AccessibilityWindowInfoCompat windowInfoCompat =
        AccessibilityNodeInfoUtils.getWindow(targetNode);

    if (windowInfoCompat != null
        && (!windowInfoCompat.isActive()
            || windowInfoCompat.getType() == AccessibilityWindowInfo.TYPE_SYSTEM)) {
      history.cacheNodeToRestoreFocus(targetNode);
      return true;
    }

    return false;
  }

  /**
   * Clears node to restore focus after context menu/dialog closes, and returns whether node
   * existed.
   */
  public boolean popCachedNodeToRestoreFocus() {
    return (history.popCachedNodeToRestoreFocus() != null);
  }

  /** Restore focus with the node cached before context menu or dialog appeared. */
  public boolean restoreFocus(@Nullable EventId eventId) {
    AccessibilityNodeInfoCompat nodeToRestoreFocus = history.popCachedNodeToRestoreFocus();
    if (nodeToRestoreFocus == null) {
      return false;
    }

    // A web page's item off screen, as a list of the page's links chooses, is scrolled to.
    if (!nodeToRestoreFocus.refresh()
        || (!nodeToRestoreFocus.isVisibleToUser() && !BrowseBuffers.isItem(nodeToRestoreFocus))) {
      return false;
    }
    // Checks if the node is in the window for pane changes.
    // b/365017291: Only check native nodes because sometimes the WebView is gone in the node tree.
    if (!WebInterfaceUtils.isWebContainer(nodeToRestoreFocus)
        && !AccessibilityNodeInfoUtils.isInWindow(
            nodeToRestoreFocus, AccessibilityNodeInfoUtils.getWindow(nodeToRestoreFocus))) {
      LogUtils.e(TAG, "Do not restore focus from the invalid node " + nodeToRestoreFocus);
      return false;
    }
    return focusManagerInternal.setAccessibilityFocus(
        nodeToRestoreFocus,
        /* forceRefocusIfAlreadyFocused= */ false,
        FocusActionInfo.builder()
            .setSourceAction(FocusActionInfo.SCREEN_STATE_CHANGE)
            .setInitialFocusType(FocusActionInfo.RESTORED_LAST_FOCUS)
            .build(),
        eventId);
  }

  /** Restores focus precisely at the next {@link ScreenState} change. */
  public void overrideNextFocusRestorationForWindowTransition() {
    actorState.setOverrideFocusRestore();
  }

  /**
   * Checks the accessibility focused node on the current screen, and requests an initial focus if
   * no focused node is found.
   */
  public boolean ensureAccessibilityFocusOnScreen(EventId eventId) {
    return focusManagerInternal.ensureAccessibilityFocusOnScreen(eventId);
  }

  /** Notes a Back, before it runs, for focus to return to the list item activated before it. */
  public void onBack() {
    focusManagerInternal.onBack();
  }

  /** Notes a Back that an app runs itself, unless SandFly noted it already. */
  public void onBackInApp() {
    focusManagerInternal.onBackInApp();
  }

  /** Ends the pending Back, given up before it ran. */
  public void onBackCancelled() {
    focusManagerInternal.onBackCancelled();
  }

  /** Focuses the list item activated before the last Back, when its list is shown again. */
  public boolean restoreActivatedItemAfterBack(EventId eventId) {
    return focusManagerInternal.restoreActivatedItemAfterBack(eventId);
  }

  /**
   * Attempts to announce the URL of the focused content or notify if content contains any URLs. If
   * no URL is found, returns false.
   */
  public boolean readFocusedContentLinkUrl(EventId eventId) {
    String warningMessage = service.getString(R.string.read_link_url_no_url_found);
    AccessibilityNodeInfoCompat focusedNode =
        accessibilityFocusMonitor.getAccessibilityFocus(/* useInputFocusIfEmpty= */ false);
    if (focusedNode == null) {
      pipeline.returnFeedback(eventId, Feedback.speech(warningMessage));
      return false;
    }
    if (!readUrlFromExtraBundle(focusedNode, eventId)
        && !readUrlFromLinkSpan(focusedNode, eventId)) {
      pipeline.returnFeedback(eventId, Feedback.speech(warningMessage));
      return false;
    }
    return true;
  }

  /**
   * Reads the URL from the node's extras bundle. Returns false if extras bundle does not contain
   * key or value is empty string.
   */
  private boolean readUrlFromExtraBundle(
      @NonNull AccessibilityNodeInfoCompat focusedNode, EventId eventId) {
    // Target URL string comes from AccessibilityNodeInfoBuilder#EXTRAS_KEY_TARGET_URL defined at
    // go/a11y_node_info_builder_extra_target_url_key.
    final String urlKey = "AccessibilityNodeInfo.targetUrl";
    Object urlValue = focusedNode.getExtras().get(urlKey);
    if (urlValue != null && urlValue.toString().length() > 0) {
      return pipeline.returnFeedback(
          eventId, Feedback.speech(service.getString(R.string.read_link_url_url_found, urlValue)));
    }
    return false;
  }

  /**
   * Reads the URL from the node's LinkSpan or notifies if node contains more than one LinkSpan.
   * Returns false if node does not contain LinkSpans or focused index is out-of-range.
   */
  private boolean readUrlFromLinkSpan(
      @NonNull AccessibilityNodeInfoCompat focusedNode, EventId eventId) {
    final List<LinkSpan> linkSpans = LinkUtils.getLinkSpansInNodeGroup(focusedNode);
    if (linkSpans.isEmpty()) {
      return false;
    }
    int index = getFocusedLinkIndex(focusedNode);
    // Node contains a single link then read available link.
    if (linkSpans.size() == 1) {
      index = 0;
    }
    // Index is within valid range then read URL.
    if (0 <= index && index < linkSpans.size()) {
      // Nodes that provide the URL in the span matching the focused link index.
      LinkSpan linkSpan = linkSpans.get(index);
      if (linkSpan.span instanceof URLSpan span) {
        return pipeline.returnFeedback(
            eventId,
            Feedback.speech(service.getString(R.string.read_link_url_url_found, span.getURL())));
      } else {
        return pipeline.returnFeedback(
            eventId,
            Feedback.speech(service.getString(R.string.read_link_url_url_found, linkSpan.label)));
      }
    }
    // Node contains multiple links but no focused link.
    return pipeline.returnFeedback(
        eventId, Feedback.speech(service.getString(R.string.read_link_url_multiple_links_found)));
  }

  /** Simulates a click on the center of a view. */
  private boolean simulateClickOnNode(
      AccessibilityService accessibilityService, AccessibilityNodeInfoCompat node) {
    Rect rect = new Rect();
    node.getBoundsInScreen(rect);
    Path path = new Path();
    path.moveTo(rect.centerX(), rect.centerY());
    int durationMs = ViewConfiguration.getTapTimeout();
    GestureDescription gestureDescription =
        new GestureDescription.Builder()
            .addStroke(new StrokeDescription(path, /* startTime= */ 0, durationMs))
            .addStroke(new StrokeDescription(path, durationMs + STROKE_TIME_GAP_MS, durationMs))
            .build();
    return accessibilityService.dispatchGesture(
        gestureDescription, /* callback= */ null, /* handler= */ null);
  }

  /** Simulates a double-click on the center of a view. */
  private boolean simulateDoubleClickOnNode(
      AccessibilityService accessibilityService, AccessibilityNodeInfoCompat node) {
    Rect rect = new Rect();
    node.getBoundsInScreen(rect);
    Path path = new Path();
    path.moveTo(rect.centerX(), rect.centerY());
    int durationMs = ViewConfiguration.getTapTimeout();
    GestureDescription gestureDescription =
        new GestureDescription.Builder()
            .addStroke(new StrokeDescription(path, /* startTime= */ 0, durationMs))
            .addStroke(new StrokeDescription(path, durationMs + STROKE_TIME_GAP_MS, durationMs))
            .addStroke(
                new StrokeDescription(path, 2L * (durationMs + STROKE_TIME_GAP_MS), durationMs))
            .addStroke(
                new StrokeDescription(path, 3L * (durationMs + STROKE_TIME_GAP_MS), durationMs))
            .build();
    return accessibilityService.dispatchGesture(
        gestureDescription, /* callback= */ null, /* handler= */ null);
  }

  /**
   * Clicks the native links in the node by priorities:
   * <li>If a link inside the node is focused, click the current focused link.
   * <li>If the node is clickable, return false to continue to click the node.
   * <li>If the node has single link, click the single link.
   * <li>If the node has multiple links, show the context menu.
   *
   * @return true if any link is clicked, otherwise false.
   */
  private boolean tryClickLinks(AccessibilityNodeInfoCompat node, EventId eventId) {
    int focusedLinkIndex = getFocusedLinkIndex(node);

    if (focusedLinkIndex == FocusActionInfo.LINK_INDEX_NOT_SET
        && AccessibilityNodeInfoUtils.isClickable(node)) {
      return false;
    }

    final List<LinkSpan> linkSpans = LinkUtils.getLinkSpansInNodeGroup(node);
    if (linkSpans.isEmpty()) {
      return false;
    }

    int index = -1;
    if (linkSpans.size() == 1) {
      index = 0;
    } else if (focusedLinkIndex >= 0 && focusedLinkIndex < linkSpans.size()) {
      index = focusedLinkIndex;
    }

    LogUtils.d(TAG, "tryClickLinks with index=%s", index);
    if (index >= 0) {
      LinkSpan linkSpan = linkSpans.get(index);
      return LinkUtils.activateLinkSpan(service, linkSpan);
    } else {
      return menuManager.showMenu(CUSTOM_ACTION, eventId);
    }
  }

  private int getFocusedLinkIndex(AccessibilityNodeInfoCompat node) {
    FocusActionRecord focusActionRecord = history.getLastFocusActionRecord();
    if (focusActionRecord == null) {
      return FocusActionInfo.LINK_INDEX_NOT_SET;
    }
    int curLinkIndex = focusActionRecord.getExtraInfo().getFocusedLinkIndex();
    if (node.equals(focusActionRecord.getFocusedNode()) && (curLinkIndex >= 0)) {
      return curLinkIndex;
    }
    return FocusActionInfo.LINK_INDEX_NOT_SET;
  }

  @Override
  public void newItemFocused(
      AccessibilityNodeInfo nodeInfo, Interpretation.@NonNull AccessibilityFocused axFocused) {
    AccessibilityNodeInfoCompat node = AccessibilityNodeInfoUtils.toCompat(nodeInfo);
    if (node == null || axFocused.focusActionInfo() == null) {
      return;
    }
    if (FocusActorHelper.shouldSyncInputFocusToAccessibilityFocus(
        service, node, axFocused.focusActionInfo())) {
      focusManagerInternal.setFocus(EVENT_ID_UNTRACKED, node);
    }
    if (axFocused.focusActionInfo().sourceAction != FocusActionInfo.LOGICAL_NAVIGATION
        && axFocused.focusActionInfo().sourceAction != FocusActionInfo.TOUCH_EXPLORATION) {
      pipeline.returnFeedback(
          EVENT_ID_UNTRACKED, Feedback.speech(Feedback.Speech.Action.RESET_FORMATTING_HISTORY));
    }
  }
}
