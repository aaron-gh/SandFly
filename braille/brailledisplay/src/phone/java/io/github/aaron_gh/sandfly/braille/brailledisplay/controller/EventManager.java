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

package io.github.aaron_gh.sandfly.braille.brailledisplay.controller;

import static android.view.accessibility.AccessibilityEvent.TYPE_ANNOUNCEMENT;
import static android.view.accessibility.AccessibilityEvent.TYPE_NOTIFICATION_STATE_CHANGED;
import static android.view.accessibility.AccessibilityEvent.TYPE_VIEW_ACCESSIBILITY_FOCUSED;
import static android.view.accessibility.AccessibilityEvent.TYPE_VIEW_ACCESSIBILITY_FOCUS_CLEARED;
import static android.view.accessibility.AccessibilityEvent.TYPE_VIEW_FOCUSED;
import static android.view.accessibility.AccessibilityEvent.TYPE_VIEW_TEXT_SELECTION_CHANGED;
import static android.view.accessibility.AccessibilityEvent.TYPE_WINDOWS_CHANGED;
import static android.view.accessibility.AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED;
import static android.view.accessibility.AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED;
import static io.github.aaron_gh.sandfly.braille.brltty.BrailleInputEvent.CMD_TOGGLE_BRAILLE_GRADE;

import android.content.Context;
import android.os.PowerManager;
import android.text.TextUtils;
import android.view.accessibility.AccessibilityEvent;
import androidx.annotation.Nullable;
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat;
import io.github.aaron_gh.sandfly.braille.brailledisplay.BrailleDisplayLog;
import io.github.aaron_gh.sandfly.braille.brailledisplay.FeatureFlagReader;
import io.github.aaron_gh.sandfly.braille.brailledisplay.R;
import io.github.aaron_gh.sandfly.braille.brailledisplay.SupportedCommand;
import io.github.aaron_gh.sandfly.braille.brailledisplay.analytics.BrailleDisplayAnalytics;
import io.github.aaron_gh.sandfly.braille.brailledisplay.controller.BdController.BehaviorDisplayer;
import io.github.aaron_gh.sandfly.braille.brailledisplay.controller.BdController.BehaviorFocus;
import io.github.aaron_gh.sandfly.braille.brailledisplay.controller.BdController.BehaviorIme;
import io.github.aaron_gh.sandfly.braille.brailledisplay.controller.BdController.BehaviorNavigation;
import io.github.aaron_gh.sandfly.braille.brailledisplay.controller.BdController.BehaviorNodeText;
import io.github.aaron_gh.sandfly.braille.brailledisplay.controller.BdController.BehaviorScreenReader;
import io.github.aaron_gh.sandfly.braille.brailledisplay.controller.CellsContentConsumer.Reason;
import io.github.aaron_gh.sandfly.braille.brailledisplay.controller.popupmessage.PopUpHistory;
import io.github.aaron_gh.sandfly.braille.brailledisplay.controller.popupmessage.SnackbarParser;
import io.github.aaron_gh.sandfly.braille.brailledisplay.controller.utils.BrailleKeyBindingUtils;
import io.github.aaron_gh.sandfly.braille.brltty.BrailleInputEvent;
import io.github.aaron_gh.sandfly.braille.common.BrailleCommonSandFlySpeaker;
import io.github.aaron_gh.sandfly.braille.common.BrailleUserPreferences;
import io.github.aaron_gh.sandfly.braille.common.FeedbackManager;
import io.github.aaron_gh.sandfly.braille.common.SandFlySpeaker.AnnounceType;
import io.github.aaron_gh.sandfly.braille.interfaces.ScreenReaderActionPerformer.ScreenReaderAction;
import io.github.aaron_gh.sandfly.braille.interfaces.SandFlyForBrailleDisplay.CustomLabelAction;
import io.github.aaron_gh.sandfly.braille.interfaces.BrailleExplorerKeys;
import io.github.aaron_gh.sandfly.utils.AccessibilityEventUtils;
import io.github.aaron_gh.sandfly.utils.ClassLoadingCache;
import com.google.errorprone.annotations.CanIgnoreReturnValue;
import java.util.List;

