/*
 * Copyright (C) 2022 Google Inc.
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
package io.github.aaron_gh.sandfly.screenreader.keyboard;

import static io.github.aaron_gh.sandfly.screenreader.Feedback.ContinuousRead.Action.START_AT_CURSOR;
import static io.github.aaron_gh.sandfly.screenreader.Feedback.ContinuousRead.Action.START_AT_TOP;
import static io.github.aaron_gh.sandfly.screenreader.Feedback.DimScreen.Action.BRIGHTEN;
import static io.github.aaron_gh.sandfly.screenreader.Feedback.DimScreen.Action.DIM;
import static io.github.aaron_gh.sandfly.screenreader.Feedback.Focus.Action.CLICK_CURRENT;
import static io.github.aaron_gh.sandfly.screenreader.Feedback.Focus.Action.DOUBLE_CLICK_CURRENT;
import static io.github.aaron_gh.sandfly.screenreader.Feedback.Focus.Action.LONG_CLICK_CURRENT;
import static io.github.aaron_gh.sandfly.screenreader.Feedback.Focus.Action.READ_NODE_LINK_URL;
import static io.github.aaron_gh.sandfly.screenreader.Feedback.FocusDirection.Action.NEXT_GRANULARITY;
import static io.github.aaron_gh.sandfly.screenreader.Feedback.FocusDirection.Action.PREVIOUS_GRANULARITY;
import static io.github.aaron_gh.sandfly.screenreader.Feedback.FocusDirection.Action.SCROLL_DOWN;
import static io.github.aaron_gh.sandfly.screenreader.Feedback.FocusDirection.Action.SCROLL_LEFT;
import static io.github.aaron_gh.sandfly.screenreader.Feedback.FocusDirection.Action.SCROLL_RIGHT;
import static io.github.aaron_gh.sandfly.screenreader.Feedback.FocusDirection.Action.SCROLL_UP;
import static io.github.aaron_gh.sandfly.utils.Performance.EVENT_ID_UNTRACKED;
import static io.github.aaron_gh.sandfly.screenreader.Feedback.Keyboard.Action.SHOW_KEYBOARD_SHORTCUTS_DIALOG;
import static io.github.aaron_gh.sandfly.screenreader.Feedback.Speech.Action.COPY_LAST;
import static io.github.aaron_gh.sandfly.screenreader.Feedback.Speech.Action.REPEAT_LAST;
import static io.github.aaron_gh.sandfly.screenreader.Feedback.Speech.Action.TOGGLE_VOICE_FEEDBACK;
import static io.github.aaron_gh.sandfly.screenreader.Feedback.UniversalSearch.Action.SHOW_CONTROL_LIST;
import static io.github.aaron_gh.sandfly.screenreader.Feedback.UniversalSearch.Action.SHOW_HEADING_LIST;
import static io.github.aaron_gh.sandfly.screenreader.Feedback.UniversalSearch.Action.SHOW_LANDMARK_LIST;
import static io.github.aaron_gh.sandfly.screenreader.Feedback.UniversalSearch.Action.SHOW_LINK_LIST;
import static io.github.aaron_gh.sandfly.screenreader.Feedback.UniversalSearch.Action.SHOW_TABLE_LIST;
import static io.github.aaron_gh.sandfly.screenreader.Feedback.UniversalSearch.Action.TOGGLE_SEARCH;
import static io.github.aaron_gh.sandfly.screenreader.Feedback.VoiceRecognition.Action.START_LISTENING_IF_SCREEN_NOT_LOCKED;
import static io.github.aaron_gh.sandfly.screenreader.actor.SandFlyUIActor.Type.SELECTOR_ITEM_ACTION_OVERLAY;
import static io.github.aaron_gh.sandfly.screenreader.contextmenu.ListMenuManager.MenuId.CONTEXT;
import static io.github.aaron_gh.sandfly.screenreader.contextmenu.ListMenuManager.MenuId.CUSTOM_ACTION;
import static io.github.aaron_gh.sandfly.screenreader.contextmenu.ListMenuManager.MenuId.LANGUAGE;
import static io.github.aaron_gh.sandfly.screenreader.contextmenu.ListMenuManager.MenuId.SPLIT_SCREEN;
import static io.github.aaron_gh.sandfly.screenreader.contextmenu.ListMenuManager.MenuId.VOICE_PROFILE;
import static io.github.aaron_gh.sandfly.screenreader.selector.SelectorController.Setting.ACTIONS;
import static io.github.aaron_gh.sandfly.utils.input.CursorGranularity.CHARACTER;
import static io.github.aaron_gh.sandfly.utils.input.CursorGranularity.DEFAULT;
import static io.github.aaron_gh.sandfly.utils.input.CursorGranularity.LINE;
import static io.github.aaron_gh.sandfly.utils.input.CursorGranularity.PARAGRAPH;
import static io.github.aaron_gh.sandfly.utils.input.CursorGranularity.WORD;
import static io.github.aaron_gh.sandfly.utils.monitor.InputModeTracker.INPUT_MODE_KEYBOARD;
import static io.github.aaron_gh.sandfly.utils.preference.PreferencesActivity.FRAGMENT_NAME;
import static io.github.aaron_gh.sandfly.utils.traversal.TraversalStrategy.SEARCH_FOCUS_BACKWARD;
import static io.github.aaron_gh.sandfly.utils.traversal.TraversalStrategy.SEARCH_FOCUS_DOWN;
import static io.github.aaron_gh.sandfly.utils.traversal.TraversalStrategy.SEARCH_FOCUS_FORWARD;
import static io.github.aaron_gh.sandfly.utils.traversal.TraversalStrategy.SEARCH_FOCUS_UP;

import android.accessibilityservice.AccessibilityService;
import android.content.Intent;
import android.content.SharedPreferences;
import android.text.TextUtils;
import android.util.Patterns;
import android.view.accessibility.AccessibilityEvent;
import androidx.annotation.Nullable;
import androidx.annotation.VisibleForTesting;
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat;
import io.github.aaron_gh.sandfly.screenreader.preference.SandFlyPreferencesActivity;
import io.github.aaron_gh.sandfly.screenreader.preference.SettingsScreenLauncher;
import io.github.aaron_gh.sandfly.screenreader.ActorState;
import io.github.aaron_gh.sandfly.screenreader.Feedback;
import io.github.aaron_gh.sandfly.screenreader.Feedback.FocusDirection;
import io.github.aaron_gh.sandfly.screenreader.report.ReportsFragment;
import io.github.aaron_gh.sandfly.screenreader.report.WindowNotes;
import io.github.aaron_gh.sandfly.screenreader.Pipeline;
import io.github.aaron_gh.sandfly.screenreader.R;
import io.github.aaron_gh.sandfly.screenreader.SandFlyService;
import io.github.aaron_gh.sandfly.screenreader.actor.DirectionNavigationActor;
import io.github.aaron_gh.sandfly.screenreader.actor.FullScreenReadActor;
import io.github.aaron_gh.sandfly.screenreader.actor.SpeechRateAndPitchActor;
import io.github.aaron_gh.sandfly.screenreader.actor.SystemActionPerformer;
import io.github.aaron_gh.sandfly.screenreader.analytics.SandFlyAnalytics;
import io.github.aaron_gh.sandfly.screenreader.compositor.CollectionStateFeedbackUtils;
import io.github.aaron_gh.sandfly.screenreader.contextmenu.ListMenuManager;
import io.github.aaron_gh.sandfly.screenreader.eventprocessor.ProcessorPhoneticLetters;
import io.github.aaron_gh.sandfly.screenreader.flags.FeatureFlagReader;
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.AccessibilityFocusMonitor;
import io.github.aaron_gh.sandfly.screenreader.gesture.PullToRefresh;
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.NavigationTarget;
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.NavigationTarget.TargetType;
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.interpreter.ScreenStateMonitor;
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.record.FocusActionInfo;
import io.github.aaron_gh.sandfly.screenreader.review.ObjectNavigation;
import io.github.aaron_gh.sandfly.screenreader.review.ScreenReview;
import io.github.aaron_gh.sandfly.screenreader.gesture.GestureShortcutMapping;
import io.github.aaron_gh.sandfly.screenreader.monitor.BatteryMonitor;
import io.github.aaron_gh.sandfly.screenreader.preference.base.SandFlyKeyboardShortcutPreferenceFragment;
import io.github.aaron_gh.sandfly.screenreader.selector.SelectorController;
import io.github.aaron_gh.sandfly.screenreader.selector.SelectorController.AnnounceType;
import io.github.aaron_gh.sandfly.screenreader.tutorial.TutorialActivity;
import io.github.aaron_gh.sandfly.screenreader.tutorial.TutorialLessons;
import io.github.aaron_gh.sandfly.screenreader.utils.DateTimeUtils;
import io.github.aaron_gh.sandfly.screenreader.utils.GeminiCommandUtils;
import io.github.aaron_gh.sandfly.screenreader.utils.VerbosityPreferences;
import io.github.aaron_gh.sandfly.utils.AccessibilityNodeInfoUtils;
import io.github.aaron_gh.sandfly.utils.Performance;
import io.github.aaron_gh.sandfly.utils.Performance.EventId;
import io.github.aaron_gh.sandfly.utils.SettingsUtils;
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils;
import io.github.aaron_gh.sandfly.utils.SpannableUtils.SpannableWithOffset;
import io.github.aaron_gh.sandfly.utils.WebInterfaceUtils;
import io.github.aaron_gh.sandfly.utils.input.CursorGranularity;
import io.github.aaron_gh.sandfly.utils.monitor.CollectionState;
import io.github.aaron_gh.sandfly.utils.output.FeedbackItem;
import io.github.aaron_gh.sandfly.utils.output.SpeechController;
import io.github.aaron_gh.sandfly.utils.output.SpeechController.SpeakOptions;
import io.github.aaron_gh.sandfly.utils.output.TextFormattingUtils;
import io.github.aaron_gh.sandfly.utils.traversal.SpannableTraversalUtils;
import io.github.aaron_gh.sandfly.utils.traversal.TraversalStrategy;
import io.github.aaron_gh.sandfly.utils.traversal.TraversalStrategy.SearchDirection;
import io.github.aaron_gh.sandfly.libraries.utils.log.LogUtils;
import com.google.errorprone.annotations.CanIgnoreReturnValue;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;

/**
 * Feedback-mapper for keyboard shortcuts to actions. This class reacts to navigation actions,
 * global actions, and either traverses with intra-node granularity or changes accessibility focus.
 */
