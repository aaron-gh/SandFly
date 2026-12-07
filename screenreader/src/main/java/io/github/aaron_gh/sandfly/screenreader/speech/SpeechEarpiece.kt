/*
 * Copyright 2026 SandFly contributors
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

package io.github.aaron_gh.sandfly.screenreader.speech

import android.content.Context
import android.content.SharedPreferences
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.utils.output.FailoverTextToSpeech

/**
 * The Speech on earpiece command: switches Audio output > Volume control for speech to Call
 * volume, earpiece, and back to the volume chosen before. The speech engine applies the volume
 * when the setting changes.
 */
object SpeechEarpiece {

  /** The volume chosen before the command switched speech to the earpiece. Not a user setting. */
  const val PREF_STREAM_BEFORE_EARPIECE = "pref_speech_stream_before_earpiece"

  /**
   * Switches speech to the call volume on the earpiece, or back from it to the volume chosen
   * before, the accessibility volume if that is unknown. Returns the volume now chosen, one of
   * [FailoverTextToSpeech.STREAM_VALUES].
   */
  @JvmStatic
  fun toggle(prefs: SharedPreferences): String {
    val current = FailoverTextToSpeech.chosenSpeechStream(prefs)
    val editor = prefs.edit()
    val next =
      if (current == FailoverTextToSpeech.STREAM_VALUE_CALL) {
        editor.remove(PREF_STREAM_BEFORE_EARPIECE)
        prefs
          .getString(PREF_STREAM_BEFORE_EARPIECE, null)
          ?.takeIf {
            it in FailoverTextToSpeech.STREAM_VALUES && it != FailoverTextToSpeech.STREAM_VALUE_CALL
          } ?: FailoverTextToSpeech.STREAM_VALUE_ACCESSIBILITY
      } else {
        editor.putString(PREF_STREAM_BEFORE_EARPIECE, current)
        FailoverTextToSpeech.STREAM_VALUE_CALL
      }
    editor.putString(FailoverTextToSpeech.PREF_SPEECH_STREAM_KEY, next).apply()
    return next
  }

  /** Returns the name of [stream], as Volume control for speech shows it. */
  @JvmStatic
  fun streamName(context: Context, stream: String): String {
    val names = context.resources.getStringArray(R.array.pref_speech_stream_entries)
    val index = FailoverTextToSpeech.STREAM_VALUES.indexOf(stream)
    return names[if (index < 0) 0 else index]
  }
}