/** A class that transfers events to responding event consumers. */
public class EventManager implements EventConsumer {
  private static final String TAG = "EventManager";

  /** Accessibility event types that are related to announcements. */
  private static final int ANNOUNCEMENT_EVENT_MASK =
      TYPE_NOTIFICATION_STATE_CHANGED | TYPE_ANNOUNCEMENT | TYPE_WINDOW_CONTENT_CHANGED;

  /** Accessibility event types that warrant rechecking the current state. */
  private static final int UPDATE_STATE_EVENT_MASK =
      TYPE_VIEW_FOCUSED
          | TYPE_WINDOWS_CHANGED
          | TYPE_WINDOW_STATE_CHANGED
          | TYPE_WINDOW_CONTENT_CHANGED
          | TYPE_VIEW_ACCESSIBILITY_FOCUSED
          | TYPE_VIEW_TEXT_SELECTION_CHANGED
          | TYPE_VIEW_ACCESSIBILITY_FOCUS_CLEARED
          | ANNOUNCEMENT_EVENT_MASK;

  private final Context context;
  private final DefaultConsumer defaultConsumer;
  private final EditorConsumer editorConsumer;
  private final SystemEventConsumer systemEventConsumer;
  private final CaptionConsumer captionConsumer;
  private final BehaviorIme behaviorIme;
  private final BehaviorFocus behaviorFocus;
  private final BehaviorNodeText behaviorNodeText;
  private final BehaviorDisplayer behaviorDisplayer;
  private final BehaviorNavigation behaviorNavigation;
  private final BehaviorScreenReader behaviorScreenReader;
  private final CellsContentConsumer cellsContentConsumer;
  private final PowerManager powerManager;
  private final AutoScrollManager autoScrollManager;
  private final FeedbackManager feedbackManager;
  private final PopUpHistory popUpHistory;
  private EventConsumer currentConsumer;
  /**
   * Whether the editor consumer was active after the default consumer, so the common display
   * content no longer shows the focused node.
   */
  private boolean editorActiveSinceDefault;
  private boolean windowActive;
  private boolean learningModeActive;
  private static final String LEARNING_MODE_CLASS_NAME =
      "io.github.aaron_gh.sandfly.braille.brailledisplay.settings.BrailleLearningModeActivity";

  public EventManager(
      Context context,
      CellsContentConsumer cellsContentConsumer,
      FeedbackManager feedbackManager,
      BehaviorIme behaviorIme,
      BehaviorFocus behaviorFocus,
      BehaviorScreenReader behaviorScreenReader,
      BehaviorNodeText behaviorNodeText,
      BehaviorDisplayer behaviorDisplayer,
      BehaviorNavigation behaviorNavigation) {
    this.context = context;
    this.cellsContentConsumer = cellsContentConsumer;
    this.autoScrollManager =
        new AutoScrollManager(context, behaviorNavigation, feedbackManager, behaviorDisplayer);
    this.popUpHistory = new PopUpHistory(context, behaviorDisplayer);
    this.behaviorIme = behaviorIme;
    this.behaviorScreenReader = behaviorScreenReader;
    this.behaviorFocus = behaviorFocus;
    this.behaviorNodeText = behaviorNodeText;
    this.behaviorDisplayer = behaviorDisplayer;
    this.behaviorNavigation = behaviorNavigation;
    this.feedbackManager = feedbackManager;
    defaultConsumer =
        new DefaultConsumer(
            context,
            cellsContentConsumer,
            feedbackManager,
            behaviorNodeText,
            behaviorFocus,
            behaviorScreenReader,
            behaviorDisplayer,
            behaviorIme);
    editorConsumer = new EditorConsumer(context, feedbackManager, behaviorIme);
    systemEventConsumer =
        new SystemEventConsumer(context, behaviorDisplayer, cellsContentConsumer, popUpHistory);
    captionConsumer = new CaptionConsumer(context, cellsContentConsumer);
    currentConsumer = defaultConsumer;
    powerManager = (PowerManager) context.getSystemService(Context.POWER_SERVICE);
    windowActive = behaviorIme.isOnscreenKeyboardActive();
  }

