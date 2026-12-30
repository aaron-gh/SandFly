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

import static android.text.InputType.TYPE_NULL;
import static io.github.aaron_gh.sandfly.screenreader.compositor.AccessibilityNodeFeedbackUtils.updateAndGetErrorStateText;
import static io.github.aaron_gh.sandfly.screenreader.compositor.Compositor.EVENT_TYPE_INPUT_TEXT_ADD;
import static io.github.aaron_gh.sandfly.screenreader.compositor.Compositor.EVENT_TYPE_INPUT_TEXT_CLEAR;
import static io.github.aaron_gh.sandfly.screenreader.compositor.Compositor.EVENT_TYPE_INPUT_TEXT_REMOVE;
import static io.github.aaron_gh.sandfly.screenreader.compositor.Compositor.EVENT_TYPE_INPUT_TEXT_REPLACE;
import static io.github.aaron_gh.sandfly.screenreader.compositor.Compositor.QUEUE_MODE_INTERRUPTIBLE_IF_LONG;
import static io.github.aaron_gh.sandfly.screenreader.compositor.CompositorUtils.joinCharSequences;
import static io.github.aaron_gh.sandfly.screenreader.compositor.CompositorUtils.refineInputText;
import static io.github.aaron_gh.sandfly.utils.StringBuilderUtils.joinFields;
import static io.github.aaron_gh.sandfly.utils.StringBuilderUtils.optionalTag;
import static io.github.aaron_gh.sandfly.utils.StringBuilderUtils.optionalText;
import static io.github.aaron_gh.sandfly.utils.output.SpeechController.QUEUE_MODE_INTERRUPT;

import android.content.Context;
import android.text.TextUtils;
import android.text.style.SuggestionSpan;
import android.view.accessibility.AccessibilityEvent;
import io.github.aaron_gh.sandfly.screenreader.R;
import io.github.aaron_gh.sandfly.screenreader.compositor.AccessibilityInterpretationFeedbackUtils;
import io.github.aaron_gh.sandfly.screenreader.compositor.AccessibilityNodeFeedbackUtils;
import io.github.aaron_gh.sandfly.screenreader.compositor.AccessibilityNodeFeedbackUtils.ErrorInfo;
import io.github.aaron_gh.sandfly.screenreader.compositor.Compositor.HandleEventOptions;
import io.github.aaron_gh.sandfly.screenreader.compositor.CompositorUtils;
import io.github.aaron_gh.sandfly.screenreader.compositor.DeletedText;
import io.github.aaron_gh.sandfly.screenreader.compositor.EventFeedback;
import io.github.aaron_gh.sandfly.screenreader.compositor.GlobalVariables;
import io.github.aaron_gh.sandfly.screenreader.eventprocessor.ProcessorPhoneticLetters;
import io.github.aaron_gh.sandfly.screenreader.flags.FeatureFlagReader;
import io.github.aaron_gh.sandfly.screenreader.soundthemes.EventSounds;
import io.github.aaron_gh.sandfly.utils.AccessibilityNodeInfoUtils;
import io.github.aaron_gh.sandfly.utils.PackageManagerUtils;
import io.github.aaron_gh.sandfly.utils.SpannableUtils;
import io.github.aaron_gh.sandfly.utils.input.TextEventInterpretation;
import io.github.aaron_gh.sandfly.utils.output.LanguageSwitch;
import io.github.aaron_gh.sandfly.utils.output.SpeechCleanupUtils;
import io.github.aaron_gh.sandfly.utils.output.SpeechController;
import io.github.aaron_gh.sandfly.libraries.utils.log.LogUtils;
import com.google.common.collect.ImmutableList;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Event feedback rules for the input text events, {@link TextEventInterpretation}.
 *
 * <p>These rules will provide the event feedback output function by inputting the {@link
 * HandleEventOptions} and outputting {@link EventFeedback}.
 *
 * <ul>
 *   Input text events with speech feedback.
 *   <li>EVENT_TYPE_INPUT_TEXT_CLEAR,
 *   <li>EVENT_TYPE_INPUT_TEXT_REMOVE,
 *   <li>EVENT_TYPE_INPUT_TEXT_ADD,
 *   <li>EVENT_TYPE_INPUT_TEXT_REPLACE,
 * </ul>
 *
 * <ul>
 *   Input text events with no speech feedback.
 *   <li>EVENT_TYPE_INPUT_CHANGE_INVALID,
 *   <li>EVENT_TYPE_SET_TEXT_BY_ACTION,
 * </ul>
 */
