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

import static android.view.View.ACCESSIBILITY_LIVE_REGION_ASSERTIVE;
import static android.view.View.ACCESSIBILITY_LIVE_REGION_NONE;
import static android.view.View.ACCESSIBILITY_LIVE_REGION_POLITE;
import static android.view.accessibility.AccessibilityEvent.CONTENT_CHANGE_TYPE_CONTENT_DESCRIPTION;
import static android.view.accessibility.AccessibilityEvent.CONTENT_CHANGE_TYPE_DRAG_CANCELLED;
import static android.view.accessibility.AccessibilityEvent.CONTENT_CHANGE_TYPE_DRAG_DROPPED;
import static android.view.accessibility.AccessibilityEvent.CONTENT_CHANGE_TYPE_DRAG_STARTED;
import static android.view.accessibility.AccessibilityEvent.CONTENT_CHANGE_TYPE_ENABLED;
import static android.view.accessibility.AccessibilityEvent.CONTENT_CHANGE_TYPE_ERROR;
import static android.view.accessibility.AccessibilityEvent.CONTENT_CHANGE_TYPE_STATE_DESCRIPTION;
import static android.view.accessibility.AccessibilityEvent.CONTENT_CHANGE_TYPE_TEXT;
import static android.view.accessibility.AccessibilityEvent.CONTENT_CHANGE_TYPE_UNDEFINED;
import static io.github.aaron_gh.sandfly.screenreader.compositor.Compositor.EVENT_TYPE_WINDOW_CONTENT_CHANGED;
import static io.github.aaron_gh.sandfly.screenreader.compositor.SandFlyFeedbackProvider.EMPTY_FEEDBACK;
import static io.github.aaron_gh.sandfly.utils.output.SpeechController.QUEUE_MODE_INTERRUPT_AND_UNINTERRUPTIBLE_BY_NEW_SPEECH;
import static io.github.aaron_gh.sandfly.utils.output.SpeechController.QUEUE_MODE_QUEUE;
import static io.github.aaron_gh.sandfly.utils.output.SpeechController.QUEUE_MODE_UNINTERRUPTIBLE_BY_NEW_SPEECH;
import static io.github.aaron_gh.sandfly.utils.output.SpeechController.UTTERANCE_GROUP_CONTENT_CHANGE;
import static io.github.aaron_gh.sandfly.utils.output.SpeechController.UTTERANCE_GROUP_DEFAULT;
import static io.github.aaron_gh.sandfly.utils.output.SpeechController.UTTERANCE_GROUP_PROGRESS_BAR_PROGRESS;
import static io.github.aaron_gh.sandfly.utils.output.SpeechController.UTTERANCE_GROUP_SEEK_PROGRESS;

import android.content.Context;
import android.text.TextUtils;
import android.view.accessibility.AccessibilityEvent;
import androidx.annotation.VisibleForTesting;
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat;
import com.google.common.collect.ImmutableList;
import io.github.aaron_gh.sandfly.screenreader.R;
import io.github.aaron_gh.sandfly.screenreader.compositor.AccessibilityEventFeedbackUtils;
import io.github.aaron_gh.sandfly.screenreader.compositor.AccessibilityNodeFeedbackUtils;
import io.github.aaron_gh.sandfly.screenreader.compositor.Compositor.HandleEventOptions;
import io.github.aaron_gh.sandfly.screenreader.compositor.EarconFeedbackUtils;
import io.github.aaron_gh.sandfly.screenreader.compositor.EventFeedback;
import io.github.aaron_gh.sandfly.screenreader.compositor.GlobalVariables;
import io.github.aaron_gh.sandfly.screenreader.compositor.WindowContentChangeAnnouncementFilter;
import io.github.aaron_gh.sandfly.screenreader.compositor.roledescription.RoleDescriptionExtractor;
import io.github.aaron_gh.sandfly.screenreader.compositor.roledescription.TreeNodesDescription;
import io.github.aaron_gh.sandfly.screenreader.feedbackpolicy.SoundOrSpeech;
import io.github.aaron_gh.sandfly.screenreader.flags.FeatureFlagReader;
import io.github.aaron_gh.sandfly.screenreader.soundthemes.EventSounds;
import io.github.aaron_gh.sandfly.utils.AccessibilityEventUtils;
import io.github.aaron_gh.sandfly.utils.AccessibilityNodeInfoUtils;
import io.github.aaron_gh.sandfly.utils.Role;
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils;
import io.github.aaron_gh.sandfly.libraries.utils.log.LogUtils;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;

