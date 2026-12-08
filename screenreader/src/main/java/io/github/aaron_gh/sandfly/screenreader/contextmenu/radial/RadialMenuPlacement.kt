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

package io.github.aaron_gh.sandfly.screenreader.contextmenu.radial

/** Where the middle of the circle menu goes, along one axis of the menu's window. */
internal object RadialMenuPlacement {

  /**
   * Returns the middle of the circle along an axis of [size] pixels. The circle goes at [touch], the
   * point the menu was opened from, moved as little as needed to keep [radius] pixels clear of
   * [insetStart] and [insetEnd], the system bars and display cutout at the two ends of the axis.
   * Without a touch, or where the circle does not fit between the insets, it goes in the middle of
   * the axis.
   */
  fun centre(touch: Float?, size: Float, insetStart: Float, insetEnd: Float, radius: Float): Float {
    val middle = size / 2f
    if (touch == null || touch.isNaN()) {
      return middle
    }
    val min = insetStart + radius
    val max = size - insetEnd - radius
    if (min > max) {
      return middle
    }
    return touch.coerceIn(min, max)
  }
}
