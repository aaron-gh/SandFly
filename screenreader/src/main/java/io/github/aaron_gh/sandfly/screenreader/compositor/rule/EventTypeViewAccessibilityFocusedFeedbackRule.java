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
package io.github.aaron_gh.sandfly.screenreader.compositor.rule;

import static io.github.aaron_gh.sandfly.screenreader.compositor.Compositor.EVENT_TYPE_VIEW_ACCESSIBILITY_FOCUSED;
import static io.github.aaron_gh.sandfly.screenreader.compositor.CompositorConfigs.shouldEarlyAnnounceForLiftToType;
import static io.github.aaron_gh.sandfly.screenreader.compositor.CompositorUtils.PRUNE_EMPTY;
import static io.github.aaron_gh.sandfly.screenreader.compositor.SandFlyFeedbackProvider.EMPTY_FEEDBACK;
import static io.github.aaron_gh.sandfly.utils.AccessibilityNodeInfoUtils.WINDOW_TYPE_PICTURE_IN_PICTURE;
import static io.github.aaron_gh.sandfly.utils.output.SpeechController.QUEUE_MODE_FLUSH_ALL;
import static io.github.aaron_gh.sandfly.utils.output.SpeechController.QUEUE_MODE_QUEUE;

import android.content.Context;
import android.os.SystemClock;
import android.text.TextUtils;
import android.text.style.AbsoluteSizeSpan;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityWindowInfo;
import androidx.annotation.VisibleForTesting;
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat;
import io.github.aaron_gh.sandfly.screenreader.R;
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.PictureInPictureItem;
import io.github.aaron_gh.sandfly.screenreader.screenelements.ScreenElements;
import io.github.aaron_gh.sandfly.screenreader.compositor.AccessibilityEventFeedbackUtils;
import io.github.aaron_gh.sandfly.screenreader.compositor.AccessibilityFocusEventInterpretation;
import io.github.aaron_gh.sandfly.screenreader.compositor.AccessibilityInterpretationFeedbackUtils;
import io.github.aaron_gh.sandfly.screenreader.compositor.AccessibilityNodeFeedbackUtils;
import io.github.aaron_gh.sandfly.screenreader.compositor.ActionsAvailable;
import io.github.aaron_gh.sandfly.screenreader.compositor.Compositor;
import io.github.aaron_gh.sandfly.screenreader.compositor.Compositor.HandleEventOptions;
import io.github.aaron_gh.sandfly.screenreader.compositor.CompositorUtils;
import io.github.aaron_gh.sandfly.screenreader.compositor.EventFeedback;
import io.github.aaron_gh.sandfly.screenreader.compositor.EventInterpretation;
import io.github.aaron_gh.sandfly.screenreader.compositor.GlobalVariables;
import io.github.aaron_gh.sandfly.screenreader.compositor.ItemTypes;
import io.github.aaron_gh.sandfly.screenreader.compositor.roledescription.SamsungNotificationDescription;
import io.github.aaron_gh.sandfly.screenreader.compositor.roledescription.TreeNodesDescription;
import io.github.aaron_gh.sandfly.screenreader.controlsounds.ControlSounds;
import io.github.aaron_gh.sandfly.screenreader.soundthemes.EventSounds;
import com.google.common.collect.ImmutableList;
import io.github.aaron_gh.sandfly.screenreader.eventprocessor.ProcessorPhoneticLetters;
import io.github.aaron_gh.sandfly.screenreader.feedbackpolicy.ScreenFeedbackManager;
import io.github.aaron_gh.sandfly.screenreader.feedbackpolicy.SpokenWindowName;
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.ColumnWrap;
import io.github.aaron_gh.sandfly.screenreader.imagecaption.ImageContents;
import io.github.aaron_gh.sandfly.utils.AccessibilityNodeInfoUtils;
import io.github.aaron_gh.sandfly.utils.Filter;
import io.github.aaron_gh.sandfly.utils.FormFactorUtils;
import io.github.aaron_gh.sandfly.utils.Role;
import io.github.aaron_gh.sandfly.utils.SpannableUtils;
import io.github.aaron_gh.sandfly.utils.WebInterfaceUtils;
import io.github.aaron_gh.sandfly.libraries.utils.log.LogUtils;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;