public class KeyComboMapper {
  private static final String TAG = "KeyComboMapper";

  private final Pipeline.FeedbackReturner pipeline;
  private final ActorState actorState;
  private final SelectorController selectorController;
  private final SpeechRateAndPitchActor speechRateAndPitchActor;
  private final ListMenuManager menuManager;
  private final FullScreenReadActor fullScreenReadActor;
  private final DirectionNavigationActor.StateReader stateReader;
  private final BatteryMonitor batteryMonitor;
  private final ScreenStateMonitor.State screenState;
  private final AccessibilityFocusMonitor accessibilityFocusMonitor;
  private final ProcessorPhoneticLetters processorPhoneticLetters;
  private final CollectionState collectionState;
  private final AccessibilityService accessibilityService;
  private final GestureShortcutMapping gestureShortcutMapping;
  private final PullToRefresh pullToRefresh;
  private final ScreenReview screenReview;
  private final ObjectNavigation objectNavigation;

  public KeyComboMapper(
      AccessibilityService accessibilityService,
      Pipeline.FeedbackReturner pipeline,
      ActorState actorState,
      SelectorController selectorController,
      SpeechRateAndPitchActor speechRateAndPitchActor,
      ListMenuManager menuManager,
      FullScreenReadActor fullScreenReadActor,
      DirectionNavigationActor.StateReader stateReader,
      BatteryMonitor batteryMonitor,
      ScreenStateMonitor.State screenState,
      AccessibilityFocusMonitor accessibilityFocusMonitor,
      ProcessorPhoneticLetters processorPhoneticLetters,
      CollectionState collectionState,
      GestureShortcutMapping gestureShortcutMapping) {
    this.pipeline = pipeline;
    this.actorState = actorState;
    this.selectorController = selectorController;
    this.speechRateAndPitchActor = speechRateAndPitchActor;
    this.menuManager = menuManager;
    this.fullScreenReadActor = fullScreenReadActor;
    this.stateReader = stateReader;
    this.batteryMonitor = batteryMonitor;
    this.screenState = screenState;
    this.accessibilityFocusMonitor = accessibilityFocusMonitor;
    pullToRefresh = new PullToRefresh(accessibilityService, pipeline, accessibilityFocusMonitor);
    this.processorPhoneticLetters = processorPhoneticLetters;
    this.collectionState = collectionState;
    this.accessibilityService = accessibilityService;
    this.gestureShortcutMapping = gestureShortcutMapping;
    screenReview = new ScreenReview(accessibilityService, pipeline, accessibilityFocusMonitor);
    objectNavigation =
        new ObjectNavigation(
            accessibilityService,
            pipeline,
            accessibilityFocusMonitor,
            actorState == null ? null : actorState.getFocusHistory());
  }

  @Nullable AccessibilityNodeInfoCompat webInputFocus() {
    return objectNavigation.webInputFocus();
  }

  void onAccessibilityEvent(AccessibilityEvent event) {
    objectNavigation.onAccessibilityEvent(event);
  }

  void focusWebFieldForActivation() {
    objectNavigation.focusWebFieldForActivation();
  }

  /** Returns the screen review, whose review cursor can take arrow keys. */
  ScreenReview getScreenReview() {
    return screenReview;
  }

