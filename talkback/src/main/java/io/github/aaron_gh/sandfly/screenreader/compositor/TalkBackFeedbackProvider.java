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
package io.github.aaron_gh.sandfly.screenreader.compositor;

import static android.view.View.ACCESSIBILITY_LIVE_REGION_NONE;
import static io.github.aaron_gh.sandfly.screenreader.compositor.Compositor.EVENT_TYPE_VIEW_CLICKED;
import static io.github.aaron_gh.sandfly.screenreader.compositor.Compositor.EVENT_TYPE_WINDOW_CONTENT_CHANGED;
import static io.github.aaron_gh.sandfly.screenreader.compositor.Compositor.FLAVOR_TV;

import android.content.Context;
import androidx.annotation.VisibleForTesting;
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat;
import io.github.aaron_gh.sandfly.screenreader.compositor.Compositor.Event;
import io.github.aaron_gh.sandfly.screenreader.compositor.Compositor.Flavor;
import io.github.aaron_gh.sandfly.screenreader.compositor.Compositor.HandleEventOptions;
import io.github.aaron_gh.sandfly.screenreader.compositor.hint.AccessibilityFocusHint;
import io.github.aaron_gh.sandfly.screenreader.compositor.hint.tv.AccessibilityFocusHintForTV;
import io.github.aaron_gh.sandfly.screenreader.compositor.hint.xr.AccessibilityFocusHintForXR;
import io.github.aaron_gh.sandfly.screenreader.compositor.roledescription.RoleDescriptionExtractor;
import io.github.aaron_gh.sandfly.screenreader.compositor.roledescription.TreeNodesDescription;
import io.github.aaron_gh.sandfly.screenreader.compositor.rule.ActionableNonmodalAlertAppearedFeedbackRule;
import io.github.aaron_gh.sandfly.screenreader.compositor.rule.EventTypeAnnouncementFeedbackRule;
import io.github.aaron_gh.sandfly.screenreader.compositor.rule.EventTypeHoverEnterFeedbackRule;
import io.github.aaron_gh.sandfly.screenreader.compositor.rule.EventTypeNotificationStateChangedFeedbackRule;
import io.github.aaron_gh.sandfly.screenreader.compositor.rule.EventTypeViewAccessibilityFocusedFeedbackRule;
import io.github.aaron_gh.sandfly.screenreader.compositor.rule.EventTypeViewClickedFeedbackRule;
import io.github.aaron_gh.sandfly.screenreader.compositor.rule.EventTypeViewFocusedFeedbackRule;
import io.github.aaron_gh.sandfly.screenreader.compositor.rule.EventTypeViewLongClickedFeedbackRule;
import io.github.aaron_gh.sandfly.screenreader.compositor.rule.EventTypeViewSelectedFeedbackRule;
import io.github.aaron_gh.sandfly.screenreader.compositor.rule.EventTypeWindowContentChangedFeedbackRule;
import io.github.aaron_gh.sandfly.screenreader.compositor.rule.EventTypeWindowStateChangedFeedbackRule;
import io.github.aaron_gh.sandfly.screenreader.compositor.rule.HeadsUpNotificationAppearedFeedbackRule;
import io.github.aaron_gh.sandfly.screenreader.compositor.rule.HintFeedbackRule;
import io.github.aaron_gh.sandfly.screenreader.compositor.rule.InputDescribeNodeFeedbackRule;
import io.github.aaron_gh.sandfly.screenreader.compositor.rule.InputTextFeedbackRules;
import io.github.aaron_gh.sandfly.screenreader.compositor.rule.InputTextPasswordFeedbackRules;
import io.github.aaron_gh.sandfly.screenreader.compositor.rule.InputTextSelectionFeedbackRules;
import io.github.aaron_gh.sandfly.screenreader.compositor.rule.KeyboardLockChangedFeedbackRules;
import io.github.aaron_gh.sandfly.screenreader.compositor.rule.MagnificationStateChangedFeedbackRule;
import io.github.aaron_gh.sandfly.screenreader.compositor.rule.ScrollPositionFeedbackRule;
import io.github.aaron_gh.sandfly.screenreader.compositor.rule.ServiceStateChangedFeedbackRules;
import io.github.aaron_gh.sandfly.screenreader.compositor.rule.SynthesizeSpeechFeedbackRule;
import io.github.aaron_gh.sandfly.screenreader.eventprocessor.ProcessorPhoneticLetters;
import io.github.aaron_gh.sandfly.screenreader.flags.FeatureFlagReader;
import io.github.aaron_gh.sandfly.screenreader.imagecaption.ImageContents;
import io.github.aaron_gh.sandfly.utils.AccessibilityNodeInfoUtils;
import io.github.aaron_gh.sandfly.utils.FormFactorUtils;
import io.github.aaron_gh.sandfly.libraries.utils.log.LogUtils;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

/**
 * Provides {@link EventFeedback} by the event feedback rule. And the event feedback rules are
 * implemented in Android programming language.
 */
public class TalkBackFeedbackProvider implements EventFeedbackProvider {

  private static final String TAG = "TalkBackFeedbackProvider";

  public static final EventFeedback EMPTY_FEEDBACK = EventFeedback.builder().build();

  private final Map<Integer, Function<HandleEventOptions, EventFeedback>> feedbackRules =
      new HashMap<>();