/**
 * Event feedback rules for {@link EVENT_TYPE_VIEW_ACCESSIBILITY_FOCUSED} event. These rules will
 * provide the event feedback output function by inputting the {@link HandleEventOptions} and
 * outputting {@link EventFeedback}.
 */
public final class EventTypeViewAccessibilityFocusedFeedbackRule {

  private static final String TAG = "EventTypeViewAccessibilityFocusedFeedbackRule";

  @VisibleForTesting public static CharSequence currentContainerTitle = "";

  /**
   * Adds the feedback rules to the provided event feedback rules map, {@code eventFeedbackRules}.
   * So {@link SandFlyFeedbackProvider} can populate the event feedback with the given event.
   *
   * @param eventFeedbackRules the event feedback rules
   * @param context the parent context
   * @param imageContents the wrapper to get label or image caption result
   * @param globalVariables the global compositor variables
   * @param treeNodesDescription the node tree description extractor
   */
  public static void addFeedbackRule(
      Map<Integer, Function<HandleEventOptions, EventFeedback>> eventFeedbackRules,
      Context context,
      ImageContents imageContents,
      GlobalVariables globalVariables,
      ProcessorPhoneticLetters processorPhoneticLetters,
      TreeNodesDescription treeNodesDescription) {
    eventFeedbackRules.put(
        EVENT_TYPE_VIEW_ACCESSIBILITY_FOCUSED,
        eventOptions ->
            viewAccessibilityFocused(
                eventOptions,
                context,
                imageContents,
                globalVariables,
                processorPhoneticLetters,
                treeNodesDescription));
  }