  @Override
  public void onActivate() {
    currentConsumer.onActivate();
  }

  @Override
  public void onDeactivate() {
    currentConsumer.onDeactivate();
    autoScrollManager.stop();
  }

  @Override
  public void onAccessibilityEvent(AccessibilityEvent event) {
    BrailleDisplayLog.v(TAG, "isInteractive: " + powerManager.isInteractive());
    if (powerManager.isInteractive()) {
      int eventType = event.getEventType();
      if ((eventType & (UPDATE_STATE_EVENT_MASK | CollectionCells.EVENT_MASK)) == 0) {
        return;
      }
      // A grid, table or list that names the cell it moved to, as Google Sheets does: the cell
      // takes the place of the focused item, whether device messages are shown or not.
      @Nullable
      CellsContent cell =
          behaviorIme.acceptInput() ? null : defaultConsumer.collectionCellContent(event);
      if (cell != null) {
        updateConsumer(event);
        if (currentConsumer == defaultConsumer) {
          defaultConsumer.showCollectionCell(cell);
        } else {
          currentConsumer.onAccessibilityEvent(event);
        }
      } else if ((eventType & UPDATE_STATE_EVENT_MASK) == 0) {
        return;
      } else if (FeatureFlagReader.usePopupMessage(context)
          && BrailleUserPreferences.readPopupMessageEnabled(context)
          && isAnnouncement(event)) {
        // Popups use timed content and can appear while the editor still owns the pending word.
        systemEventConsumer.onAccessibilityEvent(event);
      } else {
        updateConsumer(event);
        currentConsumer.onAccessibilityEvent(event);
      }
    } else {
      // Clear the cell bar.
      cellsContentConsumer.setContent(new CellsContent(""), Reason.SCREEN_OFF);
      autoScrollManager.stop();
      return;
    }
    // Detect keyboard visibility.
    if (event.getEventType() == AccessibilityEvent.TYPE_WINDOWS_CHANGED) {
      boolean currentWindowActive = behaviorIme.isOnscreenKeyboardActive();
      if (windowActive != currentWindowActive) {
        windowActive = currentWindowActive;
        displayKeyboardVisibilityChangedTimedMessage(windowActive);
      }
    }
    // Update learning mode state based on focused activity.
    if (FeatureFlagReader.enableBrailleDisplayLearnMode(context)
        && event.getEventType() == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) {
      boolean previouslyActive = learningModeActive;
      learningModeActive = event.getClassName() == LEARNING_MODE_CLASS_NAME;
      maybeAnnounceLearningModeState(previouslyActive, learningModeActive);
    }
  }

  /** Moves to an item that the display shows: the braille focus, or SandFly focus. */
  public boolean focusItem(AccessibilityNodeInfoCompat node) {
    return defaultConsumer.focusItem(node);
  }

  /** Moves to the next or previous item: the braille focus, or SandFly focus. */
  public boolean moveItem(boolean forward) {
    return defaultConsumer.moveItem(forward);
  }