  /**
   * Performs the KeyCombo action by given {@code actionId}.
   *
   * @param action the keyboard shortcut generating from key combos.
   */
  @CanIgnoreReturnValue
  boolean performKeyComboAction(SandFlyPhysicalKeyboardShortcut action, EventId eventId) {
    boolean result = true;
    if (objectNavigation.perform(action, eventId)) {
      return true;
    }
    // Clicks go where the review cursor is while it's on, as a computer's clicks go to the mouse.
    if (screenReview.isCursorOn()) {
      if (action == SandFlyPhysicalKeyboardShortcut.PERFORM_CLICK) {
        action = SandFlyPhysicalKeyboardShortcut.REVIEW_CLICK;
      } else if (action == SandFlyPhysicalKeyboardShortcut.PERFORM_LONG_CLICK) {
        action = SandFlyPhysicalKeyboardShortcut.REVIEW_LONG_CLICK;
      }
    }
    if (screenReview.perform(action)) {
      return true;
    }
    switch (action) {
      case NAVIGATE_NEXT ->
          // Direction navigation actions.
          result = pipeline.returnFeedback(eventId, createFocusDirectionBuilder(true));
      case NAVIGATE_PREVIOUS ->
          result = pipeline.returnFeedback(eventId, createFocusDirectionBuilder(false));
      case NAVIGATE_NEXT_DEFAULT ->
          result =
              pipeline.returnFeedback(
                  eventId,
                  Feedback.focusDirection(SEARCH_FOCUS_FORWARD)
                      .setGranularity(DEFAULT)
                      .setInputMode(INPUT_MODE_KEYBOARD)
                      .setDefaultToInputFocus(true)
                      .setScroll(true)
                      .setWrap(true));
      case NAVIGATE_PREVIOUS_DEFAULT ->
          result =
              pipeline.returnFeedback(
                  eventId,
                  Feedback.focusDirection(SEARCH_FOCUS_BACKWARD)
                      .setGranularity(DEFAULT)
                      .setInputMode(INPUT_MODE_KEYBOARD)
                      .setDefaultToInputFocus(true)
                      .setScroll(true)
                      .setWrap(true));
      case NAVIGATE_ABOVE ->
          result =
              pipeline.returnFeedback(
                  eventId,
                  Feedback.focusDirection(SEARCH_FOCUS_UP)
                      .setInputMode(INPUT_MODE_KEYBOARD)
                      .setWrap(true)
                      .setScroll(true)
                      .setDefaultToInputFocus(true));
      case NAVIGATE_BELOW ->
          result =
              pipeline.returnFeedback(
                  eventId,
                  Feedback.focusDirection(SEARCH_FOCUS_DOWN)
                      .setInputMode(INPUT_MODE_KEYBOARD)
                      .setWrap(true)
                      .setScroll(true)
                      .setDefaultToInputFocus(true));
      case NAVIGATE_FIRST ->
          result = pipeline.returnFeedback(eventId, Feedback.focusTop(INPUT_MODE_KEYBOARD));
      case NAVIGATE_LAST ->
          result = pipeline.returnFeedback(eventId, Feedback.focusBottom(INPUT_MODE_KEYBOARD));
      case NAVIGATE_NEXT_CONTAINER ->
          result = pipeline.returnFeedback(eventId, Feedback.nextContainer(INPUT_MODE_KEYBOARD));
      case NAVIGATE_PREVIOUS_CONTAINER ->
          result = pipeline.returnFeedback(eventId, Feedback.prevContainer(INPUT_MODE_KEYBOARD));
      // Tap
      case PERFORM_CLICK -> {
        if (selectorController.activateDoubleTapSetting()) {
          break;
        }
        if (SelectorController.getCurrentSetting(accessibilityService).equals(ACTIONS)) {
          selectorController.activateCurrentAction(eventId);
          break;
        }
        result = pipeline.returnFeedback(eventId, Feedback.focus(CLICK_CURRENT));
      }
      case PERFORM_DOUBLE_CLICK ->
          result = pipeline.returnFeedback(eventId, Feedback.focus(DOUBLE_CLICK_CURRENT));
      case PERFORM_LONG_CLICK ->
          result = pipeline.returnFeedback(eventId, Feedback.focus(LONG_CLICK_CURRENT));
      // Micro Granularity
      case NAVIGATE_NEXT_WINDOW ->
          result =
              pipeline.returnFeedback(
                  eventId, Feedback.nextWindow(INPUT_MODE_KEYBOARD).setDefaultToInputFocus(true));
      case NAVIGATE_PREVIOUS_WINDOW ->
          result =
              pipeline.returnFeedback(
                  eventId,
                  Feedback.previousWindow(INPUT_MODE_KEYBOARD).setDefaultToInputFocus(true));
      case NAVIGATE_NEXT_WORD ->
          result =
              pipeline.returnFeedback(
                  eventId,
                  Feedback.focusDirection(SEARCH_FOCUS_FORWARD)
                      .setInputMode(INPUT_MODE_KEYBOARD)
                      .setGranularity(WORD));
      case NAVIGATE_PREVIOUS_WORD ->
          result =
              pipeline.returnFeedback(
                  eventId,
                  Feedback.focusDirection(SEARCH_FOCUS_BACKWARD)
                      .setInputMode(INPUT_MODE_KEYBOARD)
                      .setGranularity(WORD));
      case NAVIGATE_NEXT_CHARACTER ->
          result =
              pipeline.returnFeedback(
                  eventId,
                  Feedback.focusDirection(SEARCH_FOCUS_FORWARD)
                      .setInputMode(INPUT_MODE_KEYBOARD)
                      .setGranularity(CHARACTER));
      case NAVIGATE_PREVIOUS_CHARACTER ->
          result =
              pipeline.returnFeedback(
                  eventId,
                  Feedback.focusDirection(SEARCH_FOCUS_BACKWARD)
                      .setInputMode(INPUT_MODE_KEYBOARD)
                      .setGranularity(CHARACTER));
      case NAVIGATE_NEXT_LINE ->
          result =
              pipeline.returnFeedback(
                  eventId,
                  Feedback.focusDirection(SEARCH_FOCUS_FORWARD)
                      .setInputMode(INPUT_MODE_KEYBOARD)
                      .setGranularity(LINE)
                      .setSkipEdgeCheck(true));
      case NAVIGATE_PREVIOUS_LINE ->
          result =
              pipeline.returnFeedback(
                  eventId,
                  Feedback.focusDirection(SEARCH_FOCUS_BACKWARD)
                      .setInputMode(INPUT_MODE_KEYBOARD)
                      .setGranularity(LINE)
                      .setSkipEdgeCheck(true));
      case NAVIGATE_NEXT_PARAGRAPH, NAVIGATE_NEXT_PARAGRAPH_EXTRA ->
          result =
              pipeline.returnFeedback(
                  eventId,
                  Feedback.focusDirection(SEARCH_FOCUS_FORWARD)
                      .setInputMode(INPUT_MODE_KEYBOARD)
                      .setGranularity(PARAGRAPH));
      case NAVIGATE_PREVIOUS_PARAGRAPH, NAVIGATE_PREVIOUS_PARAGRAPH_EXTRA ->
          result =
              pipeline.returnFeedback(
                  eventId,
                  Feedback.focusDirection(SEARCH_FOCUS_BACKWARD)
                      .setInputMode(INPUT_MODE_KEYBOARD)
                      .setGranularity(PARAGRAPH));
      // Native or Web navigation actions.
      case NAVIGATE_NEXT_HEADING ->
          result =
              performNativeOrWebNavigationKeyCombo(
                  CursorGranularity.HEADING,
                  NavigationTarget.TARGET_HEADING,
                  /* forward= */ true,
                  eventId);
      case NAVIGATE_PREVIOUS_HEADING ->
          result =
              performNativeOrWebNavigationKeyCombo(
                  CursorGranularity.HEADING,
                  NavigationTarget.TARGET_HEADING,
                  /* forward= */ false,
                  eventId);
      case NAVIGATE_NEXT_LINK, NAVIGATE_NEXT_LINK_EXTRA ->
          result =
              performNativeOrWebNavigationKeyCombo(
                  CursorGranularity.LINK,
                  NavigationTarget.TARGET_LINK,
                  /* forward= */ true,
                  eventId);
      case NAVIGATE_PREVIOUS_LINK, NAVIGATE_PREVIOUS_LINK_EXTRA ->
          result =
              performNativeOrWebNavigationKeyCombo(
                  CursorGranularity.LINK,
                  NavigationTarget.TARGET_LINK,
                  /* forward= */ false,
                  eventId);
      case NAVIGATE_NEXT_CONTROL ->
          result =
              performNativeOrWebNavigationKeyCombo(
                  CursorGranularity.CONTROL,
                  NavigationTarget.TARGET_CONTROL,
                  /* forward= */ true,
                  eventId);
      case NAVIGATE_PREVIOUS_CONTROL ->
          result =
              performNativeOrWebNavigationKeyCombo(
                  CursorGranularity.CONTROL,
                  NavigationTarget.TARGET_CONTROL,
                  /* forward= */ false,
                  eventId);
      // Web navigation actions.
      case NAVIGATE_NEXT_BUTTON ->
          result =
              performWebNavigationKeyCombo(
                  NavigationTarget.TARGET_HTML_ELEMENT_BUTTON, /* forward= */ true, eventId);
      case NAVIGATE_PREVIOUS_BUTTON ->
          result =
              performWebNavigationKeyCombo(
                  NavigationTarget.TARGET_HTML_ELEMENT_BUTTON, /* forward= */ false, eventId);
      case NAVIGATE_NEXT_CHECKBOX ->
          result =
              performWebNavigationKeyCombo(
                  NavigationTarget.TARGET_HTML_ELEMENT_CHECKBOX, /* forward= */ true, eventId);
      case NAVIGATE_PREVIOUS_CHECKBOX ->
          result =
              performWebNavigationKeyCombo(
                  NavigationTarget.TARGET_HTML_ELEMENT_CHECKBOX, /* forward= */ false, eventId);
      case NAVIGATE_NEXT_ARIA_LANDMARK ->
          result =
              performWebNavigationKeyCombo(
                  NavigationTarget.TARGET_HTML_ELEMENT_ARIA_LANDMARK, /* forward= */ true, eventId);
      case NAVIGATE_PREVIOUS_ARIA_LANDMARK ->
          result =
              performWebNavigationKeyCombo(
                  NavigationTarget.TARGET_HTML_ELEMENT_ARIA_LANDMARK,
                  /* forward= */ false,
                  eventId);
      case NAVIGATE_NEXT_EDIT_FIELD ->
          result =
              performWebNavigationKeyCombo(
                  NavigationTarget.TARGET_HTML_ELEMENT_EDIT_FIELD, /* forward= */ true, eventId);
      case NAVIGATE_PREVIOUS_EDIT_FIELD ->
          result =
              performWebNavigationKeyCombo(
                  NavigationTarget.TARGET_HTML_ELEMENT_EDIT_FIELD, /* forward= */ false, eventId);
      case NAVIGATE_NEXT_FOCUSABLE_ITEM ->
          result =
              performWebNavigationKeyCombo(
                  NavigationTarget.TARGET_HTML_ELEMENT_FOCUSABLE_ITEM,
                  /* forward= */ true,
                  eventId);
      case NAVIGATE_PREVIOUS_FOCUSABLE_ITEM ->
          result =
              performWebNavigationKeyCombo(
                  NavigationTarget.TARGET_HTML_ELEMENT_FOCUSABLE_ITEM,
                  /* forward= */ false,
                  eventId);
      case NAVIGATE_NEXT_HEADING_1 ->
          result =
              performWebNavigationKeyCombo(
                  NavigationTarget.TARGET_HTML_ELEMENT_HEADING_1, /* forward= */ true, eventId);
      case NAVIGATE_PREVIOUS_HEADING_1 ->
          result =
              performWebNavigationKeyCombo(
                  NavigationTarget.TARGET_HTML_ELEMENT_HEADING_1, /* forward= */ false, eventId);
      case NAVIGATE_NEXT_HEADING_2 ->
          result =
              performWebNavigationKeyCombo(
                  NavigationTarget.TARGET_HTML_ELEMENT_HEADING_2, /* forward= */ true, eventId);
      case NAVIGATE_PREVIOUS_HEADING_2 ->
          result =
              performWebNavigationKeyCombo(
                  NavigationTarget.TARGET_HTML_ELEMENT_HEADING_2, /* forward= */ false, eventId);
      case NAVIGATE_NEXT_HEADING_3 ->
          result =
              performWebNavigationKeyCombo(
                  NavigationTarget.TARGET_HTML_ELEMENT_HEADING_3, /* forward= */ true, eventId);
      case NAVIGATE_PREVIOUS_HEADING_3 ->
          result =
              performWebNavigationKeyCombo(
                  NavigationTarget.TARGET_HTML_ELEMENT_HEADING_3, /* forward= */ false, eventId);
      case NAVIGATE_NEXT_HEADING_4 ->
          result =
              performWebNavigationKeyCombo(
                  NavigationTarget.TARGET_HTML_ELEMENT_HEADING_4, /* forward= */ true, eventId);
      case NAVIGATE_PREVIOUS_HEADING_4 ->
          result =
              performWebNavigationKeyCombo(
                  NavigationTarget.TARGET_HTML_ELEMENT_HEADING_4, /* forward= */ false, eventId);
      case NAVIGATE_NEXT_HEADING_5 ->
          result =
              performWebNavigationKeyCombo(
                  NavigationTarget.TARGET_HTML_ELEMENT_HEADING_5, /* forward= */ true, eventId);
      case NAVIGATE_PREVIOUS_HEADING_5 ->
          result =
              performWebNavigationKeyCombo(
                  NavigationTarget.TARGET_HTML_ELEMENT_HEADING_5, /* forward= */ false, eventId);
      case NAVIGATE_NEXT_HEADING_6 ->
          result =
              performWebNavigationKeyCombo(
                  NavigationTarget.TARGET_HTML_ELEMENT_HEADING_6, /* forward= */ true, eventId);
      case NAVIGATE_PREVIOUS_HEADING_6 ->
          result =
              performWebNavigationKeyCombo(
                  NavigationTarget.TARGET_HTML_ELEMENT_HEADING_6, /* forward= */ false, eventId);
      case NAVIGATE_NEXT_GRAPHIC ->
          result =
              performWebNavigationKeyCombo(
                  NavigationTarget.TARGET_HTML_ELEMENT_GRAPHIC, /* forward= */ true, eventId);
      case NAVIGATE_PREVIOUS_GRAPHIC ->
          result =
              performWebNavigationKeyCombo(
                  NavigationTarget.TARGET_HTML_ELEMENT_GRAPHIC, /* forward= */ false, eventId);
      case NAVIGATE_NEXT_LIST_ITEM ->
          result =
              performWebNavigationKeyCombo(
                  NavigationTarget.TARGET_HTML_ELEMENT_LIST_ITEM, /* forward= */ true, eventId);
      case NAVIGATE_PREVIOUS_LIST_ITEM ->
          result =
              performWebNavigationKeyCombo(
                  NavigationTarget.TARGET_HTML_ELEMENT_LIST_ITEM, /* forward= */ false, eventId);
      case NAVIGATE_NEXT_LIST ->
          result =
              performWebNavigationKeyCombo(
                  NavigationTarget.TARGET_HTML_ELEMENT_LIST, /* forward= */ true, eventId);
      case NAVIGATE_PREVIOUS_LIST ->
          result =
              performWebNavigationKeyCombo(
                  NavigationTarget.TARGET_HTML_ELEMENT_LIST, /* forward= */ false, eventId);
      case NAVIGATE_NEXT_TABLE ->
          result =
              performWebNavigationKeyCombo(
                  NavigationTarget.TARGET_HTML_ELEMENT_TABLE, /* forward= */ true, eventId);
      case NAVIGATE_PREVIOUS_TABLE ->
          result =
              performWebNavigationKeyCombo(
                  NavigationTarget.TARGET_HTML_ELEMENT_TABLE, /* forward= */ false, eventId);
      case NAVIGATE_NEXT_COMBOBOX ->
          result =
              performWebNavigationKeyCombo(
                  NavigationTarget.TARGET_HTML_ELEMENT_COMBOBOX, /* forward= */ true, eventId);
      case NAVIGATE_PREVIOUS_COMBOBOX ->
          result =
              performWebNavigationKeyCombo(
                  NavigationTarget.TARGET_HTML_ELEMENT_COMBOBOX, /* forward= */ false, eventId);
      case NAVIGATE_NEXT_VISITED_LINK ->
          result =
              performWebNavigationKeyCombo(
                  NavigationTarget.TARGET_HTML_ELEMENT_VISITED_LINK, /* forward= */ true, eventId);
      case NAVIGATE_PREVIOUS_VISITED_LINK ->
          result =
              performWebNavigationKeyCombo(
                  NavigationTarget.TARGET_HTML_ELEMENT_VISITED_LINK, /* forward= */ false, eventId);
      case NAVIGATE_NEXT_UNVISITED_LINK ->
          result =
              performWebNavigationKeyCombo(
                  NavigationTarget.TARGET_HTML_ELEMENT_UNVISITED_LINK,
                  /* forward= */ true,
                  eventId);
      case NAVIGATE_PREVIOUS_UNVISITED_LINK ->
          result =
              performWebNavigationKeyCombo(
                  NavigationTarget.TARGET_HTML_ELEMENT_UNVISITED_LINK,
                  /* forward= */ false,
                  eventId);
      case NAVIGATE_NEXT_RADIO ->
          result =
              performWebNavigationKeyCombo(
                  NavigationTarget.TARGET_HTML_ELEMENT_RADIO, /* forward= */ true, eventId);
      case NAVIGATE_PREVIOUS_RADIO ->
          result =
              performWebNavigationKeyCombo(
                  NavigationTarget.TARGET_HTML_ELEMENT_RADIO, /* forward= */ false, eventId);
      // Table commands.
      case NAVIGATE_NEXT_ROW ->
          result =
              performNativeOrWebNavigationKeyCombo(
                  CursorGranularity.ROW, NavigationTarget.TARGET_ROW, /* forward= */ true, eventId);
      case NAVIGATE_PREVIOUS_ROW ->
          result =
              performNativeOrWebNavigationKeyCombo(
                  CursorGranularity.ROW,
                  NavigationTarget.TARGET_ROW,
                  /* forward= */ false,
                  eventId);
      case NAVIGATE_NEXT_COLUMN ->
          result =
              performNativeOrWebNavigationKeyCombo(
                  CursorGranularity.COLUMN,
                  NavigationTarget.TARGET_COLUMN,
                  /* forward= */ true,
                  eventId);
      case NAVIGATE_PREVIOUS_COLUMN ->
          result =
              performNativeOrWebNavigationKeyCombo(
                  CursorGranularity.COLUMN,
                  NavigationTarget.TARGET_COLUMN,
                  /* forward= */ false,
                  eventId);
      case NAVIGATE_NEXT_ROW_BOUNDS ->
          result =
              performWebNavigationKeyCombo(
                  NavigationTarget.TARGET_HTML_ELEMENT_ROW_BOUNDS, /* forward= */ true, eventId);
      case NAVIGATE_PREVIOUS_ROW_BOUNDS ->
          result =
              performWebNavigationKeyCombo(
                  NavigationTarget.TARGET_HTML_ELEMENT_ROW_BOUNDS, /* forward= */ false, eventId);
      case NAVIGATE_NEXT_COLUMN_BOUNDS ->
          result =
              performWebNavigationKeyCombo(
                  NavigationTarget.TARGET_HTML_ELEMENT_COLUMN_BOUNDS, /* forward= */ true, eventId);
      case NAVIGATE_PREVIOUS_COLUMN_BOUNDS ->
          result =
              performWebNavigationKeyCombo(
                  NavigationTarget.TARGET_HTML_ELEMENT_COLUMN_BOUNDS,
                  /* forward= */ false,
                  eventId);
      case NAVIGATE_NEXT_TABLE_BOUNDS ->
          result =
              performWebNavigationKeyCombo(
                  NavigationTarget.TARGET_HTML_ELEMENT_TABLE_BOUNDS, /* forward= */ true, eventId);
      case NAVIGATE_PREVIOUS_TABLE_BOUNDS ->
          result =
              performWebNavigationKeyCombo(
                  NavigationTarget.TARGET_HTML_ELEMENT_TABLE_BOUNDS, /* forward= */ false, eventId);
      // Global actions
      case BACK ->
          result =
              pipeline.returnFeedback(
                  eventId, Feedback.systemAction(AccessibilityService.GLOBAL_ACTION_BACK));
      case HOME ->
          result =
              pipeline.returnFeedback(
                  eventId, Feedback.systemAction(AccessibilityService.GLOBAL_ACTION_HOME));
      case NOTIFICATIONS ->
          result =
              pipeline.returnFeedback(
                  eventId, Feedback.systemAction(AccessibilityService.GLOBAL_ACTION_NOTIFICATIONS));
      case RECENT_APPS ->
          result =
              pipeline.returnFeedback(
                  eventId, Feedback.systemAction(AccessibilityService.GLOBAL_ACTION_RECENTS));
      case PLAY_PAUSE_MEDIA ->
          result =
              pipeline.returnFeedback(
                  eventId,
                  Feedback.systemAction(SystemActionPerformer.GLOBAL_ACTION_KEYCODE_HEADSETHOOK));
      // Other actions.
      case SEARCH_SCREEN_FOR_ITEM ->
          result = pipeline.returnFeedback(eventId, Feedback.universalSearch(TOGGLE_SEARCH));
      case SHOW_HEADING_LIST ->
          result = pipeline.returnFeedback(eventId, Feedback.universalSearch(SHOW_HEADING_LIST));
      case SHOW_LANDMARK_LIST ->
          result = pipeline.returnFeedback(eventId, Feedback.universalSearch(SHOW_LANDMARK_LIST));
      case SHOW_LINK_LIST ->
          result = pipeline.returnFeedback(eventId, Feedback.universalSearch(SHOW_LINK_LIST));
      case SHOW_CONTROL_LIST ->
          result = pipeline.returnFeedback(eventId, Feedback.universalSearch(SHOW_CONTROL_LIST));
      case SHOW_TABLE_LIST ->
          result = pipeline.returnFeedback(eventId, Feedback.universalSearch(SHOW_TABLE_LIST));
      case SELECT_NEXT_READING_MENU ->
          selectorController.selectPreviousOrNextSetting(eventId, AnnounceType.DESCRIPTION, true);
      case SELECT_PREVIOUS_READING_MENU ->
          selectorController.selectPreviousOrNextSetting(eventId, AnnounceType.DESCRIPTION, false);
      case ADJUST_READING_MENU_DOWN -> selectorController.adjustSelectedSetting(eventId, true);
      case ADJUST_READING_MENU_UP -> selectorController.adjustSelectedSetting(eventId, false);
      case SPEECH_RATE_INCREASE -> selectorController.changeSpeechRate(eventId, true);
      case SPEECH_RATE_DECREASE -> selectorController.changeSpeechRate(eventId, false);
      case SPEECH_VOLUME_INCREASE ->
          selectorController.changeAccessibilityVolume(eventId, /* decreaseVolume= */ false);
      case SPEECH_VOLUME_DECREASE ->
          selectorController.changeAccessibilityVolume(eventId, /* decreaseVolume= */ true);
      case SPEECH_PITCH_INCREASE -> changeSpeechPitch(eventId, /* isIncrease= */ true);
      case SPEECH_PITCH_DECREASE -> changeSpeechPitch(eventId, /* isIncrease= */ false);
      case NEXT_NAVIGATION_SETTING ->
          result = pipeline.returnFeedback(eventId, Feedback.focusDirection(NEXT_GRANULARITY));
      case PREVIOUS_NAVIGATION_SETTING ->
          result = pipeline.returnFeedback(eventId, Feedback.focusDirection(PREVIOUS_GRANULARITY));
      case READ_FROM_TOP ->
          result = pipeline.returnFeedback(eventId, Feedback.continuousRead(START_AT_TOP));
      case READ_FROM_CURSOR_ITEM ->
          result = pipeline.returnFeedback(eventId, Feedback.continuousRead(START_AT_CURSOR));
      case READ_CURRENT_URL -> result = readCurrentUrl(eventId);
      case READ_LINK_URL ->
          result = pipeline.returnFeedback(eventId, Feedback.focus(READ_NODE_LINK_URL));
      case SHOW_GLOBAL_CONTEXT_MENU -> result = menuManager.showMenu(CONTEXT, eventId);
      case SHOW_ACTIONS -> result = menuManager.showMenu(CUSTOM_ACTION, eventId);
      case SHOW_LANGUAGES_AVAILABLE -> result = menuManager.showMenu(LANGUAGE, eventId);
      case SHOW_SPLIT_SCREEN ->
          result = menuManager.showMenu(SPLIT_SCREEN, eventId, R.string.split_screen_not_active);
      case SHOW_VOICE_PROFILES ->
          result = menuManager.showMenu(VOICE_PROFILE, eventId, R.string.no_voice_profiles);
      case PREVIOUS_VOICE_PROFILE ->
          selectorController.changeVoiceProfile(eventId, /* isNext= */ false);
      case NEXT_VOICE_PROFILE -> selectorController.changeVoiceProfile(eventId, /* isNext= */ true);
      case REFRESH -> result = pullToRefresh.refresh(eventId);
      case TOGGLE_PASS_KEYS_TO_APP -> {
        KeyComboManager keyComboManager =
            SandFlyService.getInstance() == null
                ? null
                : SandFlyService.getInstance().getKeyComboManager();
        result = keyComboManager != null && keyComboManager.togglePassKeysToApp();
      }
      case TOGGLE_KEYBOARD_INPUT -> {
        KeyComboManager keyComboManager =
            SandFlyService.getInstance() == null
                ? null
                : SandFlyService.getInstance().getKeyComboManager();
        result = keyComboManager != null;
        if (keyComboManager != null) {
          keyComboManager.toggleKeyboardInput();
        }
      }
      case TOGGLE_KEY_PRACTICE -> {
        KeyComboManager keyComboManager =
            SandFlyService.getInstance() == null
                ? null
                : SandFlyService.getInstance().getKeyComboManager();
        result = keyComboManager != null;
        if (keyComboManager != null) {
          keyComboManager.toggleKeyPractice();
        }
      }
      case TOUCH_HOLD_FOCUS -> {
        KeyComboManager keyComboManager =
            SandFlyService.getInstance() == null
                ? null
                : SandFlyService.getInstance().getKeyComboManager();
        result = keyComboManager != null;
        if (keyComboManager != null) {
          keyComboManager.toggleTouchHold();
        }
      }
      case TOGGLE_BROWSE_MODE_EXTRA -> {
        KeyComboManager keyComboManager =
            SandFlyService.getInstance() == null
                ? null
                : SandFlyService.getInstance().getKeyComboManager();
        result = keyComboManager != null && keyComboManager.toggleBrowseModeByUser();
      }
      case OPEN_MANAGE_KEYBOARD_SHORTCUTS -> {
        if (SettingsUtils.allowLinksOutOfSettings(accessibilityService.getApplicationContext())) {
          openManageKeyboardShortcuts();
        }
      }
      case OPEN_SANDFLY_SETTINGS -> {
        if (SettingsUtils.allowLinksOutOfSettings(accessibilityService.getApplicationContext())) {
          openSandFlySettings();
        }
      }
      case COPY_LAST_SPOKEN_PHRASE ->
          result =
              pipeline.returnFeedback(
                  eventId, Feedback.part().setSpeech(Feedback.Speech.create(COPY_LAST)));
      case REPEAT_LAST_SPOKEN_PHRASE ->
          result =
              pipeline.returnFeedback(
                  eventId, Feedback.part().setSpeech(Feedback.Speech.create(REPEAT_LAST)));
      case PAUSE_OR_RESUME_SANDFLY -> {
        // While paused, the pause controller sees the shortcut first and resumes.
        SandFlyService service = SandFlyService.getInstance();
        if (service != null && service.getPauseController() != null) {
          service.getPauseController().toggle();
        }
      }
      case HIDE_OR_SHOW_SCREEN -> {
        if (actorState.getDimScreen().isDimmingEnabled()) {
          result = pipeline.returnFeedback(eventId, Feedback.dimScreen(BRIGHTEN));
        } else {
          result = pipeline.returnFeedback(eventId, Feedback.dimScreen(DIM));
        }
      }
      case SCREEN_OVERVIEW ->
          result =
              pipeline.returnFeedback(
                  eventId,
                  GeminiCommandUtils.feedbackForScreenOverview(
                      accessibilityService,
                      accessibilityFocusMonitor.getAccessibilityFocus(
                          /* useInputFocusIfEmpty= */ false)));
      case DESCRIBE_IMAGE ->
          result =
              pipeline.returnFeedback(
                  eventId,
                  GeminiCommandUtils.feedbackForDescribeImage(
                      accessibilityService,
                      accessibilityFocusMonitor.getAccessibilityFocus(
                          /* useInputFocusIfEmpty= */ false),
                      actorState));
      case REFOCUS_CURRENT_NODE -> {
        AccessibilityNodeInfoCompat currentFocusedNode =
            accessibilityFocusMonitor.getAccessibilityFocus(
                /* useInputFocusIfEmpty= */ false, /* requireEditable= */ false);
        if (currentFocusedNode == null) {
          break;
        }
        result =
            pipeline.returnFeedback(
                eventId,
                Feedback.focus(
                        currentFocusedNode,
                        FocusActionInfo.builder()
                            .setSourceAction(FocusActionInfo.KEYBOARD_SHORTCUT_REFOCUS)
                            .setIsFromRefocusAction(true)
                            .build())
                    .setForceRefocus(true));
      }
      case ANNOUNCE_CURRENT_TIME_AND_DATE ->
          result =
              pipeline.returnFeedback(
                  eventId,
                  Feedback.requestedSpeech(
                      DateTimeUtils.getCurrentTimeAndDate(accessibilityService)));
      case ANNOUNCE_BATTERY_STATE ->
          result =
              pipeline.returnFeedback(
                  eventId, Feedback.requestedSpeech(batteryMonitor.getBatteryStateDescription()));
      case ANNOUNCE_CURRENT_TITLE ->
          result =
              pipeline.returnFeedback(
                  eventId, Feedback.requestedSpeech(screenState.getActiveWindowTitle()));
      case ANNOUNCE_PHONETIC_PRONUNCIATION ->
          result =
              pipeline.returnFeedback(
                  eventId,
                  Feedback.requestedSpeech(
                      processorPhoneticLetters.getPhoneticText(
                          AccessibilityNodeInfoUtils.getNodeText(
                              accessibilityFocusMonitor.getAccessibilityFocus(
                                  /* useInputFocusIfEmpty= */ false)))));
      case ANNOUNCE_COLUMN_HEADER -> {
        CharSequence columnHeader =
            CollectionStateFeedbackUtils.getCurrentTableItemColumnHeader(
                collectionState, accessibilityService);
        result =
            pipeline.returnFeedback(
                eventId,
                Feedback.speech(
                    (columnHeader == null
                        ? accessibilityService.getString(R.string.announce_no_column_header)
                        : columnHeader)));
      }
      case ANNOUNCE_RICH_TEXT_DESCRIPTION -> {
        final List<SpannableWithOffset> spannableStrings = new ArrayList<>();
        SpannableTraversalUtils.getSpannableStringsWithTargetCharacterStyleInNodeTree(
            accessibilityFocusMonitor.getAccessibilityFocus(/* useInputFocusIfEmpty= */ true),
            TextFormattingUtils.getFormattingSpanClasses(),
            spannableStrings);
        CharSequence textFormattingString =
            TextFormattingUtils.getTextFormattingSummary(accessibilityService, spannableStrings);

        if (!TextUtils.isEmpty(textFormattingString)) {
          result = pipeline.returnFeedback(eventId, Feedback.speech(textFormattingString));
        }
      }
      case ANNOUNCE_ROW_HEADER -> {
        CharSequence rowHeader =
            CollectionStateFeedbackUtils.getCurrentTableItemRowHeader(
                collectionState, accessibilityService);
        result =
            pipeline.returnFeedback(
                eventId,
                Feedback.speech(
                    (rowHeader == null
                        ? accessibilityService.getString(R.string.announce_no_row_header)
                        : rowHeader)));
      }
      case TOGGLE_SELECTION -> {
        boolean selectionModeEnabled = actorState.getDirectionNavigation().isSelectionModeActive();
        if (selectionModeEnabled) {
          fullScreenReadActor.setSelectionModeDisabled(eventId);
        } else {
          fullScreenReadActor.setSelectionModeEnabled(eventId);
        }
      }
      case TOGGLE_SOUND_FEEDBACK ->
          result =
              pipeline.returnFeedback(eventId, Feedback.speech(toggleSoundFeedbackAnnouncement()));
      case OPEN_TTS_SETTINGS -> {
        if (SettingsUtils.allowLinksOutOfSettings(accessibilityService.getApplicationContext())) {
          openTtsSettings();
        }
      }
      case RESET_SPEECH_SETTINGS -> {
        resetSpeechSettings();
        result =
            pipeline.returnFeedback(
                eventId,
                Feedback.speech(
                    accessibilityService.getString(R.string.reset_speech_rate_and_pitch)));
      }
      case SHOW_KEYBOARD_SHORTCUTS_DIALOG ->
          result =
              pipeline.returnFeedback(eventId, Feedback.keyboard(SHOW_KEYBOARD_SHORTCUTS_DIALOG));
      case SHOW_TUTORIAL -> showTutorial();
      case SHOW_LEARN_MODE_PAGE -> openLearnModePage();
      case TOGGLE_VOICE_FEEDBACK ->
          result = pipeline.returnFeedback(eventId, Feedback.speech(TOGGLE_VOICE_FEEDBACK));
      case TOGGLE_BRAILLE_CONTRACTED_MODE ->
          result =
              pipeline.returnFeedback(
                  eventId,
                  Feedback.performBrailleDisplayAction(
                      Feedback.BrailleDisplay.Action.TOGGLE_BRAILLE_CONTRACTED_MODE));
      case TOGGLE_BRAILLE_ON_SCREEN_OVERLAY ->
          result =
              pipeline.returnFeedback(
                  eventId,
                  Feedback.performBrailleDisplayAction(
                      Feedback.BrailleDisplay.Action.TOGGLE_BRAILLE_ON_SCREEN_OVERLAY));
      case REPORT_ISSUE -> reportIssue();
      case CYCLE_PUNCTUATION_VERBOSITY ->
          selectorController.cycleSpeakPunctuationVerbosity(
              eventId, SandFlyAnalytics.TYPE_KEYBOARD);
      case CYCLE_TYPING_ECHO ->
          result =
              VerbosityPreferences.cycleKeyboardTypingEcho(accessibilityService, pipeline, eventId);
      case OPEN_VOICE_COMMANDS ->
          result =
              pipeline.returnFeedback(
                  eventId,
                  Feedback.voiceRecognition(
                      START_LISTENING_IF_SCREEN_NOT_LOCKED,
                      /* checkDialog= */ true,
                      gestureShortcutMapping.nodeMenuShortcut() != null
                          ? gestureShortcutMapping.nodeMenuShortcut().toString()
                          : ""));
      default -> {}
    }
    if (!result) {
      pipeline.returnFeedback(eventId, Feedback.sound(R.raw.complete));
    }
    return result;
  }