  private static EventFeedback viewAccessibilityFocused(
      HandleEventOptions eventOptions,
      Context context,
      ImageContents imageContents,
      GlobalVariables globalVariables,
      ProcessorPhoneticLetters processorPhoneticLetters,
      TreeNodesDescription treeNodesDescription) {

    AccessibilityNodeInfoCompat srcNode = eventOptions.sourceNode;
    if (srcNode == null) {
      LogUtils.w(TAG, " viewAccessibilityFocused: has null source node.");
      return EMPTY_FEEDBACK;
    }

    AccessibilityFocusEventInterpretation accessibilityFocusEventInterpretation =
        AccessibilityInterpretationFeedbackUtils.safeAccessibilityFocusInterpretation(
            eventOptions.eventInterpretation);
    boolean isInitialFocus =
        accessibilityFocusEventInterpretation.getIsInitialFocusAfterScreenStateChange();
    boolean isEventNavigateByUser = accessibilityFocusEventInterpretation.getIsNavigateByUser();
    boolean isDeviceScreenNoTouch = globalVariables.isDeviceScreenNoTouch();

    // With control sounds on, the focus and list sounds come from where the focus lands, and a
    // control sound takes the place of the focus sound. Moving into or out of a list plays the list
    // sound and the control sound together, with the control's vibration. A control sound that the
    // theme only gives a vibration leaves the focus or list sound in place, and its vibration takes
    // the place of theirs. Only while a control sound is heard or felt is the kind of control left
    // out of the speech.
    int earcon = earcon(srcNode, globalVariables);
    int haptic = haptic(srcNode);
    boolean earconVibrates = true;
    float[] earconPosition = null;
    int secondEarcon = -1;
    boolean isFocusSound = earcon == R.raw.focus || earcon == R.raw.focus_actionable;
    boolean isListSound = earcon == R.raw.chime_up || earcon == R.raw.chime_down;
    if (globalVariables.areControlSoundsOn() && (isFocusSound || isListSound)) {
      earconPosition = ControlSounds.screenPosition(srcNode, context);
    }
    if (isFocusSound || isListSound) {
      int controlSound = globalVariables.getControlSoundForFocus(srcNode);
      if (controlSound != 0) {
        if (globalVariables.isControlSoundHeard(controlSound)) {
          if (isFocusSound) {
            earcon = controlSound;
          } else {
            secondEarcon = controlSound;
          }
        } else {
          haptic = controlSound;
          earconVibrates = false;
        }
        globalVariables.setRoleSoundOfFocus(controlSound);
      }
    }

    // Moving to another row of a grid, or wrapping around past the last or first item, plays its
    // sound with the focus sound, and its vibration in place of the focus vibration.
    int columnWrap = accessibilityFocusEventInterpretation.getColumnWrap();
    int columnWrapSound = ColumnWrap.sound(columnWrap);
    if (columnWrap == ColumnWrap.EDGE) {
      // Focus stayed on the first or last item: the end sound and its vibration play alone.
      earcon = columnWrapSound;
      secondEarcon = -1;
      earconPosition = null;
      earconVibrates = true;
      haptic = -1;
    } else if (columnWrapSound != 0) {
      if (earcon == -1) {
        earcon = columnWrapSound;
      } else if (secondEarcon == -1) {
        secondEarcon = columnWrapSound;
      }
    }

    // An item with actions of its app plays the Actions available sound after the other sounds,
    // or once the item has been spoken. A vibration that a sound theme gives it is the one felt.
    // Not when the sound is off, or when focus stayed at the end of a grid.
    int actionsEarcon =
        (globalVariables.isActionsSoundOn()
                && columnWrap != ColumnWrap.EDGE
                && ActionsAvailable.has(srcNode))
            ? R.raw.actions_available
            : -1;

    // The sounds of a password field and of a field that must be filled in, and the sounds a theme
    // gives to the kind and state of the item, such as a heading or a switch that is on, and to the
    // first and last items of a list. Not when focus stayed at the end of a grid.
    ImmutableList<Integer> extraEarcons =
        columnWrap == ColumnWrap.EDGE
            ? ImmutableList.of()
            : ImmutableList.<Integer>builder()
                .addAll(EventSounds.fieldSounds(srcNode))
                .addAll(
                    EventSounds.focusSounds(
                        srcNode,
                        EventSounds.listSoundsSet()
                            ? globalVariables.listEndPosition()
                            : EventSounds.NOT_AT_LIST_END))
                .build();

    // TYPE_VIEW_HOVER_ENTER handled the feedback in this case.
    CharSequence ttsOutput;
    try {
      ttsOutput =
          shouldEarlyAnnounceForLiftToType(context)
                  && isEqualsToLastHoverEnterKeyboardEventNode(eventOptions.eventInterpretation)
              ? ""
              : viewAccessibilityFocusedDescription(
                  eventOptions.eventObject,
                  srcNode,
                  isEventNavigateByUser,
                  context,
                  imageContents,
                  globalVariables,
                  processorPhoneticLetters,
                  treeNodesDescription);
    } finally {
      globalVariables.setRoleSoundOfFocus(0);
    }

    // The first item an app focuses in a new window, saying only the window name just spoken, as
    // YouTube's toolbar heading does: its sounds play without the name again.
    if (!isEventNavigateByUser
        && SpokenWindowName.repeatedBy(
            srcNode.getWindowId(),
            srcNode.getPackageName(),
            ttsOutput,
            SystemClock.uptimeMillis())) {
      LogUtils.d(TAG, "Focused item not spoken, same as the window name just spoken");
      ttsOutput = "";
    }

    LogUtils.v(
        TAG,
        " viewAccessibilityFocused: %s,",
        new StringBuilder()
            .append(String.format("(%s) ", srcNode.hashCode()))
            .append(String.format(", ttsOutput={%s}", ttsOutput))
            .append(String.format(", isInitialFocus=%s", isInitialFocus))
            .append(String.format(", isEventNavigateByUser=%s", isEventNavigateByUser))
            .append(String.format(", isDeviceScreenNoTouch=%s", isDeviceScreenNoTouch))
            .toString());

    return EventFeedback.builder()
        .setTtsOutput(Optional.of(ttsOutput))
        .setQueueMode(queueMode(isInitialFocus, isDeviceScreenNoTouch))
        .setTtsAddToHistory(true)
        .setAdvanceContinuousReading(true)
        .setForceFeedbackEvenIfAudioPlaybackActive(
            accessibilityFocusEventInterpretation.getForceFeedbackEvenIfAudioPlaybackActive())
        .setForceFeedbackEvenIfMicrophoneActive(
            forceFeedbackEvenIfMicrophoneActive(
                accessibilityFocusEventInterpretation, isInitialFocus))
        .setForceFeedbackEvenIfSsbActive(
            forceFeedbackEvenIfSsbActive(accessibilityFocusEventInterpretation, isInitialFocus))
        .setPreventDeviceSleep(true)
        .setEarcon(earcon)
        .setSecondEarcon(secondEarcon)
        .setExtraEarcons(extraEarcons)
        .setActionsEarcon(actionsEarcon)
        .setActionsEarconAfterSpeech(globalVariables.isActionsSoundAfterSpeech())
        .setEarconX(earconPosition == null ? -1 : earconPosition[0])
        .setEarconY(earconPosition == null ? -1 : earconPosition[1])
        .setEarconVibrates(earconVibrates)
        .setHaptic(haptic)
        .setInlineFormatting(
            supportInlineFormatting(srcNode, accessibilityFocusEventInterpretation))
        .build();
  }

