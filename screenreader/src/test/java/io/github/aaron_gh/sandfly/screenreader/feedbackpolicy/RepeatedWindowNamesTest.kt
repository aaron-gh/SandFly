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

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RepeatedWindowNamesTest {
  private val names = RepeatedWindowNames()

  @Test
  fun aRowOfRepeatsIsSpokenOnce() {
    assertFalse(names.isRepeated(YOUTUBE, "YouTube", 42_083))
    assertTrue(names.isRepeated(YOUTUBE, "YouTube", 42_170))
    assertTrue(names.isRepeated(YOUTUBE, "YouTube", 44_516))
    assertTrue(names.isRepeated(YOUTUBE, "YouTube", 45_029))
  }

  @Test
  fun aDialogOpenedAgainLaterIsNamedAgain() {
    assertFalse(names.isRepeated(SANDFLY, "Log output level", 0))
    assertFalse(names.isRepeated(SANDFLY, "Log output level", 5_119))
  }

  @Test
  fun anotherNameInBetweenStartsANewRow() {
    assertFalse(names.isRepeated(YOUTUBE, "YouTube", 0))
    assertFalse(names.isRepeated(LAUNCHER, "Home", 500))
    assertFalse(names.isRepeated(YOUTUBE, "YouTube", 1_000))
  }

  @Test
  fun theSameNameFromAnotherAppIsSpoken() {
    assertFalse(names.isRepeated(SANDFLY, "Settings", 0))
    assertFalse(names.isRepeated("com.android.settings", "Settings", 500))
  }

  @Test
  fun anUnknownAppIsSpoken() {
    assertFalse(names.isRepeated(null, "Settings", 0))
    assertFalse(names.isRepeated(null, "Settings", 100))
  }

  @Test
  fun appChangesOnlyLeavesOutEveryNameOfTheSameApp() {
    assertFalse(names.isRepeated(YOUTUBE, "YouTube", 0, appChangesOnly = true))
    assertTrue(names.isRepeated(YOUTUBE, "YouTube", 5_000, appChangesOnly = true))
    assertTrue(names.isRepeated(YOUTUBE, "Subscriptions", 14_700, appChangesOnly = true))
  }

  @Test
  fun appChangesOnlyNamesAnotherApp() {
    assertFalse(names.isRepeated(YOUTUBE, "YouTube", 0, appChangesOnly = true))
    assertFalse(names.isRepeated(LAUNCHER, "Home", 500, appChangesOnly = true))
    assertFalse(names.isRepeated(YOUTUBE, "YouTube", 1_000, appChangesOnly = true))
    assertFalse(names.isRepeated(null, "Settings", 1_500, appChangesOnly = true))
    assertFalse(names.isRepeated(null, "Settings", 1_600, appChangesOnly = true))
  }

  private companion object {
    const val YOUTUBE = "com.google.android.youtube"
    const val SANDFLY = "io.github.aaron_gh.sandfly"
    const val LAUNCHER = "com.android.launcher"
  }
}
