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

import io.github.aaron_gh.sandfly.screenreader.focusmanagement.WebTreeOrder.Kind
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.JUnit4

/** What the nodes of a web page are to the browse buffer. */
@RunWith(JUnit4::class)
class WebTreeOrderTest {

  @Test
  fun kinds() {
    assertEquals(Kind.TEXT, WebTreeOrder.kindOf(false, true, false, 0))
    assertEquals(Kind.ACTION, WebTreeOrder.kindOf(true, false, false, 0))
    assertEquals(Kind.ACTION, WebTreeOrder.kindOf(true, true, true, 0))
    assertEquals(Kind.SKIP, WebTreeOrder.kindOf(false, false, false, 0))
    assertEquals(Kind.CONTAINER, WebTreeOrder.kindOf(false, true, false, 2))
    assertEquals(Kind.CONTAINER, WebTreeOrder.kindOf(false, true, true, 2))
    assertEquals(Kind.CONTROL, WebTreeOrder.kindOf(true, true, true, 2))
    assertEquals(Kind.UNSURE, WebTreeOrder.kindOf(true, false, false, 2))
    assertFalse(WebTreeOrder.hasText(" \n\t"))
    assertFalse(WebTreeOrder.hasText(null))
    assertTrue(WebTreeOrder.hasText(" a "))
  }
}