  /**
   * Returns TTS feedback text for {@link EVENT_TYPE_VIEW_ACCESSIBILITY_FOCUSED} event.
   *
   * <ul>
   *   The feedback text is composed of below elements:
   *   <li>1. Unlabelled description or Node tree description or Event description,
   *   <li>2. Collection item transition or Node role/heading description,
   *   <li>3. Collection transition, or Container transition,
   *   <li>4. Window transition,
   * </ul>
   */
  private static CharSequence viewAccessibilityFocusedDescription(
      AccessibilityEvent event,
      AccessibilityNodeInfoCompat node,
      boolean isEventNavigateByUser,
      Context context,
      ImageContents imageContents,
      GlobalVariables globalVariables,
      ProcessorPhoneticLetters processorPhoneticLetters,
      TreeNodesDescription treeNodesDescription) {

    // Modifying announcement order for TV. AGUA requirement b/334050530
    // AXR shares the same order as ATV
    if (FormFactorUtils.isAndroidTv() || FormFactorUtils.isAndroidXr()) {
      return EventTypeViewAccessibilityFocusedFeedbackRuleForTV
          .viewAccessibilityFocusedDescriptionForTv(
              event,
              node,
              isEventNavigateByUser,
              context,
              imageContents,
              globalVariables,
              processorPhoneticLetters,
              treeNodesDescription);
    }

    StringBuilder logString = new StringBuilder();
    List<CharSequence> outputJoinList = new ArrayList<>();
    Locale preferredLocale = globalVariables.getPreferredLocaleByNode(node);

    // Prepare Unlabelled description or Node tree description or Event description for feedback.
    CharSequence nodeUnlabelledState =
        AccessibilityNodeFeedbackUtils.getUnlabelledNodeDescription(
            Role.getRole(node), node, context, imageContents, globalVariables);
    CharSequence eventDescription =
        AccessibilityEventFeedbackUtils.getEventContentDescriptionOrEventAggregateText(
            event, preferredLocale);
    CharSequence contentDescription;
    if (!TextUtils.isEmpty(nodeUnlabelledState)) {
      CharSequence unlabelledDescription =
          TextUtils.isEmpty(eventDescription) ? nodeUnlabelledState : eventDescription;
      contentDescription = unlabelledDescription;
      logString
          .append(String.format("\n    unlabelledDescription={%s}", unlabelledDescription))
          .append(String.format(", eventDescription={%s}", eventDescription));
    } else {
      CharSequence nodeTreeDescription =
          treeNodesDescription.aggregateNodeTreeDescription(node, event);
      if (!TextUtils.isEmpty(nodeTreeDescription)) {
        contentDescription = nodeTreeDescription;
        logString.append(String.format("\n    nodeTreeDescription={%s}", nodeTreeDescription));
      } else {
        contentDescription = eventDescription;
        logString.append(String.format("\n    eventDescription={%s}", eventDescription));
      }
    }

    boolean speakCollectionInfo = globalVariables.getSpeakCollectionInfo();
    boolean speakRoles = globalVariables.getSpeakRoles();
    logString
        .append(String.format("\n Verbosity speakCollectionInfo=%s", speakCollectionInfo))
        .append(String.format(", speakRoles=%s", speakRoles));
    CharSequence collectionItemTransition =
        speakCollectionInfo ? globalVariables.getCollectionItemTransitionDescription(node) : "";

    // In a table, the row and column can be spoken before the cell's contents.
    boolean transitionBeforeContent =
        !TextUtils.isEmpty(collectionItemTransition)
            && globalVariables.getCollectionRole() == Role.ROLE_GRID
            && GlobalVariables.TABLE_HEADERS_BEFORE.equals(globalVariables.getTableColumnHeaders());

    if (transitionBeforeContent) {
      outputJoinList.add(collectionItemTransition);
      logString.append(
          String.format("\n    collectionItemTransition={%s}", collectionItemTransition));
    }

    // Add phonetic spelling if necessary, or say it in place of the key if the user chose that.
    Optional<CharSequence> phoneticInPlaceOfKey =
        processorPhoneticLetters.getPhoneticInPlaceOfKeyboardKey(event);
    if (phoneticInPlaceOfKey.isPresent()) {
      outputJoinList.add(phoneticInPlaceOfKey.get());
      logString.append(String.format("\n    phoneticInPlaceOfKey={%s}", phoneticInPlaceOfKey));
    } else {
      if (!TextUtils.isEmpty(contentDescription)) {
        outputJoinList.add(contentDescription);
      }
      Optional<CharSequence> phoneticExample =
          processorPhoneticLetters.getPhoneticLetterForKeyboardFocusEvent(event);
      phoneticExample.ifPresent(outputJoinList::add);
      logString.append(String.format("\n    phoneticExample={%s}", phoneticExample));
    }

    // Prepare Collection item transition state or Node role/heading description for feedback.
    if (!transitionBeforeContent) {
      if (!TextUtils.isEmpty(collectionItemTransition)) {
        outputJoinList.add(collectionItemTransition);
        logString.append(
            String.format("\n    collectionItemTransition={%s}", collectionItemTransition));
      } else if (speakRoles
          && globalVariables.isItemTypeSpoken(ItemTypes.HEADING)
          && !WebInterfaceUtils.isWebContainer(node)
          && AccessibilityNodeInfoUtils.isHeading(node)) {
        // If the source node has collection item transition, collectionItemTransition text would
        // not be empty. And TalkBack should announce the collection item transition information or it
        // should fallback to announce the role/heading description.
        CharSequence nodeRoleDescription =
            AccessibilityNodeFeedbackUtils.getNodeRoleDescription(node, context, globalVariables);
        if (!TextUtils.isEmpty(nodeRoleDescription)) {
          outputJoinList.add(nodeRoleDescription);
          logString.append(String.format("\n    nodeRoleDescription={%s}", nodeRoleDescription));
        } else {
          outputJoinList.add(context.getString(R.string.heading_template));
          logString.append("\n    heading");
        }
      }
    }

    // Say that the item has actions of its app, after the item and before where it is. The Actions
    // usage hint then leaves it out.
    if (globalVariables.getSpeakActionsAvailable() && ActionsAvailable.has(node)) {
      outputJoinList.add(context.getString(R.string.value_actions_available));
      logString.append("\n    actionsAvailable");
    }

    // Prepare collection transition state if the collection transition happened for feedback.
    if (speakCollectionInfo) {
      CharSequence collectionTransition = globalVariables.getCollectionTransitionDescription();
      if (!TextUtils.isEmpty(collectionTransition)) {
        outputJoinList.add(collectionTransition);
        logString.append(String.format("\n    collectionTransition={%s}", collectionTransition));
      } else {
        // Prepare container transition state for feedback.
        CharSequence containerTransition = containerTransitionState(node, context);
        if (!TextUtils.isEmpty(containerTransition)) {
          outputJoinList.add(containerTransition);
          logString.append(String.format("\n    containerTransition={%s}", containerTransition));
        }
      }
    }

    // Prepare window transition state if the window transition happened for feedback.
    CharSequence windowTransition =
        windowTransitionState(isEventNavigateByUser, node, context, globalVariables);
    if (!TextUtils.isEmpty(windowTransition)) {
      outputJoinList.add(windowTransition);
      logString.append(String.format("\n    windowTransition={%s}", windowTransition));
    }

    LogUtils.v(TAG, "viewAccessibilityFocusedDescription: %s", logString);

    return CompositorUtils.joinCharSequences(
        outputJoinList, CompositorUtils.getSeparator(), PRUNE_EMPTY);
  }

