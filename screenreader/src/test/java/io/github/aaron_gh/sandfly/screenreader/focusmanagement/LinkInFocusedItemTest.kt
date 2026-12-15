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

import io.github.aaron_gh.sandfly.screenreader.focusmanagement.FocusProcessorForLogicalNavigation.nextLinkIndexInPivot
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.record.FocusActionInfo.LINK_INDEX_NOT_SET
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class LinkInFocusedItemTest {
  @Test
  fun itemFocusedAsWhole_forwardGoesToFirstLink() {
    assertEquals(0, nextLinkIndexInPivot(LINK_INDEX_NOT_SET, 3, /* forward= */ true))
  }

  @Test
  fun itemFocusedAsWhole_backLeavesItem() {
    assertEquals(LINK_INDEX_NOT_SET, nextLinkIndexInPivot(LINK_INDEX_NOT_SET, 3, false))
  }

  @Test
  fun focusedLink_movesToNeighbouringLink() {
    assertEquals(2, nextLinkIndexInPivot(1, 3, true))
    assertEquals(0, nextLinkIndexInPivot(1, 3, false))
  }

  @Test
  fun lastOrFirstLink_leavesItem() {
    assertEquals(LINK_INDEX_NOT_SET, nextLinkIndexInPivot(2, 3, true))
    assertEquals(LINK_INDEX_NOT_SET, nextLinkIndexInPivot(0, 3, false))
  }

  @Test
  fun noLinks_leavesItem() {
    assertEquals(LINK_INDEX_NOT_SET, nextLinkIndexInPivot(LINK_INDEX_NOT_SET, 0, true))
  }
}