/**
 * Event feedback rules for {@link EVENT_TYPE_WINDOW_CONTENT_CHANGED} event. These rules will
 * provide the event feedback output function by inputting the {@link HandleEventOptions} and
 * outputting {@link EventFeedback}.
 */
public final class EventTypeWindowContentChangedFeedbackRule {

  private static final String TAG = "EventTypeWindowContentChangedFeedbackRule";

  /**
   * Adds the feedback rules to the provided event feedback rules map, {@code eventFeedbackRules}.
   * So {@link SandFlyFeedbackProvider} can populate the event feedback with the given event.
   *
   * @param eventFeedbackRules the event feedback rules
   * @param context the parent context
   * @param globalVariables the global compositor variables
   * @param roleDescriptionExtractor the node role description extractor
   * @param treeNodesDescription the node tree description extractor
   */
  public static void addFeedbackRule(
      Map<Integer, Function<HandleEventOptions, EventFeedback>> eventFeedbackRules,
      Context context,
      GlobalVariables globalVariables,
      RoleDescriptionExtractor roleDescriptionExtractor,
      TreeNodesDescription treeNodesDescription) {
    eventFeedbackRules.put(
        EVENT_TYPE_WINDOW_CONTENT_CHANGED,
        eventOptions ->
            windowContentChanged(
                eventOptions.eventObject,
                eventOptions.sourceNode,
                context,
                globalVariables,
                roleDescriptionExtractor,
                treeNodesDescription));
  }