  @Override
  @CanIgnoreReturnValue
  public boolean onMappedInputEvent(BrailleInputEvent event) {
    BrailleDisplayLog.v(TAG, "onMappedInputEvent: " + event.getCommand());
    int command = event.getCommand();
    logBrailleCommands(command);
    if (shouldOverrideCommandForLearningMode() && handleLearningModeOverrides(command)) {
      return true;
    }
    if (shouldPanUp(command)) {
      if (behaviorNavigation.panUp()) {
        return true;
      }
      feedbackManager.emitFeedback(FeedbackManager.Type.NAVIGATE_OUT_OF_BOUNDS);
    } else if (shouldPanDown(command)) {
      if (behaviorNavigation.panDownWhenAutoScrollDisabled()) {
        return true;
      }
      feedbackManager.emitFeedback(FeedbackManager.Type.NAVIGATE_OUT_OF_BOUNDS);
    } else {
      // An explorer that is on, such as the math explorer, takes its commands first, before the
      // equation it shows is dismissed.
      if (BrailleExplorerKeys.isActive() && offerToExplorer(event)) {
        return true;
      }
      if (handleHigherPriorityCommands(event)) {
        return true;
      }
      // A display that follows the review cursor moves it, outside text fields.
      updateConsumer(/* event= */ null);
      if (currentConsumer == defaultConsumer && defaultConsumer.handleReviewCommand(event)) {
        return true;
      }
      // Global commands can't be overridden.
      if (handleGlobalCommands(event)) {
        return true;
      }
      if (handleSandFlyCommands(event)) {
        return true;
      }
      if (handleGeneralCommands(event)) {
        return true;
      }
      if (handleOtherCommands(event)) {
        return true;
      }
      feedbackManager.emitFeedback(FeedbackManager.Type.UNKNOWN_COMMAND);
    }
    return false;
  }

  /** Offers a command to the explorer that is on, as the move it stands for. */
  private boolean offerToExplorer(BrailleInputEvent event) {
    BrailleExplorerKeys.Action action;
    int index = -1;
    switch (event.getCommand()) {
      case BrailleInputEvent.CMD_NAV_ITEM_NEXT -> action = BrailleExplorerKeys.Action.NEXT;
      case BrailleInputEvent.CMD_NAV_ITEM_PREVIOUS -> action = BrailleExplorerKeys.Action.PREVIOUS;
      case BrailleInputEvent.CMD_NAV_LINE_NEXT -> action = BrailleExplorerKeys.Action.ZOOM_IN;
      case BrailleInputEvent.CMD_NAV_LINE_PREVIOUS -> action = BrailleExplorerKeys.Action.ZOOM_OUT;
      case BrailleInputEvent.CMD_NAV_TOP -> action = BrailleExplorerKeys.Action.FIRST;
      case BrailleInputEvent.CMD_NAV_BOTTOM -> action = BrailleExplorerKeys.Action.LAST;
      case BrailleInputEvent.CMD_KEY_ENTER, BrailleInputEvent.CMD_ACTIVATE_CURRENT ->
          action = BrailleExplorerKeys.Action.ACTIVATE;
      case BrailleInputEvent.CMD_LONG_PRESS_CURRENT ->
          action = BrailleExplorerKeys.Action.WHERE_AM_I;
      case BrailleInputEvent.CMD_GLOBAL_BACK -> action = BrailleExplorerKeys.Action.EXIT;
      case BrailleInputEvent.CMD_ROUTE -> {
        action = BrailleExplorerKeys.Action.ROUTE;
        index = cellsContentConsumer.getTextIndexInWhole(event.getArgument());
      }
      default -> action = BrailleExplorerKeys.Action.OTHER;
    }
    return BrailleExplorerKeys.offer(action, index);
  }

  /** The device messages of the last hour, most recent first. */
  public List<String> recentDeviceMessages() {
    return popUpHistory.recentMessages();
  }

  /**
   * Stops auto scroll or dismisses the timed message, as any key does before its command runs.
   * Returns whether that used up the key press, so its command doesn't run.
   */
  public boolean stopAutoScrollOrDismissTimedMessage() {
    if (autoScrollManager.isActive()) {
      autoScrollManager.stop();
      return true;
    }
    return dismissTimedMessage();
  }

  /** Called when the reading control settings is changed. */
  public void onReadingControlSettingsChanged(String readingControlDescription) {
    behaviorDisplayer.displayTimedMessage(readingControlDescription);
  }

