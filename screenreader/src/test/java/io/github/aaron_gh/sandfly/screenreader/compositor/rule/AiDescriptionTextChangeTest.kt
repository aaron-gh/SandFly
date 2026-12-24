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

package io.github.aaron_gh.sandfly.screenreader.compositor.rule

import android.content.Context
import android.view.accessibility.AccessibilityNodeInfo
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import io.github.aaron_gh.sandfly.screenreader.R
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/**
 * R1198: the text change of the focused description in the result window said the first part of a
 * streamed description, and the streamed sentences then said all of it.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class AiDescriptionTextChangeTest {
  private val context: Context = RuntimeEnvironment.getApplication()

  private fun node(viewId: String?): AccessibilityNodeInfoCompat =
    AccessibilityNodeInfoCompat.wrap(AccessibilityNodeInfo()).apply {
      className = "android.widget.TextView"
      text = "The image is a square graphic"
      viewIdResourceName = viewId
    }

  @Test
  fun resultWindowDescription_isAiDescriptionText() {
    val viewId = context.resources.getResourceName(R.id.image_description_result_bottomsheet)
    assertTrue(EventTypeWindowContentChangedFeedbackRule.isAiDescriptionText(node(viewId), context))
  }

  @Test
  fun otherSandFlyText_isNotAiDescriptionText() {
    val viewId = context.resources.getResourceName(R.id.icon_detection_result_bottomsheet)
    assertFalse(
      EventTypeWindowContentChangedFeedbackRule.isAiDescriptionText(node(viewId), context)
    )
  }

  @Test
  fun appTextWithTheSameName_isNotAiDescriptionText() {
    assertFalse(
      EventTypeWindowContentChangedFeedbackRule.isAiDescriptionText(
        node("com.example.app:id/image_description_result_bottomsheet"),
        context,
      )
    )
  }

  @Test
  fun textWithoutViewId_isNotAiDescriptionText() {
    assertFalse(EventTypeWindowContentChangedFeedbackRule.isAiDescriptionText(node(null), context))
  }
}
