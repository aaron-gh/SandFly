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

package io.github.aaron_gh.sandfly.screenreader.actor

import androidx.core.view.accessibility.AccessibilityNodeInfoCompat.RangeInfoCompat
import java.math.BigDecimal
import java.math.MathContext
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToLong

/**
 * The steps of Slider step (GitHub #281): the value a slider is set to with ACTION_SET_PROGRESS
 * instead of the app's own step, and the checks of the slider's range, which comes from the app.
 *
 * - [STEP_APP], the default: the app's step, with ACTION_SCROLL_FORWARD and ACTION_SCROLL_BACKWARD.
 * - [STEP_PERCENT]: 1% of the range. On a range of whole numbers the step is a whole number, at
 *   least 1.
 * - [STEP_SMALLEST]: 1 on a range of whole numbers. Apps don't say the step of other ranges, so
 *   those use 1% of the range.
 *
 * A step goes to the next multiple of the step from the minimum, so that values off the steps, such
 * as one set by touch, move onto them. Values stay within the range.
 */
object SliderSteps {
  const val STEP_APP = "app"
  const val STEP_PERCENT = "percent"
  const val STEP_SMALLEST = "smallest"

  /** The most steps that one adjustment takes while skipping steps that don't change the value. */
  const val MAX_SKIPPED_STEPS = 200

  /** The most characters taken from a typed value. */
  const val MAX_TYPED_LENGTH = 32

  /** The percentage of a whole range. */
  const val PERCENT = 100.0

  /** The percent sign, the Arabic percent sign, and the small and full-width percent signs. */
  private const val PERCENT_SIGNS = "%\u066a\ufe6a\uff05"

  /** Room for float rounding when a value is compared with the steps. */
  private const val EPSILON = 1e-6

  /**
   * Whether a range of this [type] from [min] to [max] with the value [current] can be stepped and
   * set: a known type, finite values, and [max] above [min]. The current value may be outside the
   * range.
   */
  @JvmStatic
  fun isValidRange(type: Int, min: Float, max: Float, current: Float): Boolean {
    if (
      type != RangeInfoCompat.RANGE_TYPE_INT &&
        type != RangeInfoCompat.RANGE_TYPE_FLOAT &&
        type != RangeInfoCompat.RANGE_TYPE_PERCENT
    ) {
      return false
    }
    if (!min.isFinite() || !max.isFinite() || !current.isFinite()) return false
    val span = max.toDouble() - min.toDouble()
    if (!(span > 0) || !span.isFinite()) return false
    // A range of whole numbers needs a whole number in it.
    return type != RangeInfoCompat.RANGE_TYPE_INT || ceil(min.toDouble()) <= floor(max.toDouble())
  }

  /** Whether [mode] is one of SandFly's steps rather than the app's. */
  @JvmStatic fun isOwnStep(mode: String?): Boolean = mode == STEP_PERCENT || mode == STEP_SMALLEST

  /** The step of [mode] on a range from [min] to [max], or 0 for the app's step. */
  @JvmStatic
  fun step(mode: String?, type: Int, min: Float, max: Float): Double {
    val span = max.toDouble() - min.toDouble()
    if (!(span > 0) || !span.isFinite()) return 0.0
    val whole = type == RangeInfoCompat.RANGE_TYPE_INT
    return when (mode) {
      STEP_PERCENT -> if (whole) max(1.0, (span / 100).roundToLong().toDouble()) else span / 100
      STEP_SMALLEST -> if (whole) 1.0 else span / 100
      else -> 0.0
    }
  }