public final class InputTextFeedbackRules {

  private static final String TAG = "InputTextFeedbackRules";

  private static final AtomicReference<ErrorInfo> lastAnnouncedErrorInfo =
      new AtomicReference<>(null);

  /**
   * Adds the feedback rules to the provided event feedback rules map. So {@link
   * SandFlyFeedbackProvider} can provide the event feedback by the rules.
   *
   * @param eventFeedbackRules the event feedback rules
   * @param context the parent context
   * @param globalVariables the global compositor variables
   * @param processorPhoneticLetters gives the phonetic word to say with or in place of a typed or
   *     deleted letter
   */
  public static void addFeedbackRules(
      Map<Integer, Function<HandleEventOptions, EventFeedback>> eventFeedbackRules,
      Context context,
      GlobalVariables globalVariables,
      ProcessorPhoneticLetters processorPhoneticLetters) {
    eventFeedbackRules.put(
        EVENT_TYPE_INPUT_TEXT_CLEAR,
        (eventOptions) -> inputTextClear(eventOptions, context, globalVariables));
    eventFeedbackRules.put(
        EVENT_TYPE_INPUT_TEXT_REMOVE,
        (eventOptions) ->
            inputTextRemove(eventOptions, context, globalVariables, processorPhoneticLetters));
    eventFeedbackRules.put(
        EVENT_TYPE_INPUT_TEXT_ADD,
        (eventOptions) ->
            inputTextAdd(eventOptions, context, globalVariables, processorPhoneticLetters));
    eventFeedbackRules.put(
        EVENT_TYPE_INPUT_TEXT_REPLACE,
        (eventOptions) -> inputTextReplace(eventOptions, context, globalVariables));
  }

  private static EventFeedback inputTextClear(
      HandleEventOptions eventOptions, Context context, GlobalVariables globalVariables) {
    AccessibilityEvent event = eventOptions.eventObject;
    boolean isCutAction =
        AccessibilityInterpretationFeedbackUtils.safeTextInterpretation(
                eventOptions.eventInterpretation)
            .getIsCutAction();
    // The clear text action says "Cleared text" itself, also in apps that send no text change.
    boolean isClearTextAction =
        AccessibilityInterpretationFeedbackUtils.safeTextInterpretation(
                eventOptions.eventInterpretation)
            .getIsClearTextAction();

    CharSequence beforeText =
        refineInputText(context, event.getBeforeText(), globalVariables.getCountRepeatedSymbols());
    CharSequence changedText =
        isCutAction
            ? FeatureFlagReader.reduceDuplicateTextCutFeedback(context)
                ? ""
                : joinCharSequences(
                    SpannableUtils.getSpannedFormattedString(
                        context.getString(R.string.template_text_cut), beforeText),
                    context.getString(R.string.value_text_cleared))
            : isClearTextAction ? "" : context.getString(R.string.value_text_cleared);
    CharSequence notifyErrorState =
        updateAndGetErrorStateText(eventOptions, context, lastAnnouncedErrorInfo);
    CharSequence ttsOutput = joinCharSequences(changedText, notifyErrorState);

    LogUtils.v(
        TAG,
        joinFields(
            " ttsOutputRule= ",
            optionalText("changedText", changedText),
            optionalText("notifyErrorState", notifyErrorState),
            optionalTag("isCutAction", isCutAction),
            optionalTag("isClearTextAction", isClearTextAction)));

    return EventFeedback.builder()
        .setTtsOutput(Optional.of(ttsOutput))
        .setQueueMode(QUEUE_MODE_INTERRUPTIBLE_IF_LONG)
        .setTtsAddToHistory(true)
        .setTtsClearQueueGroup(SpeechController.UTTERANCE_GROUP_TEXT_SELECTION)
        .setTtsInterruptSameGroup(true)
        .setForceFeedbackEvenIfAudioPlaybackActive(true)
        .setForceFeedbackEvenIfMicrophoneActive(true)
        .setForceFeedbackEvenIfSsbActive(false)
        .setCommandFeedback(isCutAction)
        .setKeyboardEcho(!isCutAction)
        .build();
  }