  private static EventFeedback windowContentChanged(
      AccessibilityEvent event,
      AccessibilityNodeInfoCompat node,
      Context context,
      GlobalVariables globalVariables,
      RoleDescriptionExtractor roleDescriptionExtractor,
      TreeNodesDescription treeNodesDescription) {
    if (node == null) {
      LogUtils.v(TAG, "    windowContentChanged: node is null");
      return EMPTY_FEEDBACK;
    }

    int eventSrcRole = Role.getSourceRole(event);
    int nodeId = node.hashCode();
    int nodeRole = Role.getRole(node);
    int nodeLiveRegion = node.getLiveRegion();
    int queueMode = queueMode(nodeLiveRegion);
    // isEventFromChrome walks the ancestors over IPC; only needed with the flag on.
    boolean onlyAnnounceChangedLiveRegionNodes =
        FeatureFlagReader.enableOnlyAnnounceChangedLiveRegionNodes(context);
    boolean isChromeEvent = onlyAnnounceChangedLiveRegionNodes && isEventFromChrome(node, event);

    CharSequence ttsOutput;
    // Do not handle the live region root node content change if the event comes from chrome. Chrome
    // will fire content change event for each live region child node that has changed.
    // Put this change behind the flag. e.g.:
    // 1) Flag off -> handle live region root node content change no matter if it's Chrome event or
    // not. No behavior change.
    // 2) Flag on + non-Chrome event -> handle live region root node content change. No behavior
    // change for native Android components.
    // 3) Flag on + Chrome event -> do not handle live region root node content change. Instead,
    // handle the live region descendant node content change later.
    if (nodeLiveRegion != ACCESSIBILITY_LIVE_REGION_NONE
        && (!onlyAnnounceChangedLiveRegionNodes || !isChromeEvent)) {
      ttsOutput = treeNodesDescription.aggregateNodeTreeDescription(node, event);
    } else {
      ttsOutput =
          computeWindowContentChangedStateText(
              node, event, context, roleDescriptionExtractor, globalVariables);
    }

    // Handle the live region node content change if the event comes from Chrome.
    // If the ttsOutput is not empty and already handled by specific content change type, we don't
    // need to handle it again even if the node is the descendant of a live region.
    // Put this change behind the flag. If the flag is off, no behavior change.
    //
    // NOTE: Chrome is responsible for firing the correct WINDOW_CONTENT_CHANGED event on all nodes
    // that should be announced by TalkBack. This may include the root node or any of its
    // descendants.
    if (TextUtils.isEmpty(ttsOutput) && onlyAnnounceChangedLiveRegionNodes && isChromeEvent) {
      // Check whether `node` is a live region root node. If not, see if any of its ancestors are a
      // live region root node.
      Optional<AccessibilityNodeInfoCompat> liveRegionRootNode =
          node.getLiveRegion() != ACCESSIBILITY_LIVE_REGION_NONE
              ? Optional.of(node)
              : getAncestorLiveRegionNode(node);
      if (liveRegionRootNode.isPresent()) {
        // If `node` has or is a live region root, we should set the ttsOutput
        // to match the changes made to `node`. For live region node changes made in Chrome, we
        // should not aggregate our description from the node's subtree, so we set
        // `shouldIterateChildren` to false.
        ttsOutput =
            treeNodesDescription.aggregateNodeTreeDescription(
                node, event, /* shouldIterateChildren= */ false);
        // Additionally, we must calculate the queueMode of this change based on whether the
        // the live region root is assertive or polite (since the child node does not store this
        // information).
        queueMode = queueMode(liveRegionRootNode.get().getLiveRegion());
      }
    }

    // A new text, description or state of an item that is no live region, such as the focused item
    // or one inside it, is left unsaid when it says what the item's last change said: apps such as
    // WhatsApp set the same text again and again, and each time Android sends a content change.
    boolean repeatable =
        !TextUtils.isEmpty(ttsOutput)
            && nodeLiveRegion == ACCESSIBILITY_LIVE_REGION_NONE
            && queueMode == QUEUE_MODE_QUEUE
            && isValueChange(event.getContentChangeTypes());
    if (repeatable && WindowContentChangeAnnouncementFilter.repeatsLastChange(node, ttsOutput)) {
      LogUtils.v(TAG, "windowContentChanged: same as the item's last change");
      ttsOutput = "";
    }

    boolean nodeNotFrequentAnnounced = true;
    if (!TextUtils.isEmpty(ttsOutput)) {
      nodeNotFrequentAnnounced =
          WindowContentChangeAnnouncementFilter.shouldAnnounce(
              node,
              globalVariables.getTextChangeRateUnlimited(),
              globalVariables.getEnableShortAndLongDurationsForSpecificApps());
      if (!nodeNotFrequentAnnounced) {
        ttsOutput = "";
      } else if (repeatable) {
        WindowContentChangeAnnouncementFilter.noteChangeSaid(node, ttsOutput);
      }
    }
    int stateSound = stateSound(event, node, ttsOutput);
    int dragSound = dragSoundPlayed(event, context);
    boolean forcedFeedback = true;
    // List the event type that shouldn't be announced when microphone or SSB is active.
    if (TextUtils.isEmpty(ttsOutput)
        || nodeLiveRegion == ACCESSIBILITY_LIVE_REGION_POLITE
        || ((event.getContentChangeTypes()
                & (CONTENT_CHANGE_TYPE_CONTENT_DESCRIPTION
                    | CONTENT_CHANGE_TYPE_TEXT
                    | CONTENT_CHANGE_TYPE_ENABLED))
            != 0)
        || ((event.getContentChangeTypes() & CONTENT_CHANGE_TYPE_STATE_DESCRIPTION) != 0
            && Role.getRole(node) == Role.ROLE_PROGRESS_BAR)) {
      forcedFeedback = false;
    }

    LogUtils.v(
        TAG,
        "windowContentChanged: %s",
        new StringBuilder()
            .append(String.format("(%s) ", nodeId))
            .append(String.format(", ttsOutput= {%s}", ttsOutput))
            .append(String.format(", eventSrcRole=%s", Role.roleToString(eventSrcRole)))
            .append(String.format(", nodeRole=%s", Role.roleToString(nodeRole)))
            .append(String.format(", nodeLiveRegion=%s", nodeLiveRegion))
            .append(String.format(", nodeNotFrequentAnnounced=%s", nodeNotFrequentAnnounced))
            .toString());

    return EventFeedback.builder()
        .setTtsOutput(Optional.of(ttsOutput))
        .setQueueMode(queueMode)
        .setTtsClearQueueGroup(ttsClearQueueGroup(eventSrcRole, event.getContentChangeTypes()))
        .setTtsAddToHistory(true)
        .setTtsSkipDuplicate(true)
        .setForceFeedbackEvenIfAudioPlaybackActive(true)
        .setForceFeedbackEvenIfMicrophoneActive(forcedFeedback)
        .setForceFeedbackEvenIfSsbActive(forcedFeedback)
        .setEarcon(
            EarconFeedbackUtils.getProgressBarChangeEarcon(
                event, node, globalVariables.getPreferredLocaleByNode(node)))
        .setEarconRate(EarconFeedbackUtils.getProgressBarChangeEarconRate(event, node))
        .setEarconVolume(EarconFeedbackUtils.getProgressBarChangeEarconVolume(event, node))
        .setExtraEarcons(extraEarcons(stateSound, dragSound))
        // The progress bar tone, as in TalkBack, and a state's sound have no vibration.
        .setEarconVibrates(false)
        .build();
  }