  /**
   * The value one step of [mode] up ([increase]) or down from [current], or null when there is
   * none: the app's step is in use, the range is not valid, the value is at the end of the range, or
   * the step is too small to change a float of this size.
   */
  @JvmStatic
  fun next(mode: String?, type: Int, min: Float, max: Float, current: Float, increase: Boolean): Float? {
    if (!isOwnStep(mode) || !isValidRange(type, min, max, current)) return null
    val step = step(mode, type, min, max)
    if (!(step > 0) || !step.isFinite()) return null
    val low = min.toDouble()
    val high = max.toDouble()
    val position = (current.toDouble().coerceIn(low, high) - low) / step
    val index = if (increase) floor(position + EPSILON) + 1 else ceil(position - EPSILON) - 1
    var target = (low + index * step).coerceIn(low, high)
    if (type == RangeInfoCompat.RANGE_TYPE_INT) {
      target = Math.round(target).toDouble().coerceIn(ceil(low), floor(high))
    }
    val result = target.toFloat()
    if (!result.isFinite()) return null
    val moves = if (increase) result > current else result < current
    return if (moves) result else null
  }

  /**
   * The most further steps taken while skipping steps that don't change the value: the number of
   * steps of [mode] in the range, and [MAX_SKIPPED_STEPS] at most and for the app's step.
   */
  @JvmStatic
  fun skipLimit(mode: String?, type: Int, min: Float, max: Float): Int {
    val step = step(mode, type, min, max)
    if (!(step > 0) || !step.isFinite()) return MAX_SKIPPED_STEPS
    val steps = ceil((max.toDouble() - min.toDouble()) / step)
    return if (steps.isFinite()) min(steps, MAX_SKIPPED_STEPS.toDouble()).toInt() else MAX_SKIPPED_STEPS
  }

  /** Whether [current] is at or past the end of the range in the direction of [increase]. */
  @JvmStatic
  fun isAtEnd(min: Float, max: Float, current: Float, increase: Boolean): Boolean =
    if (increase) current >= max else current <= min

  /**
   * The value that SandFly speaks for a slider, compared before and after a step: the state
   * description where the app sets one, otherwise the text, otherwise the current value of the range.
   * The content description is left out: it is usually the slider's name, which stays the same.
   */
  @JvmStatic
  fun spokenValue(stateDescription: CharSequence?, text: CharSequence?, current: Float): String =
    when {
      !stateDescription.isNullOrEmpty() -> "s:$stateDescription"
      !text.isNullOrEmpty() -> "t:$text"
      else -> "c:$current"
    }

  /**
   * The value typed in Enter value, or null when it isn't a number in the range from [min] to [max].
   * A comma is taken as a decimal point. On a range of whole numbers the value is rounded.
   */
  @JvmStatic
  fun parseTyped(typed: CharSequence?, type: Int, min: Float, max: Float): Float? {
    if (typed == null || typed.length > MAX_TYPED_LENGTH) return null
    if (!isValidRange(type, min, max, min)) return null
    val number = typed.toString().trim().replace(',', '.').toDoubleOrNull() ?: return null
    if (!number.isFinite()) return null
    val value =
      if (type == RangeInfoCompat.RANGE_TYPE_INT) Math.round(number).toDouble() else number
    if (value < min.toDouble() - EPSILON || value > max.toDouble() + EPSILON) return null
    return value.coerceIn(min.toDouble(), max.toDouble()).toFloat()
  }

  /**
   * The whole percentage that [spoken], the slider's state description, text or content
   * description, says for a slider at [current] in the range from [min] to [max], or null when
   * Enter value takes the slider's own value. Apps that speak a slider as a percentage say its
   * position in the range: Android's SeekBar says "30%" for 5 from 0 to 15 or for 0.3 from 0 to 1,
   * and Jetpack Compose sliders say "30 percent". Such a number counts when it is within 1 of the
   * position, as rounding leaves it, and [spoken] has a percent sign or [percentWord] or "percent";
   * on a fraction from 0 to 1 the number alone counts. A number closer to [current] than to the
   * position is the value, not a percentage, as on a slider from 25 to 100 that says its value as a
   * percentage; so is one equally close to both, unless [spoken] has a percent mark and the range
   * ends below 100. Sliders of a range of percentages, and from 0 to 100, take their value.
   */
  @JvmStatic
  fun spokenPercent(
    type: Int,
    min: Float,
    max: Float,
    current: Float,
    spoken: CharSequence?,
    percentWord: CharSequence?,
  ): Long? {
    if (type == RangeInfoCompat.RANGE_TYPE_PERCENT || !isValidRange(type, min, max, current)) {
      return null
    }
    if (spoken.isNullOrEmpty() || (min == 0f && max == PERCENT.toFloat())) return null
    val fraction = type == RangeInfoCompat.RANGE_TYPE_FLOAT && min == 0f && max == 1f
    val marked = hasPercentMark(spoken, percentWord)
    if (!marked && !fraction) return null
    val position = positionPercent(min, max, current)
    val numbers = wholeNumbers(spoken)
    val percent = numbers.minByOrNull { Math.abs(it - position) } ?: return null
    val fromPercent = Math.abs(percent - position)
    if (fromPercent >= 1) return null
    val fromValue = Math.abs(percent - current.toDouble())
    if (fromValue < fromPercent - EPSILON) return null
    if (fromValue <= fromPercent + EPSILON && !(marked && max < PERCENT)) return null
    return percent
  }