  /**
   * Interrupts the actions if FullScreenReadActor is activated and the action is not a navigation.
   *
   * @param performedAction the action generating from key combos.
   */
  void interruptByKeyCombo(SandFlyPhysicalKeyboardShortcut performedAction) {
    if (performedAction
            == SandFlyPhysicalKeyboardShortcut.NAVIGATE_NEXT_DEFAULT /* next in default keymap */
        || performedAction == SandFlyPhysicalKeyboardShortcut.NAVIGATE_PREVIOUS_DEFAULT
        /* previous in default keymap */
        || performedAction
            == SandFlyPhysicalKeyboardShortcut.NAVIGATE_NEXT /* next in classic keymap */
        || performedAction
            == SandFlyPhysicalKeyboardShortcut
                .NAVIGATE_PREVIOUS /* previous in classic keymap */) {
      return;
    }
    if (fullScreenReadActor.isActive()) {
      fullScreenReadActor.interrupt();
    }
  }

  private boolean performNativeOrWebNavigationKeyCombo(
      CursorGranularity granularity, @TargetType int targetType, boolean forward, EventId eventId) {
    if ((granularity.isNativeMacroGranularity()
            && !FeatureFlagReader.enableHeadingControlLinkNativeNavigation(accessibilityService))
        || (granularity.isTableNavigationGranularity()
            && !FeatureFlagReader.enableTableNavigation(accessibilityService))
        || actorState.getDirectionNavigation().hasNavigableWebContent()) {
      return performWebNavigationKeyCombo(targetType, forward, eventId);
    } else {
      return pipeline.returnFeedback(
          eventId,
          Feedback.focusDirection(
                  forward
                      ? TraversalStrategy.SEARCH_FOCUS_FORWARD
                      : TraversalStrategy.SEARCH_FOCUS_BACKWARD)
              .setInputMode(INPUT_MODE_KEYBOARD)
              .setGranularity(granularity));
    }
  }