  /**
   * The sound of the new state that {@code ttsOutput} says for a change of the state description of
   * a switch or checkbox, {@code node}: switched on or off, or checked or not, if the theme gives it
   * a sound, or -1. Apps such as quick settings tiles take their new state after the click event,
   * and report it only with this change.
   */
  @VisibleForTesting
  static int stateSound(
      AccessibilityEvent event, AccessibilityNodeInfoCompat node, CharSequence ttsOutput) {
    if (TextUtils.isEmpty(ttsOutput)
        || (event.getContentChangeTypes() & CONTENT_CHANGE_TYPE_STATE_DESCRIPTION) == 0
        || !node.isCheckable()) {
      return -1;
    }
    return EventSounds.clickStateSound(node, node);
  }

  // This function determines whether our AccessibilityEvent was issued by a version of Chrome
  // (Production, Clankium, Chromium, or WebView). We rely on the information provided by Chrome's
  // Accessibility Tree structure to properly announce our live regions.
  // TODO: In the future, we have plans to improve live region support for native
  // events as well.
  private static boolean isEventFromChrome(
      AccessibilityNodeInfoCompat node, AccessibilityEvent event) {
    // There are two ways to determine an event is from Chrome.
    // (1) The name of the app package matches a version of Chrome:
    String packageName = event.getPackageName() == null ? "" : event.getPackageName().toString();
    if (packageName.equals("com.android.chrome") // Production Chrome
        || packageName.equals("com.chrome.canary") // Production Chrome Canary
        || packageName.equals("com.chrome.dev") // Production Chrome Dev
        || packageName.equals("com.chrome.beta") // Production Chrome Beta
        || packageName.equals("com.google.android.apps.chrome") // Clankium
        || packageName.equals("org.chromium.chrome")) { // Chromium
      // If we can verify the event is from Chrome just from the package name, return early.
      return true;
    }

    // (2) Our source node has an ancestor node whose role is ROLE_WEB_VIEW:
    node = node.getParent();
    // Walk up the tree (beginning at our source node) until we reach the root.
    while (node != null) {
      if (Role.getRole(node) == Role.ROLE_WEB_VIEW) {
        return true;
      }
      node = node.getParent();
    }

    // If the node is not from a Chrome application or in a WebView, return false.
    return false;
  }

