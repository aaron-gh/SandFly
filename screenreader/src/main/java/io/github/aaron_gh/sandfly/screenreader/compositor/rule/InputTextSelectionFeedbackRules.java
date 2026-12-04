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

import static io.github.aaron_gh.sandfly.screenreader.compositor.Compositor.EVENT_TYPE_INPUT_SELECTION_MOVE_CURSOR_NO_SELECTION;
import static io.github.aaron_gh.sandfly.screenreader.compositor.Compositor.EVENT_TYPE_INPUT_SELECTION_MOVE_CURSOR_SELECTION_CLEARED;
import static io.github.aaron_gh.sandfly.screenreader.compositor.Compositor.EVENT_TYPE_INPUT_SELECTION_MOVE_CURSOR_WITH_SELECTION;
import static io.github.aaron_gh.sandfly.screenreader.compositor.Compositor.EVENT_TYPE_INPUT_SELECTION_SELECT_ALL_WITH_KEYBOARD;
import static io.github.aaron_gh.sandfly.screenreader.compositor.Compositor.EVENT_TYPE_INPUT_SELECTION_TEXT_TRAVERSAL;
import static io.github.aaron_gh.sandfly.screenreader.compositor.Compositor.QUEUE_MODE_INTERRUPTIBLE_IF_LONG;
import static io.github.aaron_gh.sandfly.screenreader.compositor.Compositor.VERBOSE_UTTERANCE_THRESHOLD_CHARACTERS;
import static io.github.aaron_gh.sandfly.screenreader.compositor.CompositorUtils.refineInputText;
import static io.github.aaron_gh.sandfly.utils.output.SpeechController.QUEUE_MODE_INTERRUPT;
import static io.github.aaron_gh.sandfly.utils.output.SpeechController.QUEUE_MODE_INTERRUPT_AND_UNINTERRUPTIBLE_BY_NEW_SPEECH;

import android.content.Context;
import android.text.TextUtils;
import android.view.accessibility.AccessibilityEvent;
import io.github.aaron_gh.sandfly.screenreader.R;
import io.github.aaron_gh.sandfly.screenreader.compositor.AccessibilityInterpretationFeedbackUtils;
import io.github.aaron_gh.sandfly.screenreader.compositor.Compositor.HandleEventOptions;
import io.github.aaron_gh.sandfly.screenreader.compositor.CompositorUtils;
import io.github.aaron_gh.sandfly.screenreader.compositor.EventFeedback;
import io.github.aaron_gh.sandfly.screenreader.compositor.GlobalVariables;
import io.github.aaron_gh.sandfly.screenreader.eventprocessor.ProcessorPhoneticLetters;
import io.github.aaron_gh.sandfly.utils.AccessibilityEventUtils;
import io.github.aaron_gh.sandfly.utils.PackageManagerUtils;
import io.github.aaron_gh.sandfly.utils.PerformActionUtils;
import io.github.aaron_gh.sandfly.utils.SpannableUtils;
import io.github.aaron_gh.sandfly.utils.StringBuilderUtils;
import io.github.aaron_gh.sandfly.utils.input.TextEventInterpretation;
import io.github.aaron_gh.sandfly.utils.output.SpeechCleanupUtils;
import io.github.aaron_gh.sandfly.utils.output.SpeechController;
import io.github.aaron_gh.sandfly.libraries.utils.log.LogUtils;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import org.checkerframework.checker.nullness.qual.Nullable;

/**
 * Event feedback rules for the input text selection events, {@link TextEventInterpretation}.
 *
 * <p>These rules will provide the event feedback output function by inputting the {@link
 * HandleEventOptions} and outputting {@link EventFeedback}.
 *
 * <ul>
 *   Input text selection events with speech feedback.
 *   <li>EVENT_TYPE_INPUT_SELECTION_MOVE_CURSOR_NO_SELECTION,
 *   <li>EVENT_TYPE_INPUT_SELECTION_MOVE_CURSOR_WITH_SELECTION,
 *   <li>EVENT_TYPE_INPUT_SELECTION_MOVE_CURSOR_SELECTION_CLEARED,
 *   <li>EVENT_TYPE_INPUT_SELECTION_TEXT_TRAVERSAL,
 *   <li>EVENT_TYPE_INPUT_SELECTION_SELECT_ALL_WITH_KEYBOARD,
 * </ul>
 *
 * <ul>
 *   Input text selection events with no speech feedback.
 *   <li>EVENT_TYPE_INPUT_SELECTION_FOCUS_EDIT_TEXT,
 *   <li>EVENT_TYPE_INPUT_SELECTION_MOVE_CURSOR_TO_BEGINNING,
 *   <li>EVENT_TYPE_INPUT_SELECTION_MOVE_CURSOR_TO_END,
 *   <li>EVENT_TYPE_INPUT_SELECTION_CUT,
 *   <li>EVENT_TYPE_INPUT_SELECTION_PASTE,
 *   <li>EVENT_TYPE_INPUT_SELECTION_SELECT_ALL,
 * </ul>
 */
