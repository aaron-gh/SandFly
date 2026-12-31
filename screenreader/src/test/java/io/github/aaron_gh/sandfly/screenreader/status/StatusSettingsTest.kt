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

package io.github.aaron_gh.sandfly.screenreader.status

import io.github.aaron_gh.sandfly.screenreader.directtouch.FakeSharedPreferences
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class StatusSettingsTest {
  private val prefs = FakeSharedPreferences()
  private val dateItems = listOf(StatusItem.DAY_OF_WEEK, StatusItem.DATE, StatusItem.WEEK_NUMBER)

  @Test
  fun dateItemsAreOffByDefault() {
    val enabled = StatusSettings.enabledItems(prefs)
    assertEquals(
      StatusReader.DEFAULT_ITEMS - dateItems.toSet() - StatusItem.DATA_NETWORK - StatusItem.APP_WIDGETS,
      enabled,
    )
    dateItems.forEach { assertFalse(StatusSettings.isEnabled(prefs, it)) }
  }

  @Test
  fun theDataNetworkIsOffByDefaultAndTurnsOn() {
    assertFalse(StatusSettings.isEnabled(prefs, StatusItem.DATA_NETWORK))
    StatusSettings.setEnabled(prefs, StatusItem.DATA_NETWORK, true)
    val enabled = StatusSettings.enabledItems(prefs)
    assertEquals(enabled.indexOf(StatusItem.MOBILE) + 1, enabled.indexOf(StatusItem.DATA_NETWORK))
  }

  @Test
  fun dateItemsStayOffWhenOtherItemsWereTurnedOff() {
    prefs.edit().putString("pref_status_items_disabled", "WIFI").apply()
    val enabled = StatusSettings.enabledItems(prefs)
    assertFalse(StatusItem.WIFI in enabled)
    dateItems.forEach { assertFalse(it in enabled) }
  }

  @Test
  fun dateItemsTurnOnAndOff() {
    StatusSettings.setEnabled(prefs, StatusItem.WEEK_NUMBER, true)
    StatusSettings.setEnabled(prefs, StatusItem.DATE, true)
    assertEquals(
      listOf(StatusItem.TIME, StatusItem.DATE, StatusItem.WEEK_NUMBER, StatusItem.BATTERY),
      StatusSettings.enabledItems(prefs).take(4),
    )
    StatusSettings.setEnabled(prefs, StatusItem.DATE, false)
    assertFalse(StatusSettings.isEnabled(prefs, StatusItem.DATE))
    assertTrue(StatusSettings.isEnabled(prefs, StatusItem.WEEK_NUMBER))
    assertTrue(StatusSettings.isEnabled(prefs, StatusItem.TIME))
  }

  @Test
  fun otherItemsTurnOffAndOn() {
    StatusSettings.setEnabled(prefs, StatusItem.BATTERY, false)
    assertFalse(StatusSettings.isEnabled(prefs, StatusItem.BATTERY))
    StatusSettings.setEnabled(prefs, StatusItem.BATTERY, true)
    assertTrue(StatusSettings.isEnabled(prefs, StatusItem.BATTERY))
  }

  @Test
  fun newItemsGoAfterTheItemBeforeThemInASavedOrder() {
    prefs
      .edit()
      .putString("pref_status_item_order", "BATTERY,TIME,WIFI,MOBILE,RINGER,AIRPLANE_MODE")
      .apply()
    assertEquals(
      listOf(
        StatusItem.BATTERY,
        StatusItem.TIME,
        StatusItem.DAY_OF_WEEK,
        StatusItem.DATE,
        StatusItem.WEEK_NUMBER,
        StatusItem.WIFI,
        StatusItem.MOBILE,
        StatusItem.DATA_NETWORK,
        StatusItem.RINGER,
        StatusItem.AIRPLANE_MODE,
        StatusItem.HIDDEN_SCREEN,
        StatusItem.APP_WIDGETS,
      ),
      StatusSettings.order(prefs),
    )
  }

  @Test
  fun appWidgetsAreOffByDefaultAndTurnOn() {
    assertFalse(StatusSettings.isEnabled(prefs, StatusItem.APP_WIDGETS))
    StatusSettings.setEnabled(prefs, StatusItem.APP_WIDGETS, true)
    assertEquals(StatusItem.APP_WIDGETS, StatusSettings.enabledItems(prefs).last())
  }

  @Test
  fun itemsMoveAmongShownItemsAndHiddenItemsKeepTheirPlaces() {
    val hidden = setOf(StatusItem.APP_WIDGETS)
    // Hidden Screen is the last item shown; App widgets after it isn't shown.
    assertEquals(null, StatusSettings.move(prefs, StatusItem.HIDDEN_SCREEN, 1, hidden))
    assertEquals(null, StatusSettings.move(prefs, StatusItem.APP_WIDGETS, -1, hidden))
    val last = StatusReader.DEFAULT_ITEMS.size - 2
    assertEquals(last, StatusSettings.move(prefs, StatusItem.TIME, last, hidden))
    val order = StatusSettings.order(prefs)
    assertEquals(listOf(StatusItem.HIDDEN_SCREEN, StatusItem.TIME, StatusItem.APP_WIDGETS), order.takeLast(3))
    assertEquals(StatusReader.DEFAULT_ITEMS.size, order.size)
  }

  @Test
  fun aSavedOrderWithoutTheFirstDefaultItemStartsWithIt() {
    prefs.edit().putString("pref_status_item_order", "BATTERY").apply()
    assertEquals(StatusReader.DEFAULT_ITEMS.size, StatusSettings.order(prefs).size)
    assertEquals(StatusItem.TIME, StatusSettings.order(prefs).first())
  }
}