  // This function optionally returns a given node's Live Region ancestor if present. In Chrome,
  // only the root node of a Live Region subtree is marked as being a Live Region. We need to obtain
  // the root node in order to determine how our changed subtree node should be announced.
  private static Optional<AccessibilityNodeInfoCompat> getAncestorLiveRegionNode(
      AccessibilityNodeInfoCompat node) {
    node = node.getParent();
    // Walk up the subtree (beginning at our changed node) until we reach the root.
    while (node != null) {
      if (node.getLiveRegion() != ACCESSIBILITY_LIVE_REGION_NONE) {
        return Optional.of(node);
      }
      node = node.getParent();
    }
    return Optional.empty();
  }

  /**
   * Whether {@code contentChangeTypes} is said as a new description, text or state, rather than
   * as an error, a drag or a change of whether the item is enabled.
   */
  private static boolean isValueChange(int contentChangeTypes) {
    int type = getContentChangeType(contentChangeTypes);
    return type == CONTENT_CHANGE_TYPE_CONTENT_DESCRIPTION
        || type == CONTENT_CHANGE_TYPE_TEXT
        || type == CONTENT_CHANGE_TYPE_STATE_DESCRIPTION;
  }

  private static int getContentChangeType(int contentChangeTypes) {
    if ((contentChangeTypes & AccessibilityEvent.CONTENT_CHANGE_TYPE_CONTENT_DESCRIPTION) != 0) {
      return CONTENT_CHANGE_TYPE_CONTENT_DESCRIPTION;
    }
    if ((contentChangeTypes & AccessibilityEvent.CONTENT_CHANGE_TYPE_TEXT) != 0) {
      return CONTENT_CHANGE_TYPE_TEXT;
    }
    if ((contentChangeTypes & AccessibilityEvent.CONTENT_CHANGE_TYPE_STATE_DESCRIPTION) != 0) {
      return CONTENT_CHANGE_TYPE_STATE_DESCRIPTION;
    }
    if ((contentChangeTypes & AccessibilityEvent.CONTENT_CHANGE_TYPE_DRAG_STARTED) != 0) {
      return CONTENT_CHANGE_TYPE_DRAG_STARTED;
    }

    if ((contentChangeTypes & AccessibilityEvent.CONTENT_CHANGE_TYPE_DRAG_DROPPED) != 0) {
      return CONTENT_CHANGE_TYPE_DRAG_DROPPED;
    }

    if ((contentChangeTypes & AccessibilityEvent.CONTENT_CHANGE_TYPE_DRAG_CANCELLED) != 0) {
      return CONTENT_CHANGE_TYPE_DRAG_CANCELLED;
    }
    if (contentChangeTypes == AccessibilityEvent.CONTENT_CHANGE_TYPE_UNDEFINED) {
      return CONTENT_CHANGE_TYPE_UNDEFINED;
    }
    if ((contentChangeTypes & AccessibilityEvent.CONTENT_CHANGE_TYPE_ERROR) != 0) {
      return CONTENT_CHANGE_TYPE_ERROR;
    }
    if ((contentChangeTypes & AccessibilityEvent.CONTENT_CHANGE_TYPE_ENABLED) != 0) {
      return CONTENT_CHANGE_TYPE_ENABLED;
    }

    return -1;
  }

  /** The sounds besides the earcon: a state's sound and a drag sound, each -1 for none. */
  private static ImmutableList<Integer> extraEarcons(int stateSound, int dragSound) {
    ImmutableList.Builder<Integer> earcons = ImmutableList.builder();
    if (stateSound != -1) {
      earcons.add(stateSound);
    }
    if (dragSound != -1) {
      earcons.add(dragSound);
    }
    return earcons.build();
  }

  /** What is said for the drag and drop change {@code contentChangeType}. */
  private static CharSequence dragText(Context context, int contentChangeType) {
    return context.getString(
        switch (contentChangeType) {
          case CONTENT_CHANGE_TYPE_DRAG_STARTED -> R.string.drag_started;
          case CONTENT_CHANGE_TYPE_DRAG_DROPPED -> R.string.drag_dropped;
          default -> R.string.drag_cancelled;
        });
  }

