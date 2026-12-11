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

package io.github.aaron_gh.sandfly.screenreader.focusmanagement

import android.view.accessibility.AccessibilityNodeInfo
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import io.github.aaron_gh.sandfly.screenreader.Feedback
import io.github.aaron_gh.sandfly.screenreader.Pipeline
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.SandFlyService
import io.github.aaron_gh.sandfly.screenreader.compositor.Compositor
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.action.NavigationAction
import io.github.aaron_gh.sandfly.screenreader.individualfeedback.IndividualFeedbackSettings
import io.github.aaron_gh.sandfly.screenreader.individualfeedback.NavigationSounds
import io.github.aaron_gh.sandfly.utils.Filter
import io.github.aaron_gh.sandfly.utils.FormFactorUtils
import io.github.aaron_gh.sandfly.utils.Performance.EVENT_ID_UNTRACKED
import io.github.aaron_gh.sandfly.utils.Performance.EventId
import io.github.aaron_gh.sandfly.utils.traversal.TraversalStrategy.SEARCH_FOCUS_BACKWARD
import io.github.aaron_gh.sandfly.utils.traversal.TraversalStrategy.SEARCH_FOCUS_FORWARD
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.util.ReflectionHelpers
import org.robolectric.util.ReflectionHelpers.ClassParameter

/**
 * With Wrap around on, a move past the last item to the first, or past the first to the last,
 * focuses its item with the wrap around sound.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class WrapAroundSoundTest {
  private lateinit var processor: FocusProcessorForLogicalNavigation
  private val target =
    AccessibilityNodeInfoCompat(AccessibilityNodeInfo.obtain()).apply { isVisibleToUser = true }
  private val feedback = ArrayList<Feedback>()

  @Before
  fun setUp() {
    val service = Robolectric.buildService(SandFlyService::class.java).get()
    FormFactorUtils.initialize(service)
    val monitor =
      object : AccessibilityFocusMonitor(service, null, null) {
        override fun getAccessibilityFocus(
          useInputFocusIfEmpty: Boolean,
          requireEditable: Boolean,
          isCurrent: Filter<AccessibilityNodeInfoCompat>?,
        ): AccessibilityNodeInfoCompat = target
      }
    processor =
      FocusProcessorForLogicalNavigation(
          service,
          null,
          monitor,
          null,
          null,
          Compositor.TextComposer { _, _, _ -> null },
          null,
        )
        .apply {
          setPipeline(
            Pipeline.FeedbackReturner {
              feedback.add(it)
              true
            }
          )
        }
    FocusProcessorForLogicalNavigation.setWrapAround(true)
  }

  @After
  fun tearDown() {
    FocusProcessorForLogicalNavigation.setWrapAround(true)
  }

  private fun action(
    direction: Int = SEARCH_FOCUS_FORWARD,
    type: Int = NavigationAction.DIRECTIONAL_NAVIGATION,
    target: Int = NavigationTarget.TARGET_DEFAULT,
  ) =
    NavigationAction.Builder()
      .setAction(type)
      .setDirection(direction)
      .setTarget(target)
      .setShouldWrap(true)
      .build()

  private fun focus(action: NavigationAction, columnWrap: Int = ColumnWrap.NONE): Int {
    ReflectionHelpers.callInstanceMethod<Boolean>(
      processor,
      "setAccessibilityFocusInternal",
      ClassParameter.from(AccessibilityNodeInfoCompat::class.java, target),
      ClassParameter.from(NavigationAction::class.java, action),
      ClassParameter.from(Int::class.javaPrimitiveType, -1),
      ClassParameter.from(Int::class.javaPrimitiveType, columnWrap),
      ClassParameter.from(EventId::class.java, EVENT_ID_UNTRACKED),
    )
    return feedback.flatMap { it.failovers() }.mapNotNull { it.focus() }.last()
      .focusActionInfo()!!
      .columnWrap
  }

  private fun wrap() {
    ReflectionHelpers.setField(processor, "wrapping", true)
  }

  @Test
  fun aMoveThatWraps_focusesWithTheWrapSound() {
    wrap()
    assertEquals(ColumnWrap.WRAP, focus(action()))
    assertEquals(R.raw.wrap_around, ColumnWrap.sound(ColumnWrap.WRAP))
  }

  @Test
  fun aMoveBackThatWraps_replacesARowChange() {
    wrap()
    assertEquals(ColumnWrap.WRAP, focus(action(SEARCH_FOCUS_BACKWARD), ColumnWrap.BACK))
  }

  @Test
  fun aMoveByHeadingThatWraps_focusesWithTheWrapSound() {
    wrap()
    assertEquals(ColumnWrap.WRAP, focus(action(target = NavigationTarget.TARGET_HEADING)))
  }

  @Test
  fun theWrapIsUsedOnce() {
    wrap()
    focus(action())
    assertFalse(ReflectionHelpers.getField<Boolean>(processor, "wrapping"))
    assertEquals(ColumnWrap.FORWARD, focus(action(), ColumnWrap.FORWARD))
  }

  @Test
  fun aMoveThatDoesNotWrap_keepsItsRowChange() {
    assertEquals(ColumnWrap.FORWARD, focus(action(), ColumnWrap.FORWARD))
  }

  @Test
  fun withWrapAroundOff_noWrapSound() {
    FocusProcessorForLogicalNavigation.setWrapAround(false)
    wrap()
    assertEquals(ColumnWrap.NONE, focus(action()))
  }

  @Test
  fun aJump_hasNoWrapSound() {
    assertEquals(
      ColumnWrap.NONE,
      FocusProcessorForLogicalNavigation.columnWrapOfFocus(
        ColumnWrap.NONE,
        /* wrapped= */ true,
        action(type = NavigationAction.JUMP_TO_TOP),
      ),
    )
  }

  @Test
  fun theSoundCanBeTurnedOffAndHasAVibration() {
    assertEquals(R.raw.wrap_around, NavigationSounds.SOUNDS["wrap_around"])
    assertEquals("wrap_around_pattern", NavigationSounds.PATTERNS["wrap_around"])
    assertTrue(IndividualFeedbackSettings.SOUNDS.any { it.key == "wrap_around" })
    assertTrue(IndividualFeedbackSettings.VIBRATIONS.any { it.key == "wrap_around_pattern" })
  }
}
