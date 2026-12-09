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

import android.view.View
import android.view.accessibility.AccessibilityNodeInfo
import androidx.core.content.edit
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import io.github.aaron_gh.sandfly.screenreader.Interpretation
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.SandFlyAnalyticsImpl
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.action.TouchExplorationAction
import io.github.aaron_gh.sandfly.utils.Performance.EVENT_ID_UNTRACKED
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/**
 * A command run during a touch, such as a volume key long press while touching the screen: lifting
 * the finger activates nothing, with Lift to activate on.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class CommandDuringTouchTest {
  private val context = RuntimeEnvironment.getApplication()
  private val item = View(context)

  /** The touch actions given to the pipeline. */
  private val actions = mutableListOf<Interpretation.Touch.Action>()

  private val processor =
    object : FocusProcessorForTapAndTouchExploration(context, SandFlyAnalyticsImpl(context)) {
      override fun hasAccessibilityFocusNow(node: AccessibilityNodeInfoCompat) = false
    }

  init {
    processor.setInterpretationReceiver { _, _, interpretation, _ ->
      if (interpretation is Interpretation.Touch) {
        actions += interpretation.action()
      }
      true
    }
  }

  private val prefs = SharedPreferencesUtils.getSharedPreferences(context)

  @Before
  fun liftToActivateEverywhere() {
    prefs.edit { putString(context.getString(R.string.pref_lift_to_activate_key), "2") }
  }

  @After
  fun clear() {
    prefs.edit { clear() }
  }

  @Suppress("DEPRECATION") // obtain(): a new copy for each hover, as events carry.
  private fun hover() {
    val node = AccessibilityNodeInfoCompat.wrap(AccessibilityNodeInfo.obtain(item))
    processor.onTouchExplorationAction(
      TouchExplorationAction(TouchExplorationAction.HOVER_ENTER, node),
      EVENT_ID_UNTRACKED,
    )
  }

  private fun lift() {
    processor.onTouchExplorationAction(
      TouchExplorationAction(TouchExplorationAction.TOUCH_INTERACTION_END, null),
      EVENT_ID_UNTRACKED,
    )
  }

  @Test
  fun lift_activates() {
    hover()
    lift()

    assertEquals(Interpretation.Touch.Action.LIFT, actions.last())
  }

  @Test
  fun commandDuringTouch_liftActivatesNothing() {
    hover()
    processor.dropLiftActivation()

    assertFalse(processor.liftActivates())
    lift()

    assertFalse(Interpretation.Touch.Action.LIFT in actions)
  }

  @Test
  fun commandDuringEarlierTouch_nextLiftActivates() {
    hover()
    processor.dropLiftActivation()
    lift()
    actions.clear()

    hover()
    lift()

    assertEquals(Interpretation.Touch.Action.LIFT, actions.last())
  }
}
