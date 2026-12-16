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

import androidx.core.view.accessibility.AccessibilityNodeInfoCompat.RangeInfoCompat.RANGE_TYPE_FLOAT
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat.RangeInfoCompat.RANGE_TYPE_INT
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat.RangeInfoCompat.RANGE_TYPE_PERCENT
import io.github.aaron_gh.sandfly.screenreader.actor.SliderSteps.STEP_APP
import io.github.aaron_gh.sandfly.screenreader.actor.SliderSteps.STEP_PERCENT
import io.github.aaron_gh.sandfly.screenreader.actor.SliderSteps.STEP_SMALLEST
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** GitHub #281: Slider step, Skip steps that don't change the value, and Enter value. */
class SliderStepsTest {

  @Test
  fun appStepIsLeftToTheApp() {
    assertFalse(SliderSteps.isOwnStep(STEP_APP))
    assertFalse(SliderSteps.isOwnStep(null))
    assertFalse(SliderSteps.isOwnStep("something else"))
    assertNull(SliderSteps.next(STEP_APP, RANGE_TYPE_INT, 0f, 100f, 50f, true))
    assertEquals(0.0, SliderSteps.step(STEP_APP, RANGE_TYPE_INT, 0f, 100f), 0.0)
  }

  @Test
  fun smallestStepOfWholeNumbersIsOne() {
    assertEquals(51f, SliderSteps.next(STEP_SMALLEST, RANGE_TYPE_INT, 0f, 100f, 50f, true))
    assertEquals(49f, SliderSteps.next(STEP_SMALLEST, RANGE_TYPE_INT, 0f, 100f, 50f, false))
    assertEquals(161f, SliderSteps.next(STEP_SMALLEST, RANGE_TYPE_INT, 0f, 1000f, 160f, true))
    assertEquals(-4f, SliderSteps.next(STEP_SMALLEST, RANGE_TYPE_INT, -10f, 10f, -5f, true))
  }

  @Test
  fun smallestStepWithoutWholeNumbersIsOnePercent() {
    assertEquals(0.51f, SliderSteps.next(STEP_SMALLEST, RANGE_TYPE_FLOAT, 0f, 1f, 0.5f, true)!!, 1e-6f)
    assertEquals(51f, SliderSteps.next(STEP_SMALLEST, RANGE_TYPE_PERCENT, 0f, 100f, 50f, true))
  }

  @Test
  fun percentStepOfWholeNumbersIsAWholeNumber() {
    // 1% of 1000 is 10.
    assertEquals(170f, SliderSteps.next(STEP_PERCENT, RANGE_TYPE_INT, 0f, 1000f, 160f, true))
    // 1% of 10 is less than 1, so the step is 1.
    assertEquals(6f, SliderSteps.next(STEP_PERCENT, RANGE_TYPE_INT, 0f, 10f, 5f, true))
    // 1% of 255 rounds to 3.
    assertEquals(3.0, SliderSteps.step(STEP_PERCENT, RANGE_TYPE_INT, 0f, 255f), 0.0)
    assertEquals(0.02f, SliderSteps.next(STEP_PERCENT, RANGE_TYPE_FLOAT, 0f, 2f, 0f, true)!!, 1e-6f)
  }

  @Test
  fun valuesOffTheStepsMoveOntoThem() {
    assertEquals(170f, SliderSteps.next(STEP_PERCENT, RANGE_TYPE_INT, 0f, 1000f, 163f, true))
    assertEquals(160f, SliderSteps.next(STEP_PERCENT, RANGE_TYPE_INT, 0f, 1000f, 163f, false))
    assertEquals(34f, SliderSteps.next(STEP_PERCENT, RANGE_TYPE_FLOAT, 0f, 100f, 33.3f, true))
    assertEquals(33f, SliderSteps.next(STEP_PERCENT, RANGE_TYPE_FLOAT, 0f, 100f, 33.3f, false))
  }

  @Test
  fun stepsStayInTheRange() {
    assertNull(SliderSteps.next(STEP_SMALLEST, RANGE_TYPE_INT, 0f, 100f, 100f, true))
    assertNull(SliderSteps.next(STEP_SMALLEST, RANGE_TYPE_INT, 0f, 100f, 0f, false))
    assertEquals(100f, SliderSteps.next(STEP_PERCENT, RANGE_TYPE_INT, 0f, 1000f, 99.5f, true))
    assertEquals(1000f, SliderSteps.next(STEP_PERCENT, RANGE_TYPE_INT, 0f, 1000f, 995f, true))
    assertEquals(1f, SliderSteps.next(STEP_PERCENT, RANGE_TYPE_FLOAT, 0f, 1f, 0.995f, true))
    // A current value outside the range comes back into it, or is left to the app.
    assertEquals(1f, SliderSteps.next(STEP_SMALLEST, RANGE_TYPE_INT, 0f, 100f, -20f, true))
    assertNull(SliderSteps.next(STEP_SMALLEST, RANGE_TYPE_INT, 0f, 100f, 150f, true))
    assertEquals(99f, SliderSteps.next(STEP_SMALLEST, RANGE_TYPE_INT, 0f, 100f, 150f, false))
  }