  private String toggleSoundFeedbackAnnouncement() {
    SharedPreferences sharedPreferences =
        SharedPreferencesUtils.getSharedPreferences(accessibilityService);
    boolean updatedSoundFeedbackValue =
        !sharedPreferences.getBoolean(
            accessibilityService.getString(R.string.pref_soundback_key),
            accessibilityService.getResources().getBoolean(R.bool.pref_soundback_default));
    sharedPreferences
        .edit()
        .putBoolean(
            accessibilityService.getString(R.string.pref_soundback_key), updatedSoundFeedbackValue)
        .apply();
    return accessibilityService.getString(
        R.string.sound_feedback_state,
        updatedSoundFeedbackValue
            ? accessibilityService.getString(R.string.value_on)
            : accessibilityService.getString(R.string.value_off));
  }

  private boolean performWebNavigationKeyCombo(
      @TargetType int targetType, boolean forward, EventId eventId) {
    @SearchDirection
    int direction =
        forward ? TraversalStrategy.SEARCH_FOCUS_FORWARD : TraversalStrategy.SEARCH_FOCUS_BACKWARD;
    return pipeline.returnFeedback(
        eventId,
        Feedback.focusDirection(direction)
            .setInputMode(INPUT_MODE_KEYBOARD)
            .setHtmlTargetType(targetType));
  }

