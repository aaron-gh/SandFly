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

import android.view.accessibility.AccessibilityEvent
import io.github.aaron_gh.sandfly.screenreader.R
import org.junit.Assert.assertEquals
import org.junit.Test

/** R1103: drag and drop plays its own sounds with Announce drag and drop set to Play sound. */
class DragSoundTest {
  @Test
  fun eachDragChangeHasItsSound() {
    assertEquals(
      R.raw.drag_started,
      EventTypeWindowContentChangedFeedbackRule.dragSound(
        AccessibilityEvent.CONTENT_CHANGE_TYPE_DRAG_STARTED
      ),
    )
    assertEquals(
      R.raw.drag_dropped,
      EventTypeWindowContentChangedFeedbackRule.dragSound(
        AccessibilityEvent.CONTENT_CHANGE_TYPE_DRAG_DROPPED
      ),
    )
    assertEquals(
      R.raw.drag_cancelled,
      EventTypeWindowContentChangedFeedbackRule.dragSound(
        AccessibilityEvent.CONTENT_CHANGE_TYPE_DRAG_CANCELLED
      ),
    )
  }

  @Test
  fun otherChangesHaveNoDragSound() {
    assertEquals(
      -1,
      EventTypeWindowContentChangedFeedbackRule.dragSound(
        AccessibilityEvent.CONTENT_CHANGE_TYPE_TEXT
      ),
    )
    assertEquals(-1, EventTypeWindowContentChangedFeedbackRule.dragSound(-1))
  }
}
