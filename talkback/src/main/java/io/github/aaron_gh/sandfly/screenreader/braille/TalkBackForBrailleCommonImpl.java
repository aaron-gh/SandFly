package com.google.android.accessibility.talkback.braille;

import android.os.Bundle;
import android.os.SystemClock;
import android.text.TextUtils;
import com.google.android.accessibility.braille.interfaces.TalkBackForBrailleCommon;
import com.google.android.accessibility.talkback.Feedback;
import com.google.android.accessibility.talkback.Pipeline;
import com.google.android.accessibility.talkback.TalkBackService;
import com.google.android.accessibility.talkback.compositor.GlobalVariables;
import com.google.android.accessibility.talkback.compositor.rule.InputTextFeedbackRules;
import com.google.android.accessibility.talkback.eventprocessor.ProcessorPhoneticLetters;
import com.google.android.accessibility.utils.Performance;
import com.google.android.accessibility.utils.input.SpokenTyping;
import com.google.android.accessibility.utils.output.FailoverTextToSpeech.SpeechParam;
import com.google.android.accessibility.utils.output.FeedbackController;
import com.google.android.accessibility.utils.output.FeedbackItem;
import com.google.android.accessibility.utils.output.SpeechCleanupUtils;
import com.google.android.accessibility.utils.output.SpeechController;
import com.google.android.accessibility.utils.output.SpeechController.SpeakOptions;

/** Implements TalkBack functionalities exposed to BrailleCommon. */
public class TalkBackForBrailleCommonImpl implements TalkBackForBrailleCommon {
  private final Pipeline.FeedbackReturner feedbackReturner;
  private final TalkBackService service;
  private final SpokenTyping spokenTyping;

  public TalkBackForBrailleCommonImpl(
      TalkBackService talkBackService,
      Pipeline.FeedbackReturner feedbackReturner,
      SpokenTyping spokenTyping) {
    this.service = talkBackService;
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
    GlobalVariables globalVariables = service.getGlobalVariables();
    ProcessorPhoneticLetters phoneticLetters = service.getProcessorPhoneticLetters();
    if (TextUtils.isEmpty(text) || globalVariables == null || phoneticLetters == null) {
      return;
    }
    // Said as the keyboard echo of typed text is, in InputTextFeedbackRules and the Compositor.
    CharSequence say =
        SpeechCleanupUtils.cleanUp(
            service,
            InputTextFeedbackRules.typedTextSpeech(
                service, globalVariables, phoneticLetters, text, /* inTalkBack= */ false));
    if (TextUtils.isEmpty(say)) {
      return;
    }
    spokenTyping.record(text, SystemClock.uptimeMillis());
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
                    | FeedbackItem.FLAG_CLEAR_QUEUED_UTTERANCES_WITH_SAME_UTTERANCE_GROUP
                    | FeedbackItem.FLAG_INTERRUPT_CURRENT_UTTERANCE_WITH_SAME_UTTERANCE_GROUP);
    feedbackReturner.returnFeedback(Performance.EVENT_ID_UNTRACKED, Feedback.speech(say, options));
  }

  @Override
  public FeedbackController getFeedBackController() {
    return service.getFeedbackController();
  }
}