  /**
   * Returns the window transition state text if the window transition happened.
   *
   * <p>Note: When the accessibility focus is moved to another window, Talkback reads the window
   * title. However, if the accessibility focus is automatically moved by the Enhanced focus
   * function by changing to split screen mode, the window title is not read. So user can not know
   * the window which the accessibility focus is located. Even, if it is not navigation by user, the
   * title should be read in split screen mode.
   */
  protected static CharSequence windowTransitionState(
      boolean isEventNavigateByUser,
      AccessibilityNodeInfoCompat node,
      Context context,
      GlobalVariables globalVariables) {
    boolean isSplitScreenMode = globalVariables.isSplitScreenMode();
    // Recognised screen elements each have a window of their own, but belong to the window under
    // them.
    boolean isWindowIdChanged =
        globalVariables.getLastWindowId() != node.getWindowId()
            && !ScreenElements.isElementWindow(node.getWindowId())
            && !ScreenElements.isElementWindow(globalVariables.getLastWindowId());

    StringBuilder logString = new StringBuilder();
    logString
        .append(String.format("isWindowIdChanged=%s", isWindowIdChanged))
        .append(String.format(", isSplitScreenMode=%s", isSplitScreenMode))
        .append(String.format(", isEventNavigateByUser=%s", isEventNavigateByUser));

    // Provide window transition state feedback if the event is triggered by user interaction or it
    // is in split screen mode.
    CharSequence windowTransitionState;
    if (!globalVariables.getSpeakWindowNamesOnFocusMove()) {
      // Turned off by the Window names setting.
      logString.append(", window names on focus move off");
      windowTransitionState = "";
    } else if (isWindowIdChanged && (isEventNavigateByUser || isSplitScreenMode)) {
      int windowType = AccessibilityNodeInfoUtils.getWindowType(node);
      CharSequence currentWindowTitle =
          globalVariables.getWindowTitle(globalVariables.getCurrentWindowId());

      logString
          .append(String.format(", windowType=%s", windowType))
          .append(String.format(", currentWindowTitle=%s", currentWindowTitle));

      if (windowType == WINDOW_TYPE_PICTURE_IN_PICTURE && PictureInPictureItem.isItem(node)) {
        // The item's own label names the window.
        logString.append(", picture-in-picture item");
        windowTransitionState = "";
      } else if (windowType == WINDOW_TYPE_PICTURE_IN_PICTURE) {
        logString.append(", hasWindowTransition for PIP window");
        windowTransitionState =
            context.getString(R.string.template_overlay_window, currentWindowTitle);
      } else {
        logString.append(", hasWindowTransition");
        windowTransitionState = context.getString(R.string.in_window_with_name, currentWindowTitle);
      }
    } else {
      windowTransitionState = "";
    }

    LogUtils.v(TAG, "windowTransitionState: %s", logString);
    return windowTransitionState;
  }

