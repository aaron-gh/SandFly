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

package io.github.aaron_gh.sandfly.screenreader.feedbackpolicy

import io.github.aaron_gh.sandfly.screenreader.feedbackpolicy.RepeatedWebDialogs.Companion.REPEAT_MS
import java.util.function.BooleanSupplier
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RepeatedWebDialogsTest {
  private val dialogs = RepeatedWebDialogs()
  private val outside = BooleanSupplier { false }
  private val inside = BooleanSupplier { true }

  @Test
  fun firstEvent_isSpoken() {
    assertFalse(dialogs.isRepeated("dialog", 1_000, outside))
  }

  @Test
  fun sameDialogSoonAfter_isRepeated() {
    dialogs.isRepeated("dialog", 1_000, outside)
    assertTrue(dialogs.isRepeated("dialog", 1_000 + REPEAT_MS - 1, outside))
  }

  @Test
  fun sameDialogLater_isSpokenUnlessFocusIsInside() {
    dialogs.isRepeated("dialog", 1_000, outside)
    assertTrue(dialogs.isRepeated("dialog", 1_000 + REPEAT_MS * 4, inside))
    assertFalse(dialogs.isRepeated("dialog", 1_000 + REPEAT_MS * 4, outside))
  }

  @Test
  fun repeatsDoNotExtendTheTime() {
    dialogs.isRepeated("dialog", 1_000, outside)
    assertTrue(dialogs.isRepeated("dialog", 1_000 + REPEAT_MS - 100, outside))
    assertFalse(dialogs.isRepeated("dialog", 1_000 + REPEAT_MS, outside))
  }

  @Test
  fun anotherDialog_isSpoken_andFocusNotAsked() {
    dialogs.isRepeated("dialog", 1_000, outside)
    assertFalse(dialogs.isRepeated("other", 1_100) { throw AssertionError("asked") })
  }

  @Test
  fun afterClear_sameDialogIsSpoken() {
    dialogs.isRepeated("dialog", 1_000, outside)
    dialogs.clear()
    assertFalse(dialogs.isRepeated("dialog", 1_100, inside))
  }
}
