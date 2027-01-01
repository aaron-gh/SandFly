package io.github.aaron_gh.sandfly.screenreader.braille;

import android.os.Bundle;
import android.os.SystemClock;
import android.text.TextUtils;
import androidx.annotation.Nullable;
import io.github.aaron_gh.sandfly.braille.interfaces.SandFlyForBrailleCommon;
import io.github.aaron_gh.sandfly.screenreader.Feedback;
import io.github.aaron_gh.sandfly.screenreader.Pipeline;
import io.github.aaron_gh.sandfly.screenreader.R;
import io.github.aaron_gh.sandfly.screenreader.SandFlyService;
import io.github.aaron_gh.sandfly.screenreader.compositor.GlobalVariables;
import io.github.aaron_gh.sandfly.screenreader.compositor.rule.InputTextFeedbackRules;
import io.github.aaron_gh.sandfly.screenreader.eventprocessor.ProcessorPhoneticLetters;
import io.github.aaron_gh.sandfly.screenreader.soundthemes.EventSounds;
import io.github.aaron_gh.sandfly.utils.Performance;
import io.github.aaron_gh.sandfly.utils.input.CursorGranularity;
import io.github.aaron_gh.sandfly.utils.input.SpokenTyping;
import io.github.aaron_gh.sandfly.utils.output.FailoverTextToSpeech.SpeechParam;
import io.github.aaron_gh.sandfly.utils.output.FeedbackController;
import io.github.aaron_gh.sandfly.utils.output.FeedbackItem;
import io.github.aaron_gh.sandfly.utils.output.SpeechCleanupUtils;
import io.github.aaron_gh.sandfly.utils.output.SpeechController;
import io.github.aaron_gh.sandfly.utils.output.SpeechController.SpeakOptions;

/** Implements TalkBack functionalities exposed to BrailleCommon. */
public class SandFlyForBrailleCommonImpl implements SandFlyForBrailleCommon {
  private final Pipeline.FeedbackReturner feedbackReturner;
  private final SandFlyService service;
  private final SpokenTyping spokenTyping;

  public SandFlyForBrailleCommonImpl(
      SandFlyService sandFlyService,
      Pipeline.FeedbackReturner feedbackReturner,
      SpokenTyping spokenTyping) {
    this.service = sandFlyService;
    this.feedbackReturner = feedbackReturner;
    this.spokenTyping = spokenTyping;
  }

  @Override
  public void speak(CharSequence textToSpeak, int delayMs, SpeakOptions speakOptions) {
    feedbackReturner.returnFeedback(
        Performance.EVENT_ID_UNTRACKED,
        Feedback.speech(textToSpeak, speakOptions).setDelayMs(delayMs));
  }

  @Override
  public void speakTyped(CharSequence text) {
    CharSequence say = typedSpeech(text);
    if (TextUtils.isEmpty(say)) {
      return;
    }
    spokenTyping.record(text, SystemClock.uptimeMillis());
    sayTyped(say);
  }

  @Override
  public void speakTypedReplacement(CharSequence before, CharSequence after, CharSequence typed) {
    // Recorded whether or not the typed text is said, as with character echo off.
    spokenTyping.recordReplacement(before, after, SystemClock.uptimeMillis());
    CharSequence say = typedSpeech(typed);
    if (!TextUtils.isEmpty(say)) {
      sayTyped(say);
    }
  }

  /** What is said for [text] as the keyboard echo of typed text, or null. */
  @Nullable
  private CharSequence typedSpeech(CharSequence text) {
    GlobalVariables globalVariables = service.getGlobalVariables();
    ProcessorPhoneticLetters phoneticLetters = service.getProcessorPhoneticLetters();
    if (TextUtils.isEmpty(text) || globalVariables == null || phoneticLetters == null) {
      return null;
    }
    // Said as the keyboard echo of typed text is, in InputTextFeedbackRules and the Compositor.
    return SpeechCleanupUtils.cleanUp(
        service,
        InputTextFeedbackRules.typedTextSpeech(
            service, globalVariables, phoneticLetters, text, /* inSandFly= */ false));
  }

  private void sayTyped(CharSequence say) {
    Bundle params = new Bundle();
    params.putFloat(SpeechParam.PITCH, 1.0f);
    SpeakOptions options =
        SpeakOptions.create()
            .setQueueMode(SpeechController.QUEUE_MODE_INTERRUPT)
            .setSpeechParams(params)
            .setUtteranceGroup(SpeechController.UTTERANCE_GROUP_TEXT_SELECTION)
            .setFlags(
                FeedbackItem.FLAG_FORCE_FEEDBACK_EVEN_IF_AUDIO_PLAYBACK_ACTIVE
                    | FeedbackItem.FLAG_FORCE_FEEDBACK_EVEN_IF_MICROPHONE_ACTIVE
                    | FeedbackItem.FLAG_FORCE_FEEDBACK_EVEN_IF_SSB_ACTIVE
                    | FeedbackItem.FLAG_KEYBOARD_ECHO
                    | FeedbackItem.FLAG_CLEAR_QUEUED_UTTERANCES_WITH_SAME_UTTERANCE_GROUP
                    | FeedbackItem.FLAG_INTERRUPT_CURRENT_UTTERANCE_WITH_SAME_UTTERANCE_GROUP);
    feedbackReturner.returnFeedback(Performance.EVENT_ID_UNTRACKED, Feedback.speech(say, options));
  }

  @Override
  public void playInsertionPointMovedSound() {
    // A sound the theme gives to moving by character plays in place of the insertion point sound,
    // as for a move by character in CursorGranularityManager.
    int sound = EventSounds.moveSound(CursorGranularity.CHARACTER);
    feedbackReturner.returnFeedback(
        Performance.EVENT_ID_UNTRACKED,
        Feedback.sound(sound != 0 ? sound : R.raw.insertion_point_moved));
  }

  @Override
  public FeedbackController getFeedBackController() {
    return service.getFeedbackController();
  }
}
