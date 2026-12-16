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
package io.github.aaron_gh.sandfly.screenreader.compositor

import android.content.Context
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils
import io.github.aaron_gh.sandfly.utils.SpannableUtils

/**
 * What is said for deleted text. With Use pitch changes on, the text alone at [PITCH]; otherwise
 * "[text] deleted", since speech ignores pitch then.
 */
object DeletedText {
  /** The pitch of deleted text, a multiple of the speech pitch. */
  const val PITCH = 0.75f

  /** Whether Use pitch changes is on. */
  @JvmStatic
  fun usesPitchChanges(context: Context): Boolean =
    SharedPreferencesUtils.getSharedPreferences(context)
      .getBoolean(
        context.getString(R.string.pref_intonation_key),
        context.resources.getBoolean(R.bool.pref_intonation_default),
      )

  /** What is said for [deleted], with Use pitch changes on when [pitchChanges]. */
  @JvmStatic
  fun text(context: Context, deleted: CharSequence, pitchChanges: Boolean): CharSequence =
    if (pitchChanges) {
      deleted
    } else {
      SpannableUtils.getSpannedFormattedString(
        context.getString(R.string.template_text_removed),
        deleted,
      )
    }
}