  TalkBackFeedbackProvider(
      @Flavor int flavor,
      Context context,
      ImageContents imageContents,
      GlobalVariables globalVariables,
      RoleDescriptionExtractor roleDescriptionExtractor,
      ProcessorPhoneticLetters processorPhoneticLetters) {
    generateEventFeedbackRules(
        flavor,
        context,
        imageContents,
        globalVariables,
        roleDescriptionExtractor,
        processorPhoneticLetters,
        new TreeNodesDescription(
            context, imageContents, globalVariables, roleDescriptionExtractor));
  }

  @VisibleForTesting
  TalkBackFeedbackProvider(Map<Integer, Function<HandleEventOptions, EventFeedback>> rules) {
    feedbackRules.putAll(rules);
  }

  @Override
  public boolean hasFeedbackRule(@Event int event) {
    return feedbackRules.containsKey(event);
  }

  @Override
  public EventFeedback buildEventFeedback(@Event int event, HandleEventOptions eventOptions) {
    Function<HandleEventOptions, EventFeedback> eventFeedbackFunction = feedbackRules.get(event);
    if (eventFeedbackFunction == null) {
      return EMPTY_FEEDBACK;
    }

    if (requestRefreshSourceNode(event, eventOptions.sourceNode)) {
      AccessibilityNodeInfoCompat newSourceNode =
          AccessibilityNodeInfoUtils.refreshNode(eventOptions.sourceNode);
      eventOptions.source(newSourceNode);
    }

    EventFeedback eventFeedback = eventFeedbackFunction.apply(eventOptions);

    LogUtils.v(TAG, " %s:  %s", Compositor.eventTypeToString(event), eventFeedback);

    return eventFeedback;
  }

  /** Generates the event feedback rules for this provider. */
  private void generateEventFeedbackRules(
      @Flavor int flavor,
      Context context,
      ImageContents imageContents,
      GlobalVariables globalVariables,
      RoleDescriptionExtractor roleDescriptionExtractor,
      ProcessorPhoneticLetters processorPhoneticLetters,
      TreeNodesDescription treeNodesDescription) {
    ServiceStateChangedFeedbackRules.addFeedbackRules(feedbackRules, context);
    KeyboardLockChangedFeedbackRules.addFeedbackRules(feedbackRules, context);
    MagnificationStateChangedFeedbackRule.addFeedbackRules(feedbackRules, context, globalVariables);

    // Accessibility event
    if (!FeatureFlagReader.deprecateTypeAnnouncementEvent(context)) {
      EventTypeAnnouncementFeedbackRule.addFeedbackRule(feedbackRules, globalVariables);
    }
    EventTypeHoverEnterFeedbackRule.addFeedbackRule(
        context, feedbackRules, processorPhoneticLetters, treeNodesDescription, globalVariables);
    EventTypeNotificationStateChangedFeedbackRule.addFeedbackRule(
        feedbackRules, context, globalVariables);
    EventTypeViewAccessibilityFocusedFeedbackRule.addFeedbackRule(
        feedbackRules,
        context,
        imageContents,
        globalVariables,
        processorPhoneticLetters,
        treeNodesDescription);
    EventTypeViewClickedFeedbackRule.addFeedbackRule(feedbackRules, context, globalVariables);
    EventTypeViewFocusedFeedbackRule.addFeedbackRule(feedbackRules, globalVariables);
    EventTypeViewLongClickedFeedbackRule.addFeedbackRule(feedbackRules);
    EventTypeViewSelectedFeedbackRule.addFeedbackRule(
        feedbackRules, globalVariables, roleDescriptionExtractor);
    EventTypeWindowContentChangedFeedbackRule.addFeedbackRule(
        feedbackRules, context, globalVariables, roleDescriptionExtractor, treeNodesDescription);
    EventTypeWindowStateChangedFeedbackRule.addFeedbackRule(
        feedbackRules, context, globalVariables);

    // Input text event
    InputTextFeedbackRules.addFeedbackRules(
        feedbackRules, context, globalVariables, processorPhoneticLetters);
    InputTextPasswordFeedbackRules.addFeedbackRules(feedbackRules, context);
    InputTextSelectionFeedbackRules.addFeedbackRules(
        feedbackRules, context, globalVariables, processorPhoneticLetters);
    InputDescribeNodeFeedbackRule.addFeedbackRule(feedbackRules, roleDescriptionExtractor);

    ScrollPositionFeedbackRule.addFeedbackRules(feedbackRules, context, globalVariables);

    // Hint
    AccessibilityFocusHint accessibilityFocusHint =
        (flavor == FLAVOR_TV)
            ? new AccessibilityFocusHintForTV(context, globalVariables)
            : FormFactorUtils.isAndroidXr()
                ? new AccessibilityFocusHintForXR(context, globalVariables)
                : new AccessibilityFocusHint(context, globalVariables);
    HintFeedbackRule.addFeedbackRule(
        feedbackRules, context, accessibilityFocusHint, globalVariables);
    HeadsUpNotificationAppearedFeedbackRule.addFeedbackRule(
        feedbackRules, context, globalVariables);
    ActionableNonmodalAlertAppearedFeedbackRule.addFeedbackRule(
        feedbackRules, context, globalVariables);

    SynthesizeSpeechFeedbackRule.addFeedbackRule(feedbackRules, roleDescriptionExtractor);
  }

  private boolean requestRefreshSourceNode(int event, AccessibilityNodeInfoCompat node) {
    if (node == null) {
      return false;
    }
    if (event == EVENT_TYPE_VIEW_CLICKED) {
      return true;
    } else if (event == EVENT_TYPE_WINDOW_CONTENT_CHANGED) {
      return node == null ? false : (node.getLiveRegion() != ACCESSIBILITY_LIVE_REGION_NONE);
    }
    return false;
  }
}
