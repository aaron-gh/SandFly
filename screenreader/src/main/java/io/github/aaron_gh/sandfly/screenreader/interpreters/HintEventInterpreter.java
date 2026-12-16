/*
 * Copyright (C) 2011 The Android Open Source Project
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

package io.github.aaron_gh.sandfly.screenreader.interpreters;

import static android.view.accessibility.AccessibilityEvent.TYPE_VIEW_FOCUSED;
import static io.github.aaron_gh.sandfly.utils.input.TextCursorTracker.NO_POSITION;
import static io.github.aaron_gh.sandfly.utils.input.TextEventInterpretation.SELECTION_MOVE_CURSOR_NO_SELECTION;
import static io.github.aaron_gh.sandfly.utils.input.TextEventInterpretation.TEXT_ADD;

import android.content.Context;
import android.view.accessibility.AccessibilityEvent;
import androidx.core.view.accessibility.AccessibilityEventCompat;
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat;
import io.github.aaron_gh.sandfly.screenreader.ActorState;
import io.github.aaron_gh.sandfly.screenreader.Interpretation;
import io.github.aaron_gh.sandfly.screenreader.Interpretation.ID.Value;
import io.github.aaron_gh.sandfly.screenreader.Pipeline;
import io.github.aaron_gh.sandfly.screenreader.compositor.EarlyFocusMatch;
import io.github.aaron_gh.sandfly.screenreader.compositor.EarlyFocusSpeech;
import io.github.aaron_gh.sandfly.screenreader.compositor.EventFilter;
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.record.FocusActionInfo;
import io.github.aaron_gh.sandfly.screenreader.utils.SandFlyFeatureSupport;
import io.github.aaron_gh.sandfly.utils.AccessibilityEventListener;
import io.github.aaron_gh.sandfly.utils.AccessibilityNodeInfoUtils;
import io.github.aaron_gh.sandfly.utils.FormFactorUtils;
import io.github.aaron_gh.sandfly.utils.Performance.EventId;
import io.github.aaron_gh.sandfly.utils.SpellChecker;
import io.github.aaron_gh.sandfly.utils.input.TextEventInterpretation;
import io.github.aaron_gh.sandfly.utils.input.TextEventInterpretation.TextEvent;
import java.util.function.BooleanSupplier;
import io.github.aaron_gh.sandfly.utils.input.TextEventInterpreter;
import io.github.aaron_gh.sandfly.utils.input.TextEventInterpreter.InterpretationConsumer;
import io.github.aaron_gh.sandfly.utils.AccessibilityNodeInfoUtils.SpellingSuggestion;
import com.google.common.collect.ImmutableList;
import org.checkerframework.checker.nullness.qual.Nullable;

/** Filters events that cause hints. */
public class HintEventInterpreter
    implements AccessibilityEventListener,
        InterpretationConsumer,
        EventFilter.EarlyFocusHintListener {

  ///////////////////////////////////////////////////////////////////////////////////////
  // Constants

  /** Event types that are handled by HintEventInterpreter. */
  private static final int MASK_EVENTS_HANDLED_BY_PROCESSOR_A11Y_HINTS =
      AccessibilityEvent.TYPE_VIEW_CLICKED
          | AccessibilityEvent.TYPE_TOUCH_INTERACTION_START
          | AccessibilityEvent.TYPE_VIEW_ACCESSIBILITY_FOCUSED
          | TYPE_VIEW_FOCUSED;

  ///////////////////////////////////////////////////////////////////////////////////////
  // Member data

  private final Context context;
  private ActorState actorState;
  private Pipeline.InterpretationReceiver pipelineInterpretationReceiver;
  // What was done early for focus events; null when focus is never spoken early.
  private @Nullable EarlyFocusSpeech earlyFocusSpeech;
  // The misspelled word the last spelling hint was for, while the cursor stays on it.
  private @Nullable String lastHintedTypo;
  // Whether Proofread is in the reading controls in use; spelling hints are off without it.
  private BooleanSupplier typoHintOn = () -> true;

  ///////////////////////////////////////////////////////////////////////////////////////
  // Construction

  public HintEventInterpreter(Context context) {
    this.context = context;
  }

  public void setActorState(ActorState actorState) {
    this.actorState = actorState;
  }

  public void setPipelineInterpretationReceiver(Pipeline.InterpretationReceiver pipeline) {
    this.pipelineInterpretationReceiver = pipeline;
  }

  public void setTypoHintOn(BooleanSupplier typoHintOn) {
    this.typoHintOn = typoHintOn;
  }

  public void setEarlyFocusSpeech(@Nullable EarlyFocusSpeech earlyFocusSpeech) {
    this.earlyFocusSpeech = earlyFocusSpeech;
  }

  ///////////////////////////////////////////////////////////////////////////////////////
  // Methods

  @Override
  public int getEventTypes() {
    return MASK_EVENTS_HANDLED_BY_PROCESSOR_A11Y_HINTS;
  }

  /**
   * Schedules the usage hint of {@code node} just before its focus is spoken early, so that the
   * hint waits for that utterance. The app's focus event for the node then schedules nothing.
   */
  @Override
  public void onEarlyFocusSpoken(
      AccessibilityNodeInfoCompat node, FocusActionInfo info, @Nullable EventId eventId) {
    if (skipsNodeHint(info)) {
      return;
    }
    pipelineInterpretationReceiver.input(
        eventId,
        /* event= */ null,
        Interpretation.HintableEvent.earlyFocus(
            node,
            info.forceFeedbackEvenIfAudioPlaybackActive(),
            info.forceFeedbackEvenIfMicrophoneActive()));
  }

  /** Cancels the hint {@link #onEarlyFocusSpoken} scheduled, as the focus was not spoken. */
  @Override
  public void onEarlyFocusNotSpoken(@Nullable EventId eventId) {
    pipelineInterpretationReceiver.input(
        eventId, /* event= */ null, Interpretation.HintableEvent.cancelFocusHint());
  }

  /** Whether focus set with {@code focusActionInfo} has no node hint. */
  private static boolean skipsNodeHint(@Nullable FocusActionInfo focusActionInfo) {
    if (focusActionInfo == null) {
      return false;
    }
    if (focusActionInfo.forceMuteFeedback) {
      return true;
    }
    // We don't announce node hints when navigating with micro granularity.
    return (focusActionInfo.navigationAction != null)
        && (focusActionInfo.navigationAction.originalNavigationGranularity != null)
        && focusActionInfo.navigationAction.originalNavigationGranularity.isMicroGranularity();
  }

  /** Filters out events that are not hintable, merging actor-state data with event. */
  @Override
  public void onAccessibilityEvent(AccessibilityEvent event, EventId eventId) {

    boolean forceFeedbackEvenIfAudioPlaybackActive = false;
    boolean forceFeedbackEvenIfMicrophoneActive = false;

    final int eventType = event.getEventType();
    if (eventType == TYPE_VIEW_FOCUSED) {
      if (FormFactorUtils.isAndroidTv()) {
        // On TV, we will always sync accessibility-focus to input-focus, so it is sufficient to
        // speak on TYPE_VIEW_ACCESSIBILITY_FOCUSED.
        return;
      }
      AccessibilityNodeInfoCompat source = AccessibilityNodeInfoUtils.toCompat(event.getSource());
      if (source == null) {
        return;
      }
    }

    // Schedule delayed hint for accessibility-focus event.
    if (eventType == AccessibilityEventCompat.TYPE_VIEW_ACCESSIBILITY_FOCUSED) {
      // Focus spoken early had its hint scheduled then, and a focus event older than focus spoken
      // early is not spoken, so neither schedules a hint. Asked before the speech of the event
      // forgets the node it matches.
      EarlyFocusMatch earlyFocus =
          (earlyFocusSpeech == null) ? EarlyFocusMatch.NONE : earlyFocusSpeech.match(event);
      if (earlyFocus == EarlyFocusMatch.SPOKEN || earlyFocus == EarlyFocusMatch.STALE) {
        return;
      }

      FocusActionInfo focusActionInfo =
          actorState.getFocusHistory().getFocusActionInfoFromEvent(event);
      if (skipsNodeHint(focusActionInfo)) {
        return;
      }

      AccessibilityNodeInfoCompat source = AccessibilityNodeInfoUtils.toCompat(event.getSource());
      forceFeedbackEvenIfAudioPlaybackActive =
          (focusActionInfo != null) && focusActionInfo.forceFeedbackEvenIfAudioPlaybackActive();
      forceFeedbackEvenIfMicrophoneActive =
          (focusActionInfo != null) && focusActionInfo.forceFeedbackEvenIfMicrophoneActive();

      if (source == null) {
        return;
      }
    }

    pipelineInterpretationReceiver.input(
        eventId,
        event,
        new Interpretation.HintableEvent(
            forceFeedbackEvenIfAudioPlaybackActive, forceFeedbackEvenIfMicrophoneActive));
  }

  /** Handles the interpreted text-change event. */
  @Override
  public void accept(TextEventInterpreter.Interpretation interpretation) {
    if (!SandFlyFeatureSupport.supportTextSuggestion() || !typoHintOn.getAsBoolean()) {
      lastHintedTypo = null;
      return;
    }

    TextEventInterpretation textEventInterpretation = interpretation.interpretation;
    AccessibilityNodeInfoCompat node =
        AccessibilityNodeInfoUtils.toCompat(interpretation.event.getSource());
    if (node == null || textEventInterpretation == null) {
      return;
    }

    @TextEvent int event = textEventInterpretation.getEvent();
    if (event == SELECTION_MOVE_CURSOR_NO_SELECTION
        || (event == TEXT_ADD && node.getTextSelectionStart() == node.getTextSelectionEnd())) {
      // Suggestion span may not be ready when receiving a TYPE_VIEW_TEXT_CHANGED event,
      // so spelling suggestion can’t extract in TextEventInterpreter.
      int currentCursorPosition = actorState.getEditState().getCurrentCursorPosition();
      if (event == TEXT_ADD) {
        // Don't actively perform spell check to avoid the increase of latency for typing.
        sendSpellingSuggestionHint(interpretation.eventId, node, currentCursorPosition, false);
      } else {
        // The spell checker can take 500 ms or more to answer, or not answer at all.
        SpellChecker.checkInBackground(
            context,
            node.getText(),
            () ->
                sendSpellingSuggestionHint(
                    interpretation.eventId, node, currentCursorPosition, true));
      }
    }
  }

  private void sendSpellingSuggestionHint(
      @Nullable EventId eventId,
      AccessibilityNodeInfoCompat node,
      int cursorPosition,
      boolean activeSpellCheck) {
    ImmutableList<SpellingSuggestion> suggestions =
        cursorPosition == NO_POSITION
            ? AccessibilityNodeInfoUtils.getSpellingSuggestions(context, node, activeSpellCheck)
            : AccessibilityNodeInfoUtils.getSpellingSuggestions(
                context, node, cursorPosition, activeSpellCheck);
    if (suggestions.isEmpty()) {
      lastHintedTypo = null;
      return;
    }

    // A field can report the same cursor position many times a second, such as SandFly's report
    // form. The hint and its sound are for reaching a misspelled word, once.
    SpellingSuggestion suggestion = suggestions.get(0);
    String typo = suggestion.start() + ":" + suggestion.end() + ":" + node.getText();
    if (typo.equals(lastHintedTypo)) {
      return;
    }
    lastHintedTypo = typo;

    // Sends a hint for spelling suggestion.
    pipelineInterpretationReceiver.input(
        eventId, new Interpretation.ID(Value.SPELLING_SUGGESTION_HINT));
  }
}