  private void openManageKeyboardShortcuts() {
    Intent intent = new Intent(accessibilityService, SandFlyPreferencesActivity.class);
    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
    intent.putExtra(FRAGMENT_NAME, SandFlyKeyboardShortcutPreferenceFragment.class.getName());
    SettingsScreenLauncher.start(accessibilityService, intent);
  }

  private void openSandFlySettings() {
    Intent intent = new Intent(accessibilityService, SandFlyPreferencesActivity.class);
    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
    SettingsScreenLauncher.start(accessibilityService, intent);
  }

  private void openTtsSettings() {
    Intent intent = new Intent(SandFlyService.INTENT_TTS_SETTINGS);
    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
    accessibilityService.startActivity(intent);
  }

  private void showTutorial() {
    accessibilityService.startActivity(TutorialActivity.keyboardIntent(accessibilityService));
  }

  private void openLearnModePage() {
    Intent intent =
        TutorialActivity.keyboardIntent(accessibilityService, TutorialLessons.PRACTICE_LESSON);
    accessibilityService.startActivity(intent);
  }

  @VisibleForTesting(otherwise = VisibleForTesting.PRIVATE)
  public void reportIssue() {
    if (!SettingsUtils.allowLinksOutOfSettings(accessibilityService.getApplicationContext())) {
      return;
    }
    // Before the reports screen covers it: whether the app on the screen gave SandFly any items.
    WindowNotes.noteScreen(accessibilityService, "Report a problem command");
    Intent intent = new Intent(accessibilityService, SandFlyPreferencesActivity.class);
    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
    intent.putExtra(FRAGMENT_NAME, ReportsFragment.class.getName());
    SettingsScreenLauncher.start(accessibilityService, intent);
  }

