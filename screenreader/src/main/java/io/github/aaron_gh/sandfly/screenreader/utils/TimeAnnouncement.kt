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

package io.github.aaron_gh.sandfly.screenreader.utils

import android.content.Context
import android.content.SharedPreferences
import androidx.annotation.VisibleForTesting
import io.github.aaron_gh.sandfly.screenreader.Feedback
import io.github.aaron_gh.sandfly.screenreader.individualfeedback.FeedbackItem
import io.github.aaron_gh.sandfly.screenreader.individualfeedback.IndividualFeedbackSettings

/**
 * What the Speak current date and time command says and plays: the text before the time, the time
 * and date, the text after it, and the sound chosen for it.
 */
object TimeAnnouncement {
  const val PREF_TEXT_BEFORE = "pref_time_text_before"
  const val PREF_TEXT_AFTER = "pref_time_text_after"

  /** The resource name of the sound played with the time; empty for none. */
  const val PREF_SOUND = "pref_time_sound"

  /** The command's feedback for [time], the current time and date. */
  @JvmStatic
  fun feedback(context: Context, prefs: SharedPreferences, time: CharSequence): Feedback.Part.Builder {
    val speech =
      Feedback.requestedSpeech(
        text(prefs.getString(PREF_TEXT_BEFORE, null), time, prefs.getString(PREF_TEXT_AFTER, null))
      )
    val sound = soundId(context, prefs.getString(PREF_SOUND, null))
    return if (sound != 0) speech.sound(sound) else speech
  }

  /** [time] with [before] and [after] around it, each left out when blank. */
  @VisibleForTesting
  @JvmStatic
  fun text(before: String?, time: CharSequence, after: String?): CharSequence {
    val parts = listOfNotNull(before?.trim(), time, after?.trim()).filter { it.isNotEmpty() }
    return if (parts.size == 1) parts[0] else parts.joinToString(" ")
  }

  /** The sounds there are to choose from: SandFly's sounds that have a file of their own. */
  @JvmStatic
  fun soundChoices(context: Context): List<FeedbackItem> =
    IndividualFeedbackSettings.SOUNDS.filter { soundId(context, it.resourceNames.first()) != 0 }

  /** The raw resource of the sound named [name], or 0 for none. */
  private fun soundId(context: Context, name: String?): Int =
    if (name.isNullOrEmpty()) 0
    else context.resources.getIdentifier(name, "raw", context.packageName)
}
