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

package com.google.android.accessibility.utils.output

import java.util.function.BooleanSupplier

/**
 * Which speech keeps the screen on while it plays, through the wake lock of
 * [FailoverTextToSpeech] and [com.google.android.accessibility.utils.KeepScreenOn].
 */
object SpeechScreenHold {
  /**
   * Whether speech of an item with [flags] in [utteranceGroup] keeps the screen on.
   * - No speech does while the screen is off.
   * - Items flagged [FeedbackItem.FLAG_NO_DEVICE_SLEEP], such as the focused item and image
   *   descriptions, do, also on the lock screen.
   * - Notification readouts don't.
   * - All other speech does while the phone is unlocked. [locked] is asked only then.
   */
  @JvmStatic
  fun keepsScreenOn(
    flags: Int,
    utteranceGroup: Int,
    screenOn: Boolean,
    locked: BooleanSupplier,
  ): Boolean =
    when {
      !screenOn -> false
      (flags and FeedbackItem.FLAG_NO_DEVICE_SLEEP) != 0 -> true
      utteranceGroup == SpeechController.UTTERANCE_GROUP_NOTIFICATIONS -> false
      else -> !locked.asBoolean
    }
}