  /** The position of [current] from [min] to [max], as a percentage from 0 to 100. */
  @JvmStatic
  fun positionPercent(min: Float, max: Float, current: Float): Double {
    val low = min.toDouble()
    val span = max.toDouble() - low
    if (!(span > 0) || !span.isFinite()) return 0.0
    return ((current.toDouble() - low) / span * PERCENT).coerceIn(0.0, PERCENT)
  }

  /**
   * The value from [min] to [max] at [percent] of the range, as Enter value sets it for a slider
   * spoken as a percentage: rounded on a range of whole numbers.
   */
  @JvmStatic
  fun valueAtPercent(percent: Double, type: Int, min: Float, max: Float): Float {
    val low = min.toDouble()
    val high = max.toDouble()
    var value = (low + percent.coerceIn(0.0, PERCENT) / PERCENT * (high - low)).coerceIn(low, high)
    if (type == RangeInfoCompat.RANGE_TYPE_INT) {
      value = Math.round(value).toDouble().coerceIn(ceil(low), floor(high))
    }
    return value.toFloat()
  }

  /**
   * The value of the slider for a percentage typed in Enter value, with decimals or without, or
   * null when it isn't a number from 0 to 100: see [valueAtPercent].
   */
  @JvmStatic
  fun parseTypedPercent(typed: CharSequence?, type: Int, min: Float, max: Float): Float? {
    if (!isValidRange(type, min, max, min)) return null
    val percent =
      parseTyped(typed, RangeInfoCompat.RANGE_TYPE_FLOAT, 0f, PERCENT.toFloat()) ?: return null
    return valueAtPercent(percent.toDouble(), type, min, max)
  }

  private fun hasPercentMark(text: CharSequence, percentWord: CharSequence?): Boolean {
    if (text.any { it in PERCENT_SIGNS }) return true
    val lower = text.toString().lowercase()
    if (lower.contains("percent")) return true
    val word = percentWord?.toString()?.trim()?.lowercase()
    return !word.isNullOrEmpty() && lower.contains(word)
  }

  /** The whole numbers written in [text], in any script's digits, with at most 18 digits each. */
  private fun wholeNumbers(text: CharSequence): Set<Long> {
    val numbers = HashSet<Long>()
    var number = 0L
    var digits = 0
    for (i in 0..text.length) {
      val digit = if (i < text.length) Character.digit(text[i], 10) else -1
      if (digit >= 0) {
        if (digits < 18) number = number * 10 + digit
        digits++
      } else if (digits > 0) {
        if (digits <= 18) numbers += number
        number = 0
        digits = 0
      }
    }
    return numbers
  }

  /**
   * [value] as shown in Enter value: whole numbers without decimals, others with six significant
   * digits at most, and no grouping, so that the text can be typed back.
   */
  @JvmStatic
  fun format(value: Float, type: Int): String {
    if (!value.isFinite()) return ""
    val number = value.toDouble()
    if (Math.abs(number) < 1e15 && (type == RangeInfoCompat.RANGE_TYPE_INT || number == floor(number))) {
      return Math.round(number).toString()
    }
    return BigDecimal(number).round(MathContext(6)).stripTrailingZeros().toPlainString()
  }
}