  /** Called when the reading control value is changed. */
  @Override
  public void onReadingControlValueChanged() {
    currentConsumer.onReadingControlValueChanged();
  }

  private void updateConsumer(@Nullable AccessibilityEvent event) {
    if (behaviorIme.acceptInput()) {
      setCurrentConsumer(editorConsumer);
    } else if (BrailleUserPreferences.readCaptionEnabled(context)
        && event != null
        && isCaption(event)) {
      setCurrentConsumer(captionConsumer);
    } else {
      setCurrentConsumer(defaultConsumer);
    }
  }

  /** Set the current consumer to the given consumer. */
  private void setCurrentConsumer(EventConsumer consumer) {
    if (currentConsumer != consumer) {
      currentConsumer.onDeactivate();
      currentConsumer = consumer;
      if (consumer == defaultConsumer && !editorActiveSinceDefault) {
        // Popups, live regions and captions are timed content shown over the common content, which
        // still shows the focused node. Keep its pan position.
        defaultConsumer.onActivateKeepingPosition();
      } else {
        currentConsumer.onActivate();
      }
      if (consumer == editorConsumer) {
        editorActiveSinceDefault = true;
      } else if (consumer == defaultConsumer) {
        editorActiveSinceDefault = false;
      }
    }
  }

  /** Logs triggered command. */
  private void logBrailleCommands(int command) {
    for (SupportedCommand cmd : SupportedCommand.getAvailableSupportedCommands(context)) {
      if (cmd.getCommand() == command) {
        BrailleDisplayAnalytics.getInstance(context).logBrailleCommand(command);
        break;
      }
    }
  }

  private boolean shouldPanUp(int command) {
    boolean reversePanningButtons = BrailleUserPreferences.readReversePanningButtons(context);
    return (command == BrailleInputEvent.CMD_NAV_PAN_UP && !reversePanningButtons)
        || (command == BrailleInputEvent.CMD_NAV_PAN_DOWN && reversePanningButtons);
  }

  private boolean shouldPanDown(int command) {
    boolean reversePanningButtons = BrailleUserPreferences.readReversePanningButtons(context);
    return (command == BrailleInputEvent.CMD_NAV_PAN_DOWN && !reversePanningButtons)
        || (command == BrailleInputEvent.CMD_NAV_PAN_UP && reversePanningButtons);
  }

  private void displayKeyboardVisibilityChangedTimedMessage(boolean visible) {
    String timedMessage;
    if (visible) {
      CharSequence keyboardName = behaviorIme.getOnScreenKeyboardName();
      keyboardName =
          TextUtils.isEmpty(keyboardName) ? context.getString(R.string.bd_keyboard) : keyboardName;
      timedMessage = context.getString(R.string.bd_keyboard_showing, keyboardName);
    } else {
      timedMessage = context.getString(R.string.bd_keyboard_hidden);
    }
    behaviorDisplayer.displayTimedMessage(timedMessage);
  }

  /**
   * Starts or stops auto scroll, or while it runs, changes its speed or stops it, for the braille
   * workspace. Returns whether the key is used up.
   */
  public boolean handleAutoScroll(BrailleInputEvent event) {
    return handleAutoscrollCommands(event);
  }

  /** Handles the auto-scroll commands. */
  private boolean handleAutoscrollCommands(BrailleInputEvent event) {
    if (autoScrollManager.isActive()) {
      if (event.getCommand() == BrailleInputEvent.CMD_BRAILLE_KEY) {
        SupportedCommand supportedCommand =
            BrailleKeyBindingUtils.convertToCommand(
                context, /* hasSpace= */ false, event.getArgument());
        if (shouldDecreaseAutoScrollDuration(supportedCommand)) {
          autoScrollManager.decreaseDuration();
          return true;
        } else if (shouldIncreaseAutoScrollDuration(supportedCommand)) {
          autoScrollManager.increaseDuration();
          return true;
        }
      }
      autoScrollManager.stop();
      return true;
    } else if (event.getCommand() == BrailleInputEvent.CMD_TOGGLE_AUTO_SCROLL) {
      if (autoScrollManager.isActive()) {
        autoScrollManager.stop();
      } else {
        autoScrollManager.start();
      }
      return true;
    }
    return false;
  }