  /** Returns the container transition state text if the container transition happened. */
  protected static CharSequence containerTransitionState(
      AccessibilityNodeInfoCompat node, Context context) {
    CharSequence lastContainerTitle = currentContainerTitle;
    // Get container title from self or ancestor node.
    AccessibilityNodeInfoCompat containerNode =
        AccessibilityNodeInfoUtils.getSelfOrMatchingAncestor(
            node, Filter.node((n) -> (n != null) && !TextUtils.isEmpty(n.getContainerTitle())));
    currentContainerTitle = containerNode == null ? "" : containerNode.getContainerTitle();
    if (TextUtils.equals(lastContainerTitle, currentContainerTitle)) {
      return "";
    }
    if (!TextUtils.isEmpty(currentContainerTitle)) {
      return context.getString(R.string.in_collection_role_description, currentContainerTitle);
    } else if (!TextUtils.isEmpty(lastContainerTitle)) {
      return context.getString(R.string.out_of_role_description, lastContainerTitle);
    }
    return "";
  }

  private static int queueMode(boolean isInitialFocus, boolean isDeviceScreenNoTouch) {
    return (isInitialFocus
            && !isDeviceScreenNoTouch
            && !ScreenFeedbackManager.firstItemInterruptsWindowName())
        ? QUEUE_MODE_QUEUE
        : QUEUE_MODE_FLUSH_ALL;
  }

