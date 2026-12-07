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
package io.github.aaron_gh.sandfly.screenreader.compositor.rule;

import static io.github.aaron_gh.sandfly.screenreader.compositor.Compositor.EVENT_ORIENTATION_LANDSCAPE;
import static io.github.aaron_gh.sandfly.screenreader.compositor.Compositor.EVENT_ORIENTATION_PORTRAIT;
import static io.github.aaron_gh.sandfly.screenreader.compositor.Compositor.EVENT_SPOKEN_FEEDBACK_DISABLED;
import static io.github.aaron_gh.sandfly.screenreader.compositor.Compositor.EVENT_SPOKEN_FEEDBACK_ON;
import static io.github.aaron_gh.sandfly.utils.output.SpeechController.QUEUE_MODE_UNINTERRUPTIBLE_BY_NEW_SPEECH;

import android.content.Context;
import io.github.aaron_gh.sandfly.screenreader.R;
import io.github.aaron_gh.sandfly.screenreader.soundthemes.EventSounds;
import io.github.aaron_gh.sandfly.screenreader.compositor.Compositor.HandleEventOptions;
import io.github.aaron_gh.sandfly.screenreader.compositor.EventFeedback;
import io.github.aaron_gh.sandfly.screenreader.compositor.SandFlyFeedbackProvider;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;

/**
 * Event feedback rules for service events. The service events are for notifying the system
 * configurations changed and TalkBack service state. These rules will provide the event feedback
 * output function by inputting the {@link HandleEventOptions} and outputting {@link EventFeedback}.
 *
 * <ul>
 *   <li>EVENT_SPOKEN_FEEDBACK_ON
 *   <li>EVENT_SPOKEN_FEEDBACK_DISABLED
 *   <li>EVENT_ORIENTATION_PORTRAIT
 *   <li>EVENT_ORIENTATION_LANDSCAPE
 * </ul>
 */
public final class ServiceStateChangedFeedbackRules {

  /**
   * Adds the feedback rules to the provided event feedback rules map. So {@link
   * SandFlyFeedbackProvider} can provide the event feedback by the rules.
   *
   * @param eventFeedbackRules the event feedback rules
   * @param context the parent context
   */
  public static void addFeedbackRules(
      Map<Integer, Function<HandleEventOptions, EventFeedback>> eventFeedbackRules,
      Context context) {

    eventFeedbackRules.put(
        EVENT_SPOKEN_FEEDBACK_ON,
        (eventOptions) ->
            EventFeedback.builder()
                .setTtsOutput(Optional.of(context.getString(R.string.sandfly_on)))
                .setEarcon(EventSounds.ifSet(R.id.sandfly_on))
                .setQueueMode(QUEUE_MODE_UNINTERRUPTIBLE_BY_NEW_SPEECH)
                .setForceFeedbackEvenIfAudioPlaybackActive(true)
                .setForceFeedbackEvenIfMicrophoneActive(true)
                .setForceFeedbackEvenIfSsbActive(true)
                .build());
    eventFeedbackRules.put(
        EVENT_SPOKEN_FEEDBACK_DISABLED,
        (eventOptions) ->
            EventFeedback.builder()
                .setTtsOutput(Optional.of(context.getString(R.string.sandfly_disabled)))
                .setQueueMode(QUEUE_MODE_UNINTERRUPTIBLE_BY_NEW_SPEECH)
                .setForceFeedbackEvenIfAudioPlaybackActive(true)
                .setForceFeedbackEvenIfMicrophoneActive(true)
                .setForceFeedbackEvenIfSsbActive(true)
                .build());

    eventFeedbackRules.put(
        EVENT_ORIENTATION_PORTRAIT,
        (eventOptions) ->
            EventFeedback.builder()
                .setTtsOutput(Optional.of(context.getString(R.string.orientation_portrait)))
                .setQueueMode(QUEUE_MODE_UNINTERRUPTIBLE_BY_NEW_SPEECH)
                .setForceFeedbackEvenIfAudioPlaybackActive(true)
                .setForceFeedbackEvenIfMicrophoneActive(true)
                .setForceFeedbackEvenIfSsbActive(true)
                .build());
    eventFeedbackRules.put(
        EVENT_ORIENTATION_LANDSCAPE,
        (eventOptions) ->
            EventFeedback.builder()
                .setTtsOutput(Optional.of(context.getString(R.string.orientation_landscape)))
                .setQueueMode(QUEUE_MODE_UNINTERRUPTIBLE_BY_NEW_SPEECH)
                .setForceFeedbackEvenIfAudioPlaybackActive(true)
                .setForceFeedbackEvenIfMicrophoneActive(true)
                .setForceFeedbackEvenIfSsbActive(true)
                .build());
  }

  private ServiceStateChangedFeedbackRules() {}
}