  /** Returns whether to increase auto scroll duration. */
  private boolean shouldIncreaseAutoScrollDuration(SupportedCommand supportedCommand) {
    return supportedCommand != null
        && supportedCommand.getCommand() == BrailleInputEvent.CMD_INCREASE_AUTO_SCROLL_DURATION;
  }

  /** Returns whether to decrease auto scroll duration. */
  private boolean shouldDecreaseAutoScrollDuration(SupportedCommand supportedCommand) {
    return supportedCommand != null
        && supportedCommand.getCommand() == BrailleInputEvent.CMD_DECREASE_AUTO_SCROLL_DURATION;
  }

  /** Return whether the event is with type of announcements */
  private boolean isAnnouncement(AccessibilityEvent event) {
    if ((event.getEventType() & ANNOUNCEMENT_EVENT_MASK) != 0) {
      if ((event.getEventType() & TYPE_WINDOW_CONTENT_CHANGED) != 0) {
        AccessibilityNodeInfoCompat source = AccessibilityEventUtils.sourceCompat(event);
        return SnackbarParser.isAlert(source)
            || SystemEventConsumer.liveRegionOf(event, source) != null;
      }
      return true;
    }
    return false;
  }

  /** Return whether the event is with the class name of {@code SubtitleView}. */
  private boolean isCaption(AccessibilityEvent event) {
    AccessibilityNodeInfoCompat sourceNode = AccessibilityEventUtils.sourceCompat(event);
    if (sourceNode == null) {
      return false;
    }
    return ClassLoadingCache.checkInstanceOf(
        sourceNode.getClassName(), "androidx.media3.ui.SubtitleView");
  }

  /** Handles higher priority because it's in a special mode. */
  private boolean handleHigherPriorityCommands(BrailleInputEvent event) {
    return handleAutoscrollCommands(event) || handleTimedMessage(event);
  }

  /**
   * Handles global commands.
   *
   * @param event input event fromm braille display
   * @return return true when we own these actions return value is not related to talkback
   *     operation.
   */
  private boolean handleGlobalCommands(BrailleInputEvent event) {
    boolean success;
    switch (event.getCommand()) {
      case BrailleInputEvent.CMD_GLOBAL_HOME ->
          success = behaviorScreenReader.performAction(ScreenReaderAction.GLOBAL_HOME);
      case BrailleInputEvent.CMD_GLOBAL_BACK ->
          success = behaviorScreenReader.performAction(ScreenReaderAction.GLOBAL_BACK);
      case BrailleInputEvent.CMD_GLOBAL_RECENTS ->
          success = behaviorScreenReader.performAction(ScreenReaderAction.GLOBAL_RECENTS);
      case BrailleInputEvent.CMD_GLOBAL_NOTIFICATIONS ->
          success = behaviorScreenReader.performAction(ScreenReaderAction.GLOBAL_NOTIFICATIONS);
      case BrailleInputEvent.CMD_QUICK_SETTINGS ->
          success = behaviorScreenReader.performAction(ScreenReaderAction.GLOBAL_QUICK_SETTINGS);
      case BrailleInputEvent.CMD_ALL_APPS ->
          success = behaviorScreenReader.performAction(ScreenReaderAction.GLOBAL_ALL_APPS);
      default -> {
        return false;
      }
    }
    handleCommandCompletion(success);
    // Always return true because we own these actions.
    return true;
  }