  private static EventFeedback inputTextRemove(
      HandleEventOptions eventOptions,
      Context context,
      GlobalVariables globalVariables,
      ProcessorPhoneticLetters processorPhoneticLetters) {
    TextEventInterpretation textEventInterpretation =
        AccessibilityInterpretationFeedbackUtils.safeTextInterpretation(
            eventOptions.eventInterpretation);
    boolean isCutAction = textEventInterpretation.getIsCutAction();
    // Deleted text is said in the language of SandFly's keyboard in use, as typed text is.
    CharSequence removedText =
        refineInputText(
            context,
            isCutAction
                ? textEventInterpretation.getRemovedText()
                : LanguageSwitch.markKeyboardLanguage(textEventInterpretation.getRemovedText()),
            globalVariables.getCountRepeatedSymbols());
    // The user can choose to hear the phonetic word with or in place of a letter they delete.
    AccessibilityEvent event = eventOptions.eventObject;
    Optional<CharSequence> phoneticInPlaceOfLetter =
        isCutAction
            ? Optional.empty()
            : processorPhoneticLetters.getPhoneticInPlaceOfLetter(
                event != null && PackageManagerUtils.isSandFlyPackage(event.getPackageName()),
                textEventInterpretation.getRemovedText(),
                /* typing= */ true);
    boolean pitchChanges = DeletedText.usesPitchChanges(context);
    CharSequence changedText =
        isCutAction
            ? FeatureFlagReader.reduceDuplicateTextCutFeedback(context)
                ? ""
                : SpannableUtils.getSpannedFormattedString(
                    context.getString(R.string.template_text_cut), removedText)
            : DeletedText.text(
                context, phoneticInPlaceOfLetter.orElse(removedText), pitchChanges);
    CharSequence notifyErrorState =
        updateAndGetErrorStateText(eventOptions, context, lastAnnouncedErrorInfo);
    CharSequence ttsOutput = joinCharSequences(changedText, notifyErrorState);

    // Check whether to hint that would interrupt the speaking feedback for WORD echoing when it's
    // not empty.
    int queueMode =
        TextUtils.isEmpty(textEventInterpretation.getInitialWord())
                && !textEventInterpretation.isPassword()
            ? QUEUE_MODE_INTERRUPT
            : QUEUE_MODE_INTERRUPTIBLE_IF_LONG;

    LogUtils.v(
        TAG,
        joinFields(
            " ttsOutputRule= ",
            optionalText("changedText", changedText),
            optionalText("notifyErrorState", notifyErrorState),
            optionalTag(" isCutAction", isCutAction),
            String.format(", queueMode=%s", queueMode)));

    return EventFeedback.builder()
        .setTtsOutput(Optional.of(ttsOutput))
        .setQueueMode(queueMode)
        .setTtsAddToHistory(true)
        .setTtsClearQueueGroup(SpeechController.UTTERANCE_GROUP_TEXT_SELECTION)
        .setTtsInterruptSameGroup(true)
        .setForceFeedbackEvenIfAudioPlaybackActive(true)
        .setForceFeedbackEvenIfMicrophoneActive(true)
        .setForceFeedbackEvenIfSsbActive(true)
        .setTtsPitch(isCutAction ? 1.2d : DeletedText.PITCH)
        .setCommandFeedback(isCutAction)
        .setKeyboardEcho(!isCutAction)
        .build();
  }

  /**
   * What is said for [addedText], typed into a field, when no word ends with it. [inSandFly] is
   * whether the field is in SandFly's own app.
   */
  public static CharSequence typedTextSpeech(
      Context context,
      GlobalVariables globalVariables,
      ProcessorPhoneticLetters processorPhoneticLetters,
      CharSequence addedText,
      boolean inSandFly) {
    // The user can choose to hear the phonetic word with or in place of a letter they type.
    Optional<CharSequence> phoneticInPlaceOfLetter =
        processorPhoneticLetters.getPhoneticInPlaceOfLetter(
            inSandFly, addedText, /* typing= */ true);
    if (phoneticInPlaceOfLetter.isPresent()) {
      return phoneticInPlaceOfLetter.get();
    }
    // Said in the language of SandFly's keyboard in use, where speech has a voice for it.
    CharSequence refined = refineInputText(context, LanguageSwitch.markKeyboardLanguage(addedText));
    return globalVariables.getGlobalSayCapital()
        ? CompositorUtils.prependCapital(refined, context)
        : refined;
  }