  private void resetSpeechSettings() {
    speechRateAndPitchActor.resetSpeechRate();
    speechRateAndPitchActor.resetSpeechPitch();
  }

  /**
   * Creates focus direction builder for focus navigation in Container and Window granularity by
   * using classic keymap actions.
   */
  private FocusDirection.Builder createFocusDirectionBuilder(boolean navigateToNext) {
    int direction = navigateToNext ? SEARCH_FOCUS_FORWARD : SEARCH_FOCUS_BACKWARD;
    FocusDirection.Builder defaultBuilder =
        Feedback.focusDirection(direction)
            .setInputMode(INPUT_MODE_KEYBOARD)
            .setWrap(true)
            .setScroll(true)
            .setDefaultToInputFocus(true);
    CursorGranularity granularity = stateReader.getCurrentGranularity();
    if (granularity == null) {
      return defaultBuilder;
    }
    return switch (granularity) {
      case CONTAINER -> defaultBuilder.setToContainer(true);
      case WINDOWS -> defaultBuilder.setToWindow(true);
      default -> defaultBuilder;
    };
  }

  private void changeSpeechPitch(EventId eventId, boolean isIncrease) {
    String feedbackString;
    boolean changed = speechRateAndPitchActor.changeSpeechPitch(isIncrease);
    if (changed) {
      feedbackString =
          accessibilityService.getString(
              isIncrease ? R.string.speech_pitch_increase : R.string.speech_pitch_decrease);
    } else {
      feedbackString =
          accessibilityService.getString(
              isIncrease ? R.string.speech_pitch_maximum : R.string.speech_pitch_minimum);
    }

    pipeline.returnFeedback(
        eventId,
        Feedback.speech(
            feedbackString,
            SpeakOptions.create()
                .setQueueMode(SpeechController.QUEUE_MODE_INTERRUPT)
                .setFlags(
                    FeedbackItem.FLAG_NO_HISTORY
                        | FeedbackItem.FLAG_FORCE_FEEDBACK_ALL)));

    if (actorState.getDimScreen().isDimmingEnabled()) {
      // No need to show the UI when the screen is dimming.
      return;
    }

    // Shows a quick menu overlay for visual notification.
    pipeline.returnFeedback(
        eventId,
        Feedback.showSelectorUI(
            SELECTOR_ITEM_ACTION_OVERLAY, feedbackString, /* showIcon= */ false));
  }