  @Test
  fun invalidRangesAreLeftToTheApp() {
    assertFalse(SliderSteps.isValidRange(RANGE_TYPE_INT, 100f, 0f, 50f))
    assertFalse(SliderSteps.isValidRange(RANGE_TYPE_INT, 5f, 5f, 5f))
    assertFalse(SliderSteps.isValidRange(RANGE_TYPE_FLOAT, Float.NaN, 1f, 0.5f))
    assertFalse(SliderSteps.isValidRange(RANGE_TYPE_FLOAT, 0f, Float.POSITIVE_INFINITY, 0.5f))
    assertFalse(SliderSteps.isValidRange(RANGE_TYPE_FLOAT, 0f, 1f, Float.NaN))
    assertFalse(SliderSteps.isValidRange(3, 0f, 1f, 0.5f))
    // No whole number between the ends.
    assertFalse(SliderSteps.isValidRange(RANGE_TYPE_INT, 0.2f, 0.8f, 0.5f))
    assertTrue(SliderSteps.isValidRange(RANGE_TYPE_FLOAT, -Float.MAX_VALUE, Float.MAX_VALUE, 0f))
    assertNull(SliderSteps.next(STEP_SMALLEST, RANGE_TYPE_INT, 100f, 0f, 50f, true))
    assertNull(SliderSteps.next(STEP_SMALLEST, RANGE_TYPE_INT, 0.2f, 0.8f, 0.5f, true))
    assertNull(SliderSteps.next(STEP_SMALLEST, RANGE_TYPE_FLOAT, 0f, 1f, Float.NaN, true))
  }

  @Test
  fun hugeRangesStayFinite() {
    val up = SliderSteps.next(STEP_PERCENT, RANGE_TYPE_FLOAT, -Float.MAX_VALUE, Float.MAX_VALUE, 0f, true)
    assertTrue(up != null && up.isFinite() && up > 0f)
    // A step of 1 is lost in a float this large, so the app's step is used.
    assertNull(SliderSteps.next(STEP_SMALLEST, RANGE_TYPE_INT, 0f, 1e12f, 5e11f, true))
    assertEquals(SliderSteps.MAX_SKIPPED_STEPS, SliderSteps.skipLimit(STEP_SMALLEST, RANGE_TYPE_INT, 0f, 1e12f))
  }

  @Test
  fun skipLimitIsTheStepsOfTheRangeAtMost200() {
    assertEquals(100, SliderSteps.skipLimit(STEP_SMALLEST, RANGE_TYPE_INT, 0f, 100f))
    assertEquals(10, SliderSteps.skipLimit(STEP_SMALLEST, RANGE_TYPE_INT, 0f, 10f))
    assertEquals(100, SliderSteps.skipLimit(STEP_PERCENT, RANGE_TYPE_FLOAT, 0f, 1f))
    assertEquals(200, SliderSteps.skipLimit(STEP_SMALLEST, RANGE_TYPE_INT, 0f, 1000f))
    assertEquals(200, SliderSteps.skipLimit(STEP_APP, RANGE_TYPE_INT, 0f, 100f))
    assertEquals(200, SliderSteps.skipLimit(STEP_SMALLEST, RANGE_TYPE_INT, 10f, 0f))
  }

  @Test
  fun atEndInTheDirectionOfTheStep() {
    assertTrue(SliderSteps.isAtEnd(0f, 100f, 100f, true))
    assertFalse(SliderSteps.isAtEnd(0f, 100f, 100f, false))
    assertTrue(SliderSteps.isAtEnd(0f, 100f, 0f, false))
    assertFalse(SliderSteps.isAtEnd(0f, 100f, 50f, true))
  }

  @Test
  fun spokenValueIsTheStateDescriptionThenTextThenCurrent() {
    assertEquals(
      SliderSteps.spokenValue("160 ml", "x", 1f),
      SliderSteps.spokenValue("160 ml", "y", 2f),
    )
    assertNotEquals(
      SliderSteps.spokenValue("160 ml", null, 1f),
      SliderSteps.spokenValue("165 ml", null, 1f),
    )
    assertEquals(SliderSteps.spokenValue("", "Strong", 1f), SliderSteps.spokenValue(null, "Strong", 2f))
    assertNotEquals(SliderSteps.spokenValue(null, null, 1f), SliderSteps.spokenValue(null, null, 2f))
  }