  private static EventFeedback inputTextAdd(
      HandleEventOptions eventOptions,
      Context context,
      GlobalVariables globalVariables,
      ProcessorPhoneticLetters processorPhoneticLetters) {
    StringBuilder logString = new StringBuilder();
    TextEventInterpretation textEventInterpretation =
        AccessibilityInterpretationFeedbackUtils.safeTextInterpretation(
            eventOptions.eventInterpretation);
    boolean isPasteAction = textEventInterpretation.getIsPasteAction();
    // A word typed is said in the language of SandFly's keyboard in use; pasted text isn't typed.
    CharSequence initialWord =
        refineInputText(
            context,
            isPasteAction
                ? textEventInterpretation.getInitialWord()
                : LanguageSwitch.markKeyboardLanguage(textEventInterpretation.getInitialWord()));
    CharSequence interpretationAddedText =
        refineInputText(context, textEventInterpretation.getAddedText());

    boolean isInitialWordEmpty = TextUtils.isEmpty(initialWord);

    logString
        .append(String.format(" isPasteAction=%b ", isPasteAction))
        .append(String.format(", isInitialWordEmpty=%b ", isInitialWordEmpty));

    CharSequence changedText;
    if (isPasteAction) {
      // The interpretationAddedText is empty if the echo-keyboard doesn't include characters, so
      // use initialWord instead
      CharSequence pastedText =
          globalVariables.getGlobalSayCapital()
              ? CompositorUtils.prependCapital(
                  TextUtils.isEmpty(interpretationAddedText)
                      ? initialWord
                      : interpretationAddedText,
                  context)
              : TextUtils.isEmpty(interpretationAddedText) ? initialWord : interpretationAddedText;
      CharSequence pastedTextAndHint =
          SpannableUtils.getSpannedFormattedString(
              context.getString(R.string.template_text_pasted), pastedText);
      if (globalVariables.isTypoHintOn()) {
        ImmutableList<SuggestionSpan> suggestionSpans =
            AccessibilityNodeInfoUtils.getSuggestionSpans(
                context,
                pastedText,
                eventOptions.sourceNode == null
                    ? TYPE_NULL
                    : eventOptions.sourceNode.getInputType());
        CharSequence hint = globalVariables.getTypoHint(suggestionSpans.size());
        if (!TextUtils.isEmpty(hint)) {
          pastedTextAndHint = joinCharSequences(pastedTextAndHint, hint);
        }
      }
      changedText = pastedTextAndHint;
    } else if (!isInitialWordEmpty) {
      changedText = initialWord;
    } else if (eventOptions.eventObject != null
        && EventSounds.typedPasswordSoundPlays(
            context, eventOptions.eventObject, textEventInterpretation.getAddedText())) {
      // The theme's sound of a typed password character plays in place of "bullet".
      changedText = "";
    } else {
      AccessibilityEvent event = eventOptions.eventObject;
      changedText =
          typedTextSpeech(
              context,
              globalVariables,
              processorPhoneticLetters,
              textEventInterpretation.getAddedText(),
              event != null && PackageManagerUtils.isSandFlyPackage(event.getPackageName()));
    }
    CharSequence notifyMaxLengthReachedState =
        AccessibilityNodeFeedbackUtils.notifyMaxLengthReachedStateText(
            eventOptions.sourceNode, context);
    CharSequence notifyErrorState =
        updateAndGetErrorStateText(eventOptions, context, lastAnnouncedErrorInfo);

    CharSequence ttsOutput =
        joinCharSequences(changedText, notifyMaxLengthReachedState, notifyErrorState);

    // Check whether to hint that would interrupt the speaking feedback for WORD echoing when it's
    // not empty.
    int queueMode =
        ((isPasteAction || isInitialWordEmpty) && !textEventInterpretation.isPassword())
            ? QUEUE_MODE_INTERRUPT
            : QUEUE_MODE_INTERRUPTIBLE_IF_LONG;

    LogUtils.v(
        TAG,
        logString
            .append("\n    ttsOutputRule= ")
            .append(String.format("changedText=%s", changedText))
            .append(String.format(", notifyMaxLengthReachedState=%s", notifyMaxLengthReachedState))
            .append(String.format(", notifyErrorState=%s", notifyErrorState))
            .append(String.format(", queueMode=%s", queueMode))
            .toString());

    return EventFeedback.builder()
        .setTtsOutput(Optional.of(ttsOutput))
        .setQueueMode(queueMode)
        .setTtsAddToHistory(true)
        .setTtsClearQueueGroup(SpeechController.UTTERANCE_GROUP_TEXT_SELECTION)
        .setTtsInterruptSameGroup(true)
        .setForceFeedbackEvenIfAudioPlaybackActive(true)
        .setForceFeedbackEvenIfMicrophoneActive(true)
        .setForceFeedbackEvenIfSsbActive(true)
        .setCommandFeedback(isPasteAction)
        .setKeyboardEcho(!isPasteAction)
        .build();
  }

