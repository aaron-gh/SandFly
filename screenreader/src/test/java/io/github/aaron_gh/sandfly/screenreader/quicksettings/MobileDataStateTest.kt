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

package io.github.aaron_gh.sandfly.screenreader.quicksettings

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MobileDataStateTest {

  private fun resolve(
    defaultDataSubId: Int? = null,
    activeDataSubId: Int? = null,
    activeSubIds: List<Int> = emptyList(),
    perSub: Map<Int, Boolean?> = emptyMap(),
    default: Boolean? = null,
    global: Map<String, Int> = emptyMap(),
  ): Boolean? =
    MobileDataState.resolve(
      defaultDataSubId = defaultDataSubId,
      activeDataSubId = activeDataSubId,
      activeSubIds = { activeSubIds },
      readForSubId = { perSub[it] },
      readDefault = { default },
      readGlobal = { global[it] },
    )

  @Test
  fun dataSimOn_isOn_evenWhenDefaultManagerReadsOtherSimOff() {
    assertEquals(
      true,
      resolve(
        defaultDataSubId = 2,
        activeSubIds = listOf(1, 2),
        perSub = mapOf(1 to false, 2 to true),
        default = false,
      ),
    )
  }

  @Test
  fun dataSimOff_isOff_evenWhenOtherSimOn() {
    assertEquals(
      false,
      resolve(
        defaultDataSubId = 1,
        activeSubIds = listOf(1, 2),
        perSub = mapOf(1 to false, 2 to true),
        default = true,
      ),
    )
  }

  @Test
  fun dataSimOff_butSettingOn_isOn() {
    assertEquals(
      true,
      resolve(defaultDataSubId = 1, perSub = mapOf(1 to false), global = mapOf("mobile_data1" to 1)),
    )
  }

  @Test
  fun temporaryDataSimOn_isOn() {
    assertEquals(
      true,
      resolve(defaultDataSubId = 1, activeDataSubId = 2, perSub = mapOf(1 to false, 2 to true)),
    )
  }

  @Test
  fun dataSimUnreadable_readsDefaultManager() {
    assertEquals(
      false,
      resolve(
        defaultDataSubId = 1,
        activeSubIds = listOf(1, 2),
        perSub = mapOf(2 to true),
        default = false,
      ),
    )
  }

  @Test
  fun dataSimUnreadable_andDefaultManagerUnreadable_readsItsSetting() {
    assertEquals(
      true,
      resolve(defaultDataSubId = 1, global = mapOf("mobile_data1" to 1, "mobile_data" to 0)),
    )
  }

  @Test
  fun noDataSim_anyActiveSimOn_isOn() {
    assertEquals(true, resolve(activeSubIds = listOf(1, 2), perSub = mapOf(1 to false, 2 to true)))
  }

  @Test
  fun noDataSim_activeSimsOff_isOff() {
    assertEquals(
      false,
      resolve(activeSubIds = listOf(1, 2), perSub = mapOf(1 to false), default = true),
    )
  }

  @Test
  fun nothingReadable_readsLegacySetting() {
    assertFalse(resolve(global = mapOf("mobile_data" to 0))!!)
    assertTrue(resolve(global = mapOf("mobile_data" to 1))!!)
  }

  @Test
  fun nothingReadable_isUnknown() {
    assertNull(resolve(defaultDataSubId = 1, activeSubIds = listOf(1)))
  }

  @Test
  fun activeSimsNotListedWhenDataSimKnown() {
    var listed = false
    MobileDataState.resolve(
      defaultDataSubId = 1,
      activeDataSubId = null,
      activeSubIds = {
        listed = true
        listOf(1, 2)
      },
      readForSubId = { true },
      readDefault = { null },
      readGlobal = { null },
    )
    assertFalse(listed)
  }
}