  /** Handles the commands related to TalkBack. */
  private boolean handleSandFlyCommands(BrailleInputEvent event) {
    boolean success = false;
    AccessibilityNodeInfoCompat node;
    switch (event.getCommand()) {
      case BrailleInputEvent.CMD_TOGGLE_SCREEN_SEARCH ->
          success = behaviorScreenReader.performAction(ScreenReaderAction.SCREEN_SEARCH);
      case BrailleInputEvent.CMD_EDIT_CUSTOM_LABEL -> {
        node = behaviorFocus.getAccessibilityFocusNode(false);
        if (node != null && behaviorNodeText.supportsLabel(node)) {
          CharSequence viewLabel = behaviorNodeText.getCustomLabelText(node);
          // If no custom label, only have "add" option. If there is already a
          // label we have the "edit" and "remove" options.
          return behaviorNodeText.showLabelDialog(
              TextUtils.isEmpty(viewLabel)
                  ? CustomLabelAction.ADD_LABEL
                  : CustomLabelAction.EDIT_LABEL,
              node);
        }
      }
      case BrailleInputEvent.CMD_OPEN_SANDFLY_MENU ->
          success = behaviorScreenReader.performAction(ScreenReaderAction.OPEN_SANDFLY_MENU);
      case BrailleInputEvent.CMD_PLAY_PAUSE_MEDIA ->
          success = behaviorScreenReader.performAction(ScreenReaderAction.PLAY_PAUSE_MEDIA);
      default -> {
        return false;
      }
    }
    handleCommandCompletion(success);
    // Always return true because we own these actions.
    return true;
  }

  /** Handles the commands not restricted in any situation. */
  private boolean handleGeneralCommands(BrailleInputEvent event) {
    boolean success;
    switch (event.getCommand()) {
      case BrailleInputEvent.CMD_LONG_PRESS_CURRENT,
          BrailleInputEvent.CMD_LONG_PRESS_ROUTE_CURRENT -> {
        AccessibilityNodeInfoCompat node = defaultConsumer.brailleFocusNode();
        success =
            node != null
                ? behaviorScreenReader.performAction(ScreenReaderAction.LONG_CLICK_NODE, node)
                : behaviorScreenReader.performAction(ScreenReaderAction.LONG_CLICK_CURRENT);
      }
      case BrailleInputEvent.CMD_LONG_PRESS_ROUTE -> {
        AccessibilityNodeInfoCompat node =
            cellsContentConsumer.getAccessibilityNode(event.getArgument());
        if (node == null) {
          success = behaviorScreenReader.performAction(ScreenReaderAction.LONG_CLICK_CURRENT);
          break;
        }
        success = behaviorScreenReader.performAction(ScreenReaderAction.LONG_CLICK_NODE, node);
      }
      case BrailleInputEvent.CMD_NEXT_INPUT_METHOD ->
          success = behaviorIme.switchToNextInputMethod();
      case CMD_TOGGLE_BRAILLE_GRADE -> {
        behaviorDisplayer.toggleBrailleContractedMode();
        success = true;
      }
      case BrailleInputEvent.CMD_SHOW_POPUP_MESSAGE_HISTORY -> {
        if (!FeatureFlagReader.usePopupMessage(context)) {
          return false;
        }
        popUpHistory.showHistory();
        success = true;
      }
      default -> {
        return false;
      }
    }
    handleCommandCompletion(success);
    // Always return true because we own these actions.
    return true;
  }

  /** Handles the commands related to captions. */
  private boolean handleCaptionCommands(BrailleInputEvent event) {
    if (!FeatureFlagReader.useShowCaptions(context)) {
      return false;
    }
    boolean result = false;
    switch (event.getCommand()) {
      case BrailleInputEvent.CMD_CAPTION_ENTER_OR_EXIT ->
          BrailleUserPreferences.writeCaptionEnabled(
              context, !BrailleUserPreferences.readCaptionEnabled(context));
      case BrailleInputEvent.CMD_NAV_BOTTOM -> {
        // If captions are not enabled or not displaying, the event will be passed to the consumer
        // for processing.
        if (!cellsContentConsumer.isCaptionShowing()) {
          BrailleDisplayLog.v(TAG, "Not showing caption.");
          return false;
        }
        result = cellsContentConsumer.showLatestCaption();
      }
      default -> {
        return false;
      }
    }
    if (!result) {
      feedbackManager.emitFeedback(FeedbackManager.Type.COMMAND_FAILED);
    }
    // Always return true because we own these actions.
    return true;
  }

