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

import org.junit.After
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SpokenWindowNameTest {
  @After
  fun tearDown() {
    SpokenWindowName.clear()
  }

  @Test
  fun aHeadingWithTheWindowNameIsLeftOutOnce() {
    SpokenWindowName.spoken(12, YOUTUBE, "YouTube", 19_705)
    assertTrue(SpokenWindowName.repeatedBy(12, YOUTUBE, "YouTube, Заголовок.", 20_293))
    assertFalse(SpokenWindowName.repeatedBy(12, YOUTUBE, "YouTube, Заголовок.", 20_400))
  }

  @Test
  fun theNameAloneIsLeftOut() {
    SpokenWindowName.spoken(12, YOUTUBE, "YouTube", 0)
    assertTrue(SpokenWindowName.repeatedBy(12, YOUTUBE, "YouTube.", 600))
  }

  @Test
  fun otherTextIsSpoken() {
    SpokenWindowName.spoken(12, YOUTUBE, "YouTube", 0)
    assertFalse(SpokenWindowName.repeatedBy(12, YOUTUBE, "YouTube Music, Button", 600))
    assertFalse(SpokenWindowName.repeatedBy(12, YOUTUBE, "Search, Button", 700))
  }

  @Test
  fun anotherWindowIsSpoken() {
    SpokenWindowName.spoken(12, YOUTUBE, "YouTube", 0)
    assertFalse(SpokenWindowName.repeatedBy(13, YOUTUBE, "YouTube, Heading", 600))
  }

  @Test
  fun withoutWindowIdsThePackageDecides() {
    SpokenWindowName.spoken(-1, YOUTUBE, "YouTube", 0)
    assertFalse(SpokenWindowName.repeatedBy(-1, "com.example", "YouTube, Heading", 600))
    assertTrue(SpokenWindowName.repeatedBy(-1, YOUTUBE, "YouTube, Heading", 700))
  }

  @Test
  fun aLaterFocusIsSpoken() {
    SpokenWindowName.spoken(12, YOUTUBE, "YouTube", 0)
    assertFalse(SpokenWindowName.repeatedBy(12, YOUTUBE, "YouTube, Heading", 3_000))
  }

  private companion object {
    const val YOUTUBE = "com.google.android.youtube"
  }
}
