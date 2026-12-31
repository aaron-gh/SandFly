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

import static io.github.aaron_gh.sandfly.screenreader.compositor.Compositor.EVENT_TYPE_VIEW_CLICKED;
import static io.github.aaron_gh.sandfly.utils.output.SpeechController.QUEUE_MODE_QUEUE;

import android.content.Context;
import android.os.SystemClock;
import android.text.TextUtils;
import androidx.annotation.Nullable;
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat;
import io.github.aaron_gh.sandfly.screenreader.R;
import io.github.aaron_gh.sandfly.screenreader.compositor.AccessibilityNodeFeedbackUtils;
import io.github.aaron_gh.sandfly.screenreader.compositor.Compositor.HandleEventOptions;
import io.github.aaron_gh.sandfly.screenreader.compositor.CompositorUtils;
import io.github.aaron_gh.sandfly.screenreader.compositor.EventFeedback;
import io.github.aaron_gh.sandfly.screenreader.compositor.GlobalVariables;
import io.github.aaron_gh.sandfly.screenreader.compositor.SandFlyFeedbackProvider;
import io.github.aaron_gh.sandfly.screenreader.compositor.roledescription.InsertionPoint;
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.FocusProcessorForTapAndTouchExploration;
import io.github.aaron_gh.sandfly.screenreader.soundthemes.EventSounds;
import io.github.aaron_gh.sandfly.utils.AccessibilityNodeInfoUtils;
import io.github.aaron_gh.sandfly.utils.Role;
import io.github.aaron_gh.sandfly.utils.Role.RoleName;
import io.github.aaron_gh.sandfly.utils.StringBuilderUtils;
import io.github.aaron_gh.sandfly.libraries.utils.log.LogUtils;
import com.google.common.collect.ImmutableList;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;

/**
 * Event feedback rules for {@link EVENT_TYPE_VIEW_CLICKED} event.
 *
 * <p>These rules will provide the event feedback output function by inputting the {@link
 * HandleEventOptions} and outputting {@link EventFeedback}.
 */
public final class EventTypeViewClickedFeedbackRule {

  private static final String TAG = "EventTypeViewClickedFeedbackRule";

  /**
   * Adds the feedback rules to the provided event feedback rules map. So {@link
   * SandFlyFeedbackProvider} can provide the event feedback by the rules.
   *
   * @param eventFeedbackRules the event feedback rules
   * @param context the parent context
   * @param globalVariables the global compositor variables
   */
  public static void addFeedbackRule(
      Map<Integer, Function<HandleEventOptions, EventFeedback>> eventFeedbackRules,
      Context context,
      GlobalVariables globalVariables) {
    eventFeedbackRules.put(
        EVENT_TYPE_VIEW_CLICKED,
        (eventOptions) -> {
          AccessibilityNodeInfoCompat source = eventOptions.sourceNode;
          boolean onKeyboard = AccessibilityNodeInfoUtils.isKeyboard(source);
          // A key typed with a tap is only echoed, as typing works without a screen reader.
          boolean tappedKey =
              onKeyboard && globalVariables.takeTapToTypeClick(SystemClock.uptimeMillis());
          // A keyboard key typed with a double tap or on lift has no click sound or vibration.
          boolean silentKey =
              tappedKey
                  || (onKeyboard
                      && isKey(
                          Role.getRole(source),
                          source.getClassName(),
                          globalVariables.liftsToType(source)));
          int stateSound = tappedKey ? -1 : stateSound(source, context, globalVariables);
          return clickFeedback()
              .setTtsOutput(computeTtsOutput(source, context, globalVariables))
              .setEarcon(silentKey ? -1 : CLICK_EARCON)
              .setExtraEarcons(
                  stateSound == -1 ? ImmutableList.of() : ImmutableList.of(stateSound))
              .setHaptic(silentKey ? -1 : CLICK_HAPTIC)
              .build();
        });
  }

  /**
   * Returns whether a node in a keyboard window with {@code role} and {@code className} is a key:
   * a text entry key, a key of Android's keyboard class or of a keyboard built on Android's
   * open-source keyboard, or a node that the typing method types on lift.
   */
  static boolean isKey(@RoleName int role, @Nullable CharSequence className, boolean liftsToType) {
    return role == Role.ROLE_TEXT_ENTRY_KEY
        || role == Role.ROLE_KEYBOARD_KEY
        || FocusProcessorForTapAndTouchExploration.isLatinImeKeyClass(className)
        || liftsToType;
  }

  /** The sound of a click. */
  public static final int CLICK_EARCON = R.raw.tick;

  /** The vibration of a click. */
  public static final int CLICK_HAPTIC = R.array.view_clicked_pattern;

  /** The feedback of a click, without its speech, sound and vibration. */
  public static EventFeedback.Builder clickFeedback() {
    return EventFeedback.builder()
        .setQueueMode(QUEUE_MODE_QUEUE)
        .setTtsAddToHistory(true)
        .setForceFeedbackEvenIfAudioPlaybackActive(true)
        .setForceFeedbackEvenIfMicrophoneActive(true)
        .setForceFeedbackEvenIfSsbActive(true)
        .setTtsSkipDuplicate(true);
  }

  private static Optional<CharSequence> computeTtsOutput(
      AccessibilityNodeInfoCompat node, Context context, GlobalVariables globalVariables) {
    Optional<CharSequence> state = computeStateOutput(node, context, globalVariables);
    // Activating a text field gives it input focus or places its cursor.
    if (node == null
        || !globalVariables.getSpeakInsertionPoint()
        || !node.isFocused()
        || !AccessibilityNodeInfoUtils.isEditField(node)) {
      return state;
    }
    CharSequence insertionPoint = InsertionPoint.describe(context, node);
    if (TextUtils.isEmpty(insertionPoint)) {
      return state;
    }
    List<CharSequence> parts = new ArrayList<>();
    if (state.isPresent() && !TextUtils.isEmpty(state.get())) {
      parts.add(state.get());
    }
    parts.add(insertionPoint);
    return Optional.of(
        CompositorUtils.joinCharSequences(parts, CompositorUtils.getSeparator(), true));
  }

