/*
 * Copyright 2026 Backtalk contributors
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

package com.google.android.accessibility.talkback.pause

import android.view.KeyEvent

/** [ResumeKey.presses] of a long press. */
private const val LONG = -1

/**
 * The volume key press that resumes SandFly while it is paused, from the Volume key press to
 * resume setting: a double or triple press, or a long press, of volume up or volume down, or none.
 * [value] is the stored setting value.
 */
enum class ResumeKey(val value: String, val keyCode: Int, val presses: Int) {
  VOLUME_DOWN_TRIPLE("VOLUME_DOWN_TRIPLE", KeyEvent.KEYCODE_VOLUME_DOWN, 3),
  VOLUME_DOWN_DOUBLE("VOLUME_DOWN_DOUBLE", KeyEvent.KEYCODE_VOLUME_DOWN, 2),
  VOLUME_DOWN_LONG("VOLUME_DOWN_LONG", KeyEvent.KEYCODE_VOLUME_DOWN, LONG),
  VOLUME_UP_TRIPLE("VOLUME_UP_TRIPLE", KeyEvent.KEYCODE_VOLUME_UP, 3),
  VOLUME_UP_DOUBLE("VOLUME_UP_DOUBLE", KeyEvent.KEYCODE_VOLUME_UP, 2),
  VOLUME_UP_LONG("VOLUME_UP_LONG", KeyEvent.KEYCODE_VOLUME_UP, LONG),
  NONE("NONE", KeyEvent.KEYCODE_UNKNOWN, 0);

  val isLongPress: Boolean
    get() = presses == LONG

  /** Whether a press of [keyCode] can resume SandFly; never for [NONE]. */
  fun matches(keyCode: Int): Boolean = this != NONE && keyCode == this.keyCode

  companion object {
    /** The choice stored as [value], or the default, three presses of volume down. */
    @JvmStatic
    fun from(value: String?): ResumeKey =
      entries.firstOrNull { it.value == value } ?: VOLUME_DOWN_TRIPLE

    /** Whether [keyCode] is volume up or volume down, the only keys a choice can match. */
    @JvmStatic
    fun isVolumeKey(keyCode: Int): Boolean =
      keyCode == KeyEvent.KEYCODE_VOLUME_UP || keyCode == KeyEvent.KEYCODE_VOLUME_DOWN
  }
}

/**
 * Detects a series of exactly [presses] quick presses of a key, so that pressing a volume key more
 * times to change the volume doesn't count. Each press must come within [maxGapMs] of the one
 * before; the series ends when no press follows within [maxGapMs].
 */
class MultiPressDetector(val maxGapMs: Long) {
  private var count = 0
  private var lastPressTime = 0L

  /**
   * Records a key press at [time], in milliseconds. Returns true when it is press number [presses]
   * of a quick series: the series counts if no further press follows within [maxGapMs]. A further
   * press returns false, and the series goes on counting.
   */
  fun onPress(time: Long, presses: Int): Boolean {
    count = if (count > 0 && time - lastPressTime in 0..maxGapMs) count + 1 else 1
    lastPressTime = time
    return presses > 0 && count == presses
  }

  fun reset() {
    count = 0
  }
}