  private static EventFeedback inputTextReplace(
      HandleEventOptions eventOptions, Context context, GlobalVariables globalVariables) {
    TextEventInterpretation textEventInterpretation =
        AccessibilityInterpretationFeedbackUtils.safeTextInterpretation(
            eventOptions.eventInterpretation);
    boolean isPasteAction =
        AccessibilityInterpretationFeedbackUtils.safeTextInterpretation(
                eventOptions.eventInterpretation)
            .getIsPasteAction();
    // A word replaced while typing, such as by a correction, is said in the language of SandFly's
    // keyboard in use.
    CharSequence addedText =
        refineInputText(
            context,
            isPasteAction
                ? textEventInterpretation.getAddedText()
                : LanguageSwitch.markKeyboardLanguage(textEventInterpretation.getAddedText()),
            globalVariables.getCountRepeatedSymbols());
    CharSequence removedText =
        refineInputText(
            context,
            isPasteAction
                ? textEventInterpretation.getRemovedText()
                : LanguageSwitch.markKeyboardLanguage(textEventInterpretation.getRemovedText()),
            globalVariables.getCountRepeatedSymbols());
    CharSequence changedText =
        SpannableUtils.getSpannedFormattedString(
            context.getString(R.string.template_text_replaced), addedText, removedText);
    CharSequence spellingTextAddedState = isPasteAction ? "" : spelling(addedText, context);
    CharSequence notifyMaxLengthReachedState =
        AccessibilityNodeFeedbackUtils.notifyMaxLengthReachedStateText(
            eventOptions.sourceNode, context);
    CharSequence notifyErrorState =
        updateAndGetErrorStateText(eventOptions, context, lastAnnouncedErrorInfo);

    CharSequence ttsOutput =
        joinCharSequences(
            changedText, spellingTextAddedState, notifyMaxLengthReachedState, notifyErrorState);

    LogUtils.v(
        TAG,
        joinFields(
            " ttsOutputRule= ",
            optionalText("changedText", changedText),
            optionalText("spellingTextAddedState", spellingTextAddedState),
            optionalText("notifyMaxLengthReachedState", notifyMaxLengthReachedState),
            optionalText("notifyErrorState", notifyErrorState)));

    return EventFeedback.builder()
        .setTtsOutput(Optional.of(ttsOutput))
        .setQueueMode(QUEUE_MODE_INTERRUPTIBLE_IF_LONG)
        .setTtsAddToHistory(true)
        .setTtsClearQueueGroup(SpeechController.UTTERANCE_GROUP_TEXT_SELECTION)
        .setTtsInterruptSameGroup(true)
        .setForceFeedbackEvenIfAudioPlaybackActive(true)
        .setForceFeedbackEvenIfMicrophoneActive(true)
        .setForceFeedbackEvenIfSsbActive(true)
        .setTtsPitch(1.2d)
        .setCommandFeedback(isPasteAction)
        .setKeyboardEcho(!isPasteAction)
        .build();
  }

  /** Returns the text for feedback spelling the words. */
  public static CharSequence spelling(CharSequence word, Context context) {
    if (word.length() <= 1) {
      return "";
    }
    return Stream.of(word)
        .map(c -> SpeechCleanupUtils.cleanUp(context, c))
        .collect(Collectors.joining());
  }

  private InputTextFeedbackRules() {}
}
