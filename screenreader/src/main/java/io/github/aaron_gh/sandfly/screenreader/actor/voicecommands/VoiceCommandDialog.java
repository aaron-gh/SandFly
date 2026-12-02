/*
 * Copyright (C) 2018 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package io.github.aaron_gh.sandfly.screenreader.actor.voicecommands;

import static io.github.aaron_gh.sandfly.screenreader.Feedback.VoiceRecognition.Action.START_LISTENING;
import static io.github.aaron_gh.sandfly.utils.Performance.EVENT_ID_UNTRACKED;

import android.content.Context;
import android.content.DialogInterface;
import android.view.LayoutInflater;
import android.view.View;
import io.github.aaron_gh.sandfly.screenreader.Feedback;
import io.github.aaron_gh.sandfly.screenreader.Pipeline;
import io.github.aaron_gh.sandfly.screenreader.R;
import io.github.aaron_gh.sandfly.screenreader.dialog.FirstTimeUseDialog;

/** Displays first-time use dialog for voice commands. {@link SpeechRecognition} */
public class VoiceCommandDialog extends FirstTimeUseDialog {

  private final Pipeline.FeedbackReturner pipeline;

  public VoiceCommandDialog(Context context, Pipeline.FeedbackReturner pipeline) {
    super(
        context,
        /* showDialogPreference= */ R.string.pref_show_voice_command_dialog,
        /* dialogTitleResId= */ R.string.dialog_title_voice_commands,
        /* dialogMainMessageResId= */ R.string.dialog_message_voice_commands,
        /* checkboxTextResId= */ R.string.always_show_this_message_label);
    this.pipeline = pipeline;
    this.setMainMessage(
        context.getString(
            (R.string.dialog_message_voice_commands), context.getString(R.string.title_pref_help)));
    this.setPositiveButtonStringRes(R.string.start_voice_command);
  }

  @Override
  public void handleDialogClick(int buttonClicked) {
    super.handleDialogClick(buttonClicked);
    if (buttonClicked == DialogInterface.BUTTON_POSITIVE) {
      pipeline.returnFeedback(
          EVENT_ID_UNTRACKED, Feedback.voiceRecognition(START_LISTENING, /* checkDialog= */ false));
    }
  }

  @Override
  public View getCustomizedView(LayoutInflater inflater) {
    setMainMessage(
        context.getString(
            (R.string.dialog_message_voice_commands), context.getString(R.string.title_pref_help)));
    return super.getCustomizedView(inflater);
  }
}
