/*
 * Copyright 2020 Google Inc.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package io.github.aaron_gh.sandfly.braille.common.translate;

import static io.github.aaron_gh.sandfly.braille.common.ImeConnection.AnnounceType.SILENCE;

import android.content.Context;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.ExtractedText;
import android.view.inputmethod.ExtractedTextRequest;
import android.view.inputmethod.InputConnection;
import io.github.aaron_gh.sandfly.braille.common.BrailleCommonUtils;
import io.github.aaron_gh.sandfly.braille.common.ImeConnection;
import io.github.aaron_gh.sandfly.braille.common.R;
import io.github.aaron_gh.sandfly.braille.common.TalkBackSpeaker;
import io.github.aaron_gh.sandfly.braille.common.TalkBackSpeaker.AnnounceType;
import io.github.aaron_gh.sandfly.utils.output.SpeechCleanupUtils;

/** Utils for translation of Braille. */
public class EditBufferUtils {
  public static final int NO_CURSOR = -1;

  /** Determines whether emit single characters feedback. */
  public static boolean shouldEmitPerCharacterFeedback(ImeConnection imeConnection) {
    return imeConnection.announceType != SILENCE
        || !BrailleCommonUtils.isTextField(imeConnection.editorInfo);
  }

  /** Returns cursor position of the edit field. */
  public static int getCursorPosition(InputConnection inputConnection) {
    return BrailleCommonUtils.getTextSelection(inputConnection).end;
  }

  /** Returns whether the edit field is multi-line. */
  public static boolean isMultiLineField(int inputType) {
    final int mask =
        EditorInfo.TYPE_TEXT_FLAG_MULTI_LINE | EditorInfo.TYPE_TEXT_FLAG_IME_MULTI_LINE;
    // Consider this a multiline field if it is multiline in the main
    // text field, and not multiline only in the ime fullscreen mode.
    return ((inputType & mask) == EditorInfo.TYPE_TEXT_FLAG_MULTI_LINE);
  }

  /** Returns the text displayed in the text field. */
  public static String getTextFieldText(InputConnection inputConnection) {
    ExtractedText extractedText = inputConnection.getExtractedText(new ExtractedTextRequest(), 0);
    if (extractedText != null && extractedText.text != null) {
      return extractedText.text.toString();
    }
    return "";
  }

  /** Speaks cleaned up text. */
  public static void speak(Context context, TalkBackSpeaker talkBackSpeaker, String text) {
    String speakText = SpeechCleanupUtils.cleanUp(context, text).toString();
    talkBackSpeaker.speak(speakText, AnnounceType.INTERRUPT);
  }

  /** Speaks cleaned up deleted text. */
  public static void speakDelete(Context context, TalkBackSpeaker talkBackSpeaker, String text) {
    String speakText = SpeechCleanupUtils.cleanUp(context, text).toString();
    talkBackSpeaker.speak(
        context.getString(R.string.read_out_deleted, speakText), AnnounceType.INTERRUPT);
  }

  private EditBufferUtils() {}
}