  @Test
  fun typedValuesMustBeNumbersInTheRange() {
    assertEquals(160f, SliderSteps.parseTyped(" 160 ", RANGE_TYPE_INT, 0f, 1000f))
    assertEquals(161f, SliderSteps.parseTyped("160.6", RANGE_TYPE_INT, 0f, 1000f))
    assertEquals(0.5f, SliderSteps.parseTyped("0,5", RANGE_TYPE_FLOAT, 0f, 1f))
    assertEquals(-3f, SliderSteps.parseTyped("-3", RANGE_TYPE_FLOAT, -10f, 10f))
    assertNull(SliderSteps.parseTyped("1001", RANGE_TYPE_INT, 0f, 1000f))
    assertNull(SliderSteps.parseTyped("-1", RANGE_TYPE_INT, 0f, 1000f))
    assertNull(SliderSteps.parseTyped("", RANGE_TYPE_INT, 0f, 1000f))
    assertNull(SliderSteps.parseTyped("abc", RANGE_TYPE_INT, 0f, 1000f))
    assertNull(SliderSteps.parseTyped("NaN", RANGE_TYPE_FLOAT, 0f, 1f))
    assertNull(SliderSteps.parseTyped("Infinity", RANGE_TYPE_FLOAT, 0f, 1f))
    assertNull(SliderSteps.parseTyped("1".repeat(40), RANGE_TYPE_FLOAT, 0f, Float.MAX_VALUE))
    assertNull(SliderSteps.parseTyped("5", RANGE_TYPE_INT, 10f, 0f))
  }

  @Test
  fun formatsValuesSoThatTheyCanBeTypedBack() {
    assertEquals("160", SliderSteps.format(160f, RANGE_TYPE_INT))
    assertEquals("100", SliderSteps.format(100f, RANGE_TYPE_FLOAT))
    assertEquals("0.5", SliderSteps.format(0.5f, RANGE_TYPE_FLOAT))
    assertEquals("-2.25", SliderSteps.format(-2.25f, RANGE_TYPE_FLOAT))
    assertEquals(0.1f, SliderSteps.parseTyped(SliderSteps.format(0.1f, RANGE_TYPE_FLOAT), RANGE_TYPE_FLOAT, 0f, 1f))
    assertEquals("", SliderSteps.format(Float.NaN, RANGE_TYPE_FLOAT))
  }

  @Test
  fun fractionSpokenAsPercentageIsTypedAsPercentage() {
    // Jetpack Compose's state description of a slider from 0 to 1.
    assertEquals(30L, percent(RANGE_TYPE_FLOAT, 0f, 1f, 0.3f, "30 percent."))
    assertEquals(13L, percent(RANGE_TYPE_FLOAT, 0f, 1f, 0.125f, "13%"))
    assertEquals(100L, percent(RANGE_TYPE_FLOAT, 0f, 1f, 1f, "100 percent."))
    assertEquals(0L, percent(RANGE_TYPE_FLOAT, 0f, 1f, 0f, "0 percent."))
    // The number alone, on a fraction.
    assertEquals(30L, percent(RANGE_TYPE_FLOAT, 0f, 1f, 0.3f, "30"))
    // Arabic-Indic digits and the Arabic percent sign.
    assertEquals(30L, percent(RANGE_TYPE_FLOAT, 0f, 1f, 0.3f, "\u0663\u0660\u066a"))
    // The percent word of the language.
    assertEquals(30L, SliderSteps.spokenPercent(RANGE_TYPE_FLOAT, 0f, 1f, 0.3f, "30 Prozent", "Prozent"))
  }

  @Test
  fun anyRangeSpokenAsPositionIsTypedAsPercentage() {
    // Android's SeekBar says its position: SandFly's Speech volume slider ran from 0 to 75.
    assertEquals(100L, percent(RANGE_TYPE_INT, 0f, 75f, 75f, "100%"))
    assertEquals(0L, percent(RANGE_TYPE_INT, 0f, 75f, 0f, "0%"))
    // A volume slider from 0 to 15 at 5 says 33%.
    assertEquals(33L, percent(RANGE_TYPE_INT, 0f, 15f, 5f, "33%"))
    // Compose rounds up to 1 and down to 99 near the ends.
    assertEquals(1L, percent(RANGE_TYPE_INT, 0f, 1000f, 2f, "1 percent."))
    assertEquals(99L, percent(RANGE_TYPE_INT, 0f, 1000f, 998f, "99 percent."))
    // Other numbers in the text.
    assertEquals(33L, percent(RANGE_TYPE_INT, 0f, 15f, 5f, "5 of 15, 33%"))
    assertEquals(50L, percent(RANGE_TYPE_INT, -10f, 10f, 0f, "50%"))
  }

