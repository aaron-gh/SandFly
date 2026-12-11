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

package io.github.aaron_gh.sandfly.screenreader.quickmenu

import android.content.Context
import io.github.aaron_gh.sandfly.screenreader.Feedback.SandFlyUI
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.actor.SandFlyUIActor
import org.junit.After
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [30])
class QuickMenuOverlayTest {
  private val context: Context = RuntimeEnvironment.getApplication()

  @After
  fun tearDown() {
    QuickMenuOverlay.hideAllForScreenshot()
  }

  private fun shownOverlay(message: String): QuickMenuOverlay =
    QuickMenuOverlay(context, R.layout.quick_menu_item_action_overlay).apply {
      setUI(
        SandFlyUI.create(
          SandFlyUI.Action.SHOW_SELECTOR_UI,
          SandFlyUIActor.Type.SELECTOR_ITEM_ACTION_OVERLAY,
          message,
          /* showIcon= */ false,
        )
      )
      show(/* showIcon= */ false)
    }

  @Test
  fun hideAllForScreenshot_hidesEveryShownOverlay() {
    val first = shownOverlay("AI actions")
    val second = shownOverlay("Describe image")
    assertTrue(first.isShowing)
    assertTrue(second.isShowing)

    assertTrue(QuickMenuOverlay.hideAllForScreenshot())

    assertFalse(first.isShowing)
    assertFalse(second.isShowing)
  }

  @Test
  fun hideAllForScreenshot_withNothingShown_returnsFalse() {
    val overlay = shownOverlay("AI actions")
    overlay.hide()

    assertFalse(QuickMenuOverlay.hideAllForScreenshot())
  }
}