  private static Optional<CharSequence> computeStateOutput(
      AccessibilityNodeInfoCompat node, Context context, GlobalVariables globalvariables) {
    if (node == null) {
      LogUtils.v(TAG, "source node is null");
      return Optional.empty();
    } else {
      // TtsOutput fallbacks [checkedState, selectedState, collapsedOrExpandedState]
      CharSequence checkedState = getViewCheckStateText(node, context, globalvariables);

      if (!TextUtils.isEmpty(checkedState)) {
        LogUtils.v(TAG, " ttsOutputRule= checkedState");
        return Optional.of(checkedState);
      } else {
        LogUtils.v(
            TAG,
            StringBuilderUtils.joinFields(
                StringBuilderUtils.optionalTag("srcIsCheckable", node.isCheckable()),
                StringBuilderUtils.optionalTag("srcIsChecked", node.isChecked()),
                StringBuilderUtils.optionalTag("srcIsSelected", node.isSelected())));

        CharSequence selectedState =
            AccessibilityNodeFeedbackUtils.getSelectedStateText(node, context, globalvariables);
        if (!TextUtils.isEmpty(selectedState)) {
          LogUtils.v(TAG, " ttsOutputRule= selectedState");
          return Optional.of(selectedState);
        } else {
          LogUtils.v(TAG, " ttsOutputRule= collapsedOrExpandedStateText");
          return Optional.of(
              AccessibilityNodeFeedbackUtils.getCollapsedOrExpandedStateText(node, context));
        }
      }
    }
  }

  /**
   * The event sound of the state that the click says, as {@link #computeTtsOutput} picks it: the
   * checked state of the node or a child, or else expanded or collapsed, or -1 when it has none or
   * the theme gives it no sound.
   */
  private static int stateSound(
      AccessibilityNodeInfoCompat node, Context context, GlobalVariables globalVariables) {
    if (node == null
        || !EventSounds.anySet(
            R.id.focus_checked,
            R.id.focus_not_checked,
            R.id.focus_switch_on,
            R.id.focus_switch_off,
            R.id.item_expanded,
            R.id.item_collapsed)) {
      return -1;
    }
    if (!TextUtils.isEmpty(getNodeCheckedStateText(node, context, globalVariables))) {
      return EventSounds.clickStateSound(node, node);
    }
    int childCount = node.getChildCount();
    for (int i = 0; i < childCount; i++) {
      AccessibilityNodeInfoCompat child = node.getChild(i);
      if (child != null
          && !TextUtils.isEmpty(getNodeCheckedStateText(child, context, globalVariables))) {
        return EventSounds.clickStateSound(node, child);
      }
    }
    if (!TextUtils.isEmpty(
        AccessibilityNodeFeedbackUtils.getSelectedStateText(node, context, globalVariables))) {
      return -1;
    }
    return TextUtils.isEmpty(
            AccessibilityNodeFeedbackUtils.getCollapsedOrExpandedStateText(node, context))
        ? -1
        : EventSounds.clickStateSound(node, /* checkable= */ null);
  }

  /**
   * Returns the view check state text of the source node or the descendant node. If the source node
   * doesn't have valid node checked state, it checks the descendant node.
   */
  private static CharSequence getViewCheckStateText(
      AccessibilityNodeInfoCompat node, Context context, GlobalVariables globalVariables) {
    CharSequence nodeChecked = getNodeCheckedStateText(node, context, globalVariables);
    if (!TextUtils.isEmpty(nodeChecked)) {
      return nodeChecked;
    }

    // Traverse the child node checked state if the source node doesn't have node checked state
    // text.
    int childCount = node.getChildCount();
    for (int i = 0; i < childCount; i++) {
      AccessibilityNodeInfoCompat childNode = node.getChild(i);
      if (childNode != null) {
        nodeChecked = getNodeCheckedStateText(childNode, context, globalVariables);
        if (!TextUtils.isEmpty(nodeChecked)) {
          LogUtils.v(
              TAG,
              " getViewCheckStateText: child node index=%d  isChecked=%b",
              i,
              node.isChecked());
          return nodeChecked;
        }
      }
    }
    return "";
  }

  /** Returns the node checked state text of the input node. */
  public static CharSequence getNodeCheckedStateText(
      AccessibilityNodeInfoCompat node, Context context, GlobalVariables globalVariables) {
    if (node == null) {
      return "";
    }
    // If node is checkable, speak checked state depending on node type.
    // if stateDescription is set, the CONTENT_CHANGE_TYPE_STATE_DESCRIPTION event will
    // speak out the state description.
    CharSequence stateDescription =
        AccessibilityNodeFeedbackUtils.getNodeStateDescription(node, context, globalVariables);
    if (!node.isCheckable() || !TextUtils.isEmpty(stateDescription)) {
      return "";
    }

    int role = Role.getRole(node);
    boolean isChecked = node.isChecked();
    if (role == Role.ROLE_SWITCH || role == Role.ROLE_TOGGLE_BUTTON) {
      return isChecked
          ? context.getString(R.string.value_on)
          : context.getString(R.string.value_off);
    } else {
      return isChecked
          ? context.getString(R.string.value_checked)
          : context.getString(R.string.value_not_checked);
    }
  }

  private EventTypeViewClickedFeedbackRule() {}
}