  /**
   * The sound of the drag and drop change {@code contentChangeType}, or -1 if it isn't one: drag
   * started, dropped or cancelled.
   */
  @VisibleForTesting
  static int dragSound(int contentChangeType) {
    return switch (contentChangeType) {
      case CONTENT_CHANGE_TYPE_DRAG_STARTED -> R.raw.drag_started;
      case CONTENT_CHANGE_TYPE_DRAG_DROPPED -> R.raw.drag_dropped;
      case CONTENT_CHANGE_TYPE_DRAG_CANCELLED -> R.raw.drag_cancelled;
      default -> -1;
    };
  }

  /**
   * Whether the drag and drop change {@code contentChangeType} is spoken: Verbosity > Announce drag
   * and drop is Speak or Play sound and speak, or Play sound while its sound doesn't play.
   */
  private static boolean dragSpoken(Context context, int contentChangeType) {
    String mode =
        SoundOrSpeech.DRAG_AND_DROP.read(SharedPreferencesUtils.getSharedPreferences(context));
    return SoundOrSpeech.modeSpeaks(mode, dragSound(contentChangeType));
  }

  /**
   * The sound that plays for {@code event} if it is a drag and drop change, with Verbosity >
   * Announce drag and drop set to Play sound or Play sound and speak and the sound able to play,
   * or -1.
   */
  private static int dragSoundPlayed(AccessibilityEvent event, Context context) {
    int sound = dragSound(getContentChangeType(event.getContentChangeTypes()));
    if (sound == -1) {
      return -1;
    }
    String mode =
        SoundOrSpeech.DRAG_AND_DROP.read(SharedPreferencesUtils.getSharedPreferences(context));
    return SoundOrSpeech.modePlaysSound(mode) && SoundOrSpeech.soundPlays(sound) ? sound : -1;
  }

  private static CharSequence computeWindowContentChangedStateText(
      AccessibilityNodeInfoCompat node,
      AccessibilityEvent event,
      Context context,
      RoleDescriptionExtractor roleDescriptionExtractor,
      GlobalVariables globalVariables) {
    int nodeRole = Role.getRole(node);
    int contentChangeType = getContentChangeType(event.getContentChangeTypes());

    LogUtils.v(
        TAG,
        "  computeWindowContentChangedStateText: %s",
        new StringBuilder()
            .append(
                String.format(
                    "  eventContentChangeTypes=%s",
                    AccessibilityEventUtils.contentChangeTypesToString(
                        event.getContentChangeTypes())))
            .append(
                String.format(
                    "  contentChangeType=%s",
                    (contentChangeType != -1)
                        ? AccessibilityEventUtils.contentChangeTypesToString(contentChangeType)
                        : AccessibilityEventUtils.contentChangeTypesToString(
                            event.getContentChangeTypes())))
            .toString());

    // isSelfOrAncestorFocused walks the ancestors over IPC; evaluate it only where it is used.

    switch (contentChangeType) {
      case CONTENT_CHANGE_TYPE_CONTENT_DESCRIPTION -> {
        return AccessibilityNodeInfoUtils.isSelfOrAncestorFocused(node)
            ? AccessibilityEventFeedbackUtils.getEventContentDescription(
                event, globalVariables.getPreferredLocaleByNode(node))
            : "";
      }
      case CONTENT_CHANGE_TYPE_TEXT -> {
        return nodeRole != Role.ROLE_EDIT_TEXT
                && !isAiDescriptionText(node, context)
                && AccessibilityNodeInfoUtils.isSelfOrAncestorFocused(node)
            ? AccessibilityNodeFeedbackUtils.getNodeText(node, context, globalVariables)
            : "";
      }
      case CONTENT_CHANGE_TYPE_STATE_DESCRIPTION -> {
        if (!AccessibilityNodeInfoUtils.isSelfOrAncestorFocused(node)) {
          return "";
        }
        if (nodeRole == Role.ROLE_SEEK_CONTROL) {
          return roleDescriptionExtractor.getSeekBarStateDescription(node, event);
        }
        // Fallback to aggregate text.
        CharSequence aggregateText =
            AccessibilityEventFeedbackUtils.getEventAggregateText(
                event, globalVariables.getPreferredLocaleByNode(node));
        if (!TextUtils.isEmpty(aggregateText)) {
          return aggregateText;
        }
        // Fallback to seekBar description for progressBar role.
        // Android widget Progressbar used to send TYPE_VIEW_SELECTED event when
        // progress changes. It then adopted StateDescription. However, if a new
        // widget wants to provide the RangeInfo data only without state
        // description, we can use state change event to announce state changes
        // TODO: moves seekBarStateDescription together for seekBar and progressBar
        if (nodeRole == Role.ROLE_PROGRESS_BAR) {
          return roleDescriptionExtractor.getSeekBarStateDescription(node, event);
        }
        // Fallback to state description.
        return AccessibilityNodeFeedbackUtils.getNodeStateDescription(
            node, context, globalVariables);
      }
      case CONTENT_CHANGE_TYPE_DRAG_STARTED,
          CONTENT_CHANGE_TYPE_DRAG_DROPPED,
          CONTENT_CHANGE_TYPE_DRAG_CANCELLED -> {
        return dragSpoken(context, contentChangeType) ? dragText(context, contentChangeType) : "";
      }
      case CONTENT_CHANGE_TYPE_UNDEFINED, CONTENT_CHANGE_TYPE_ERROR -> {
        // When an error should be displayed, send
        // AccessibilityEvent#CONTENT_CHANGE_TYPE_INVALID. At this point talkback should
        // indicate the presence of an error to the user. REFERTO.
        return AccessibilityNodeFeedbackUtils.getAccessibilityNodeErrorText(node, context);
      }
      case CONTENT_CHANGE_TYPE_ENABLED -> {
        return AccessibilityNodeFeedbackUtils.getAccessibilityEnabledState(node, context);
      }
      default -> {
        return "";
      }
    }
  }