public final class InputTextSelectionFeedbackRules {

  private static final String TAG = "InputTextSelectionFeedbackRules";

  /**
   * Adds the feedback rules to the provided event feedback rules map. So {@link
   * SandFlyFeedbackProvider} can provide the event feedback by the rules.
   *
   * @param eventFeedbackRules the event feedback rules
   * @param context the parent context
   * @param globalVariables the global compositor variables
   * @param processorPhoneticLetters gives the phonetic word to say with or in place of a letter
   */
  public static void addFeedbackRules(
      Map<Integer, Function<HandleEventOptions, EventFeedback>> eventFeedbackRules,
      Context context,
      GlobalVariables globalVariables,
      ProcessorPhoneticLetters processorPhoneticLetters) {
    eventFeedbackRules.put(
        EVENT_TYPE_INPUT_SELECTION_MOVE_CURSOR_NO_SELECTION,
        eventOptions ->
            inputSelectionMoveCursorNoSelection(
                eventOptions, context, globalVariables, processorPhoneticLetters));
    eventFeedbackRules.put(
        EVENT_TYPE_INPUT_SELECTION_MOVE_CURSOR_WITH_SELECTION,
        eventOptions ->
            inputSelectionMoveCursorWithSelection(
                eventOptions, context, globalVariables, processorPhoneticLetters));
    eventFeedbackRules.put(
        EVENT_TYPE_INPUT_SELECTION_MOVE_CURSOR_SELECTION_CLEARED,
        eventOptions -> inputSelectionMoveCursorSelectionCleared(eventOptions, context));
    eventFeedbackRules.put(
        EVENT_TYPE_INPUT_SELECTION_TEXT_TRAVERSAL,
        (eventOptions) ->
            inputSelectionTextTraversal(
                eventOptions, context, globalVariables, processorPhoneticLetters));
    eventFeedbackRules.put(
        EVENT_TYPE_INPUT_SELECTION_SELECT_ALL_WITH_KEYBOARD,
        eventOptions ->
            inputSelectionSelectAllWithKeyboard(eventOptions, context, globalVariables));
  }

  private static EventFeedback inputSelectionMoveCursorNoSelection(
      HandleEventOptions eventOptions,
      Context context,
      GlobalVariables globalVariables,
      ProcessorPhoneticLetters processorPhoneticLetters) {
    CharSequence traversedText =
        AccessibilityInterpretationFeedbackUtils.getEventTraversedText(
            eventOptions.eventInterpretation, globalVariables.getUserPreferredLocale());
    CharSequence eventTraversedText =
        refineInputText(context, traversedText, globalVariables.getCountRepeatedSymbols());
    // A move by character through a field reaches Backtalk as this cursor move, and the traversal
    // event after it is dropped, so the phonetic word chosen with or in place of the letter goes in
    // here, as for inputSelectionTextTraversal.
    AccessibilityEvent event = eventOptions.eventObject;
    Optional<CharSequence> phoneticInPlaceOfLetter =
        (event != null && PerformActionUtils.isCharacterMoveAt(event.getEventTime()))
            ? processorPhoneticLetters.getPhoneticInPlaceOfLetter(
                PackageManagerUtils.isSandFlyPackage(event.getPackageName()),
                traversedText,
                /* typing= */ false)
            : Optional.empty();
    CharSequence textTraversedState;
    if (phoneticInPlaceOfLetter.isPresent()) {
      textTraversedState = phoneticInPlaceOfLetter.get();
    } else {
      textTraversedState =
          globalVariables.getGlobalSayCapital()
              ? CompositorUtils.prependCapital(eventTraversedText, context)
              : eventTraversedText;
    }
    String notificationTypeEdgeOfFieldState = "";
    if (eventOptions.eventObject.getToIndex() == 0) {
      notificationTypeEdgeOfFieldState =
          context.getString(R.string.notification_type_beginning_of_field);
    } else if (eventOptions.eventObject.getToIndex() == eventOptions.eventObject.getItemCount()) {
      notificationTypeEdgeOfFieldState = context.getString(R.string.notification_type_end_of_field);
    }

    CharSequence ttsOutput =
        CompositorUtils.joinCharSequences(textTraversedState, notificationTypeEdgeOfFieldState);

    LogUtils.v(
        TAG,
        StringBuilderUtils.joinFields(
            " ttsOutputRule= ",
            StringBuilderUtils.optionalText("textTraversedState", textTraversedState),
            StringBuilderUtils.optionalText(
                "notificationTypeEdgeOfFieldState", notificationTypeEdgeOfFieldState)));

    return EventFeedback.builder()
        .setTtsOutput(Optional.of(ttsOutput))
        .setQueueMode(QUEUE_MODE_INTERRUPTIBLE_IF_LONG)
        .setTtsAddToHistory(true)
        .setTtsClearQueueGroup(SpeechController.UTTERANCE_GROUP_TEXT_SELECTION)
        .setTtsInterruptSameGroup(true)
        .setForceFeedbackEvenIfAudioPlaybackActive(true)
        .setForceFeedbackEvenIfMicrophoneActive(true)
        .setForceFeedbackEvenIfSsbActive(true)
        .setInlineFormatting(true)
        .build();
  }