  private boolean readCurrentUrl(EventId eventId) {
    BooleanSupplier generateNoUrlFeedback =
        () ->
            pipeline.returnFeedback(
                eventId,
                Feedback.speech(
                    accessibilityService.getString(R.string.read_current_url_no_url_available)));
    AccessibilityNodeInfoCompat rootNode =
        AccessibilityNodeInfoUtils.toCompat(accessibilityService.getRootInActiveWindow());
    if (rootNode == null) {
      LogUtils.v(TAG, "READ_CURRENT_URL: no root node");
      return generateNoUrlFeedback.getAsBoolean();
    }
    AccessibilityNodeInfoCompat urlBarNode = WebInterfaceUtils.findUrlBar(rootNode);
    if (urlBarNode == null) {
      LogUtils.v(TAG, "READ_CURRENT_URL: Current window does not have a url bar");
      return generateNoUrlFeedback.getAsBoolean();
    }
    // This can legitimately happen for a new/blank tab. The text in the url bar may be empty or
    // may not be a valid url (ex: "Search or type a URL").
    if (TextUtils.isEmpty(urlBarNode.getText())
        || !Patterns.WEB_URL.matcher(urlBarNode.getText()).matches()) {
      return generateNoUrlFeedback.getAsBoolean();
    }
    return pipeline.returnFeedback(eventId, Feedback.speech(urlBarNode.getText()));
  }
}