  /**
   * Whether {@code node} is the description in SandFly's Describe image or Describe screen result
   * window. Its text grows while an online description streams in, and StreamedDescription says
   * the sentences as they arrive; saying the text change as well, as the focused item's, said the
   * first part of the description before all of it.
   */
  @VisibleForTesting
  static boolean isAiDescriptionText(AccessibilityNodeInfoCompat node, Context context) {
    String viewId = node.getViewIdResourceName();
    return viewId != null
        && viewId.equals(
            context.getResources().getResourceName(R.id.image_description_result_bottomsheet));
  }

  private static int queueMode(int nodeLiveRegion) {
    if (nodeLiveRegion == ACCESSIBILITY_LIVE_REGION_ASSERTIVE) {
      return QUEUE_MODE_INTERRUPT_AND_UNINTERRUPTIBLE_BY_NEW_SPEECH;
    } else if (nodeLiveRegion == ACCESSIBILITY_LIVE_REGION_POLITE) {
      return QUEUE_MODE_UNINTERRUPTIBLE_BY_NEW_SPEECH;
    }
    return QUEUE_MODE_QUEUE;
  }

  private static int ttsClearQueueGroup(int role, int contentChangeType) {
    switch (role) {
      case Role.ROLE_PROGRESS_BAR -> {
        return UTTERANCE_GROUP_PROGRESS_BAR_PROGRESS;
      }
      case Role.ROLE_SEEK_CONTROL -> {
        return UTTERANCE_GROUP_SEEK_PROGRESS;
      }
      default -> {
        if (contentChangeType == CONTENT_CHANGE_TYPE_CONTENT_DESCRIPTION
            || contentChangeType == CONTENT_CHANGE_TYPE_TEXT
            || contentChangeType == CONTENT_CHANGE_TYPE_STATE_DESCRIPTION) {
          return UTTERANCE_GROUP_CONTENT_CHANGE;
        } else {
          return UTTERANCE_GROUP_DEFAULT;
        }
      }
    }
  }

  private EventTypeWindowContentChangedFeedbackRule() {}
}