  private static EventFeedback inputSelectionMoveCursorWithSelection(
      HandleEventOptions eventOptions,
      Context context,
      GlobalVariables globalVariables,
      ProcessorPhoneticLetters processorPhoneticLetters) {
    TextEventInterpretation interpretation =
        AccessibilityInterpretationFeedbackUtils.safeTextInterpretation(
            eventOptions.eventInterpretation);
    CharSequence deselectedText =
        selectionText(
            eventOptions,
            interpretation.getDeselectedText(),
            context,
            globalVariables,
            processorPhoneticLetters);
    CharSequence textDeselectedState =
        TextUtils.isEmpty(deselectedText)
            ? ""
            : SpannableUtils.getSpannedFormattedString(
                context.getString(R.string.template_text_unselected), deselectedText);
    CharSequence selectedText =
        selectionText(
            eventOptions,
            interpretation.getSelectedText(),
            context,
            globalVariables,
            processorPhoneticLetters);
    CharSequence textSelectedState =
        TextUtils.isEmpty(selectedText)
            ? ""
            : SpannableUtils.getSpannedFormattedString(
                context.getString(R.string.template_text_selected), selectedText);

    CharSequence ttsOutput =
        CompositorUtils.joinCharSequences(textDeselectedState, textSelectedState);

    LogUtils.v(
        TAG,
        StringBuilderUtils.joinFields(
            " ttsOutputRule= ",
            StringBuilderUtils.optionalText("textDeselectedState", textDeselectedState),
            StringBuilderUtils.optionalText("textSelectedState", textSelectedState)));

    return EventFeedback.builder()
        .setTtsOutput(Optional.of(ttsOutput))
        .setQueueMode(QUEUE_MODE_INTERRUPTIBLE_IF_LONG)
        .setTtsClearQueueGroup(SpeechController.UTTERANCE_GROUP_TEXT_SELECTION)
        .setTtsInterruptSameGroup(true)
        .setForceFeedbackEvenIfAudioPlaybackActive(true)
        .setForceFeedbackEvenIfMicrophoneActive(true)
        .setForceFeedbackEvenIfSsbActive(true)
        .setInlineFormatting(true)
        .build();
  }

  /** What {@code text}, selected or deselected by the event, is said as, or "" without text. */
  private static CharSequence selectionText(
      HandleEventOptions eventOptions,
      @Nullable CharSequence text,
      Context context,
      GlobalVariables globalVariables,
      ProcessorPhoneticLetters processorPhoneticLetters) {
    AccessibilityEvent event = eventOptions.eventObject;
    return processorPhoneticLetters.getSelectionSpeech(
        event != null && PackageManagerUtils.isSandFlyPackage(event.getPackageName()),
        text,
        refineInputText(context, text, globalVariables.getCountRepeatedSymbols()),
        event != null && PerformActionUtils.isCharacterMoveAt(event.getEventTime()));
  }

  private static EventFeedback inputSelectionMoveCursorSelectionCleared(
      HandleEventOptions eventOptions, Context context) {
    String selectionClearedState = context.getString(R.string.notification_type_selection_cleared);
    CharSequence notificationTypeEdgeOfFieldState = "";
    if (eventOptions.eventObject.getToIndex() == 0) {
      notificationTypeEdgeOfFieldState =
          context.getString(R.string.notification_type_beginning_of_field);
    } else if (eventOptions.eventObject.getToIndex() == eventOptions.eventObject.getItemCount()) {
      notificationTypeEdgeOfFieldState = context.getString(R.string.notification_type_end_of_field);
    }

    CharSequence ttsOutput =
        CompositorUtils.joinCharSequences(selectionClearedState, notificationTypeEdgeOfFieldState);

    LogUtils.v(
        TAG,
        StringBuilderUtils.joinFields(
            " ttsOutputRule= ",
            StringBuilderUtils.optionalText("selectionClearedState", selectionClearedState),
            StringBuilderUtils.optionalText(
                "notificationTypeEdgeOfFieldState", notificationTypeEdgeOfFieldState)));

    return EventFeedback.builder()
        .setTtsOutput(Optional.of(ttsOutput))
        .setQueueMode(QUEUE_MODE_INTERRUPTIBLE_IF_LONG)
        .setTtsClearQueueGroup(SpeechController.UTTERANCE_GROUP_TEXT_SELECTION)
        .setTtsInterruptSameGroup(true)
        .setForceFeedbackEvenIfAudioPlaybackActive(true)
        .setForceFeedbackEvenIfMicrophoneActive(true)
        .setForceFeedbackEvenIfSsbActive(true)
        .build();
  }