  private boolean handleTimedMessage(BrailleInputEvent event) {
    if (handleCaptionCommands(event)) {
      return true;
    }
    if (cellsContentConsumer.isTimedMessageDisplaying()) {
      if (dismissTimedMessage()) {
        // Need to dismiss queued message. No action is taken on this event.
        return true;
      } else {
        // Skip route key because they should do nothing about taking action on the timed message.
        return event.getCommand() == BrailleInputEvent.CMD_ROUTE;
      }
    }
    return false;
  }

  /** Dismisses the timed message and returns whether another one is queued behind it. */
  private boolean dismissTimedMessage() {
    if (!cellsContentConsumer.isTimedMessageDisplaying()) {
      return false;
    }
    cellsContentConsumer.dismissTimedMessage();
    return cellsContentConsumer.isTimedMessageDisplaying();
  }

  private boolean handleOtherCommands(BrailleInputEvent event) {
    updateConsumer(/* event= */ null);
    if (currentConsumer == editorConsumer
        && EditorConsumer.switchesLanguage(context, event.getCommand())) {
      return defaultConsumer.onMappedInputEvent(event);
    }
    return currentConsumer.onMappedInputEvent(event);
  }

  private void handleCommandCompletion(boolean success) {
    if (success) {
      if (behaviorIme.isBrailleKeyboardActivated()) {
        behaviorIme.commitHoldings();
      }
    } else {
      feedbackManager.emitFeedback(FeedbackManager.Type.COMMAND_FAILED);
    }
  }

  /** Returns whether learning mode is enabled. */
  private boolean shouldOverrideCommandForLearningMode() {
    return FeatureFlagReader.enableBrailleDisplayLearnMode(context) && learningModeActive;
  }

  /**
   * Changes command behavior for learning mode. Supported command will announce the description
   * defined in {@link BrailleKeyBindingUtils}. Returns false if command is not a supported command.
   *
   * @param command Maps to the keyboard commands defined in {@link BrailleInputEvent}.
   */
  private boolean handleLearningModeOverrides(int command) {
    SupportedCommand supportedCommand =
        SupportedCommand.getAvailableSupportedCommands(context).stream()
            .filter(c -> c.getCommand() == command)
            .findFirst()
            .orElse(null);
    if (supportedCommand == null) {
      return false;
    }
    String commandDescription = supportedCommand.getCommandDescription(context.getResources());
    BrailleCommonSandFlySpeaker.getInstance().speak(commandDescription, AnnounceType.INTERRUPT);
    behaviorDisplayer.displayTimedMessage(commandDescription);
    return true;
  }

  /**
   * Announces learning mode intro or outro message if active state has changed.
   *
   * @param previouslyActive Whether learning mode was active before the current event.
   * @param currentlyActive Whether learning mode is active after the current event.
   */
  private void maybeAnnounceLearningModeState(boolean previouslyActive, boolean currentlyActive) {
    if (previouslyActive == currentlyActive) {
      return;
    }
    if (!behaviorDisplayer.isBrailleDisplayConnected()) {
      return;
    }
    if (currentlyActive) {
      BrailleCommonSandFlySpeaker.getInstance()
          .speak(context.getString(R.string.bd_learning_mode_instructions), AnnounceType.INTERRUPT);
      return;
    }
    BrailleCommonSandFlySpeaker.getInstance()
        .speak(context.getString(R.string.bd_learning_mode_outro_message), AnnounceType.INTERRUPT);
  }
}