  private static boolean forceFeedbackEvenIfMicrophoneActive(
      AccessibilityFocusEventInterpretation accessibilityFocusEventInterpretation,
      boolean isInitialFocus) {
    return !isInitialFocus
        && accessibilityFocusEventInterpretation.getForceFeedbackEvenIfMicrophoneActive();
  }

  private static boolean forceFeedbackEvenIfSsbActive(
      AccessibilityFocusEventInterpretation accessibilityFocusEventInterpretation,
      boolean isInitialFocus) {
    return !isInitialFocus
        && accessibilityFocusEventInterpretation.getForceFeedbackEvenIfSsbActive();
  }

  private static int earcon(AccessibilityNodeInfoCompat node, GlobalVariables globalVariables) {
    if (AccessibilityNodeInfoUtils.getWindowType(node)
            == AccessibilityWindowInfo.TYPE_SPLIT_SCREEN_DIVIDER
        && globalVariables.getLastWindowId() != node.getWindowId()) {
      return R.raw.complete;
    }

    if (globalVariables.lastFocusInScrollableNode()
        != globalVariables.currentFocusInScrollableNode()) {
      return globalVariables.currentFocusInScrollableNode() ? R.raw.chime_up : R.raw.chime_down;
    } else {
      return AccessibilityNodeInfoUtils.isActionableForAccessibility(node)
          ? R.raw.focus_actionable
          : R.raw.focus;
    }
  }

  private static int haptic(AccessibilityNodeInfoCompat node) {
    return AccessibilityNodeInfoUtils.isActionableForAccessibility(node)
        ? R.array.view_actionable_pattern
        : R.array.view_hovered_pattern;
  }

  private static boolean isEqualsToLastHoverEnterKeyboardEventNode(
      EventInterpretation eventInterpretation) {
    return eventInterpretation != null
        && eventInterpretation.getAccessibilityFocusInterpretation() != null
        && eventInterpretation
            .getAccessibilityFocusInterpretation()
            .isEqualsToLastHoverEnterKeyboardEventNode();
  }

  private static boolean supportInlineFormatting(
      AccessibilityNodeInfoCompat node,
      AccessibilityFocusEventInterpretation accessibilityFocusEventInterpretation) {
    // TODO : fine tune the logic for web nodes. Some web nodes lack of FocusActionInfo
    // so we workaround this to check EVENT_UNKNOWN. Besides, some web nodes having special roles
    // lack of formattings so we need to skip them.
    boolean assumeIsNavigateByUser =
        accessibilityFocusEventInterpretation.getIsNavigateByUser()
            || (accessibilityFocusEventInterpretation.getEvent() == Compositor.EVENT_UNKNOWN
                && WebInterfaceUtils.isWebContainer(node));
    return assumeIsNavigateByUser
        // Samsung's notification rendering styles are not message formatting to announce.
        && !SamsungNotificationDescription.isNotificationCard(node)
        && (!WebInterfaceUtils.isWebContainer(node)
            || SpannableUtils.hasTargetSpan(node.getText(), AbsoluteSizeSpan.class, false));
  }

  private EventTypeViewAccessibilityFocusedFeedbackRule() {}
}