  private static EventFeedback inputSelectionTextTraversal(
      HandleEventOptions eventOptions,
      Context context,
      GlobalVariables globalVariables,
      ProcessorPhoneticLetters processorPhoneticLetters) {
    CharSequence traversedText =
        AccessibilityInterpretationFeedbackUtils.getEventTraversedText(
            eventOptions.eventInterpretation, globalVariables.getUserPreferredLocale());
    CharSequence eventTraversedText =
        refineInputText(context, traversedText, globalVariables.getCountRepeatedSymbols());
    // The user can choose to hear the phonetic word with or in place of a letter they move over.
    // Traversal that Backtalk does itself has no event, and GranularityTraversal puts it in for that.
    AccessibilityEvent event = eventOptions.eventObject;
    Optional<CharSequence> phoneticInPlaceOfLetter =
        (event != null && AccessibilityEventUtils.isCharacterTraversalEvent(event))
            ? processorPhoneticLetters.getPhoneticInPlaceOfLetter(
                PackageManagerUtils.isSandFlyPackage(event.getPackageName()),
                traversedText,
                /* typing= */ false)
            : Optional.empty();
    CharSequence ttsOutput;
    if (phoneticInPlaceOfLetter.isPresent()) {
      ttsOutput = phoneticInPlaceOfLetter.get();
    } else {
      ttsOutput =
          globalVariables.getGlobalSayCapital()
              ? CompositorUtils.prependCapital(eventTraversedText, context)
              : eventTraversedText;
    }

    // According to TYPE_VIEW_TEXT_TRAVERSED_AT_MOVEMENT_GRANULARITY: Represents the event of
    // traversing the text of a view at a given movement granularity. At the same time, we set the
    // new feedback as uninterruptible when length is not too long
    int queueMode =
        (ttsOutput.length() <= VERBOSE_UTTERANCE_THRESHOLD_CHARACTERS)
            ? QUEUE_MODE_INTERRUPT_AND_UNINTERRUPTIBLE_BY_NEW_SPEECH
            : QUEUE_MODE_INTERRUPT;
    return EventFeedback.builder()
        .setTtsOutput(Optional.of(ttsOutput))
        .setQueueMode(queueMode)
        .setTtsAddToHistory(true)
        .setTtsClearQueueGroup(SpeechController.UTTERANCE_GROUP_TEXT_SELECTION)
        .setTtsInterruptSameGroup(true)
        .setAdvanceContinuousReading(true)
        .setTtsForceFeedback(true)
        .setForceFeedbackEvenIfAudioPlaybackActive(true)
        .setForceFeedbackEvenIfMicrophoneActive(true)
        .setForceFeedbackEvenIfSsbActive(true)
        .setInlineFormatting(true)
        .build();
  }

  private static EventFeedback inputSelectionSelectAllWithKeyboard(
      HandleEventOptions eventOptions, Context context, GlobalVariables globalVariables) {
    CharSequence textOrDescription =
        refineInputText(
            context,
            AccessibilityInterpretationFeedbackUtils.safeTextInterpretation(
                    eventOptions.eventInterpretation)
                .getTextOrDescription(),
            globalVariables.getCountRepeatedSymbols());
    // Announce selected text.
    CharSequence ttsOutput =
        SpannableUtils.getSpannedFormattedString(
            context.getString(R.string.template_announce_selected_text),
            SpeechCleanupUtils.shortenLongTextFeedback(context, textOrDescription));

    return EventFeedback.builder()
        .setTtsOutput(Optional.of(ttsOutput))
        .setQueueMode(QUEUE_MODE_INTERRUPTIBLE_IF_LONG)
        .setTtsAddToHistory(true)
        .setTtsClearQueueGroup(SpeechController.UTTERANCE_GROUP_TEXT_SELECTION)
        .setTtsInterruptSameGroup(true)
        .setForceFeedbackEvenIfAudioPlaybackActive(true)
        .setForceFeedbackEvenIfMicrophoneActive(true)
        .setForceFeedbackEvenIfSsbActive(true)
        .build();
  }

  private InputTextSelectionFeedbackRules() {}
}