  @Test
  fun otherSlidersAreTypedAsTheirValue() {
    assertNull(percent(RANGE_TYPE_FLOAT, 0f, 1f, 0.3f, "0.3"))
    assertNull(percent(RANGE_TYPE_FLOAT, 0f, 1f, 0f, "0"))
    assertNull(percent(RANGE_TYPE_FLOAT, 0f, 1f, 0.3f, null))
    assertNull(percent(RANGE_TYPE_FLOAT, 0f, 100f, 30f, "30 percent."))
    assertNull(percent(RANGE_TYPE_PERCENT, 0f, 100f, 30f, "30 percent."))
    assertNull(percent(RANGE_TYPE_FLOAT, 0f, 1f, 0.3f, "Medium"))
    // A number without a percent sign on a range other than a fraction.
    assertNull(percent(RANGE_TYPE_INT, 0f, 10f, 3f, "30 minutes"))
    // A percentage that is the value: a slider from 25 to 100, Speech volume and Vibration
    // strength from 1.
    assertNull(percent(RANGE_TYPE_INT, 25f, 100f, 100f, "100%"))
    assertNull(percent(RANGE_TYPE_INT, 25f, 100f, 50f, "50%"))
    assertNull(percent(RANGE_TYPE_INT, 25f, 100f, 25f, "25%"))
    assertNull(percent(RANGE_TYPE_INT, 1f, 100f, 50f, "50 percent"))
    // A zoom from 0 to 200 percent at 1 percent.
    assertNull(percent(RANGE_TYPE_INT, 0f, 200f, 1f, "1%"))
    // A number far from the position.
    assertNull(percent(RANGE_TYPE_INT, 0f, 15f, 5f, "50%"))
  }

  @Test
  fun typedPercentageIsTheValueAtThatPositionInTheRange() {
    assertEquals(0.3f, SliderSteps.parseTypedPercent("30", RANGE_TYPE_FLOAT, 0f, 1f))
    assertEquals(0.125f, SliderSteps.parseTypedPercent("12.5", RANGE_TYPE_FLOAT, 0f, 1f))
    assertEquals(75f, SliderSteps.parseTypedPercent("100", RANGE_TYPE_INT, 0f, 75f))
    // 37.5 rounds to 38 on a range of whole numbers.
    assertEquals(38f, SliderSteps.parseTypedPercent("50", RANGE_TYPE_INT, 0f, 75f))
    assertEquals(5f, SliderSteps.parseTypedPercent("33", RANGE_TYPE_INT, 0f, 15f))
    assertEquals(0f, SliderSteps.parseTypedPercent("50", RANGE_TYPE_INT, -10f, 10f))
    assertEquals(-10f, SliderSteps.parseTypedPercent("0", RANGE_TYPE_INT, -10f, 10f))
    assertNull(SliderSteps.parseTypedPercent("101", RANGE_TYPE_INT, 0f, 75f))
    assertNull(SliderSteps.parseTypedPercent("-1", RANGE_TYPE_INT, 0f, 75f))
    assertNull(SliderSteps.parseTypedPercent("abc", RANGE_TYPE_INT, 0f, 75f))
  }

  @Test
  fun shownPercentageTypesBackToTheSameValue() {
    for (current in 0..15) {
      val spoken = "${Math.round(current / 15.0 * 100)}%"
      val shown = percent(RANGE_TYPE_INT, 0f, 15f, current.toFloat(), spoken)
      assertEquals(current.toFloat(), SliderSteps.parseTypedPercent(shown.toString(), RANGE_TYPE_INT, 0f, 15f))
    }
  }

  private fun percent(type: Int, min: Float, max: Float, current: Float, spoken: String?): Long? =
    SliderSteps.spokenPercent(type, min, max, current, spoken, "percent")

  @Test
  fun typedPercentageOfAFractionCanHaveDecimals() {
    assertEquals(12.5f, SliderSteps.parseTyped("12.5", RANGE_TYPE_FLOAT, 0f, 100f))
    assertEquals(12.5f, SliderSteps.parseTyped("12,5", RANGE_TYPE_FLOAT, 0f, 100f))
    assertNull(SliderSteps.parseTyped("101", RANGE_TYPE_FLOAT, 0f, 100f))
  }
}
