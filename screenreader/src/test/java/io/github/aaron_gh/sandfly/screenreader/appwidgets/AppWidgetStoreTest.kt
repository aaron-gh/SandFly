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

package io.github.aaron_gh.sandfly.screenreader.appwidgets

import android.appwidget.AppWidgetProviderInfo
import android.content.ComponentName
import android.content.Context
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class AppWidgetStoreTest {
  private val context: Context = RuntimeEnvironment.getApplication()
  private val weather = ComponentName("com.example.weather", "com.example.weather.Forecast")
  private val bus = ComponentName("com.example.bus", "com.example.bus.Departures")

  @Before
  @After
  fun clear() {
    SharedPreferencesUtils.getSharedPreferences(context, AppWidgetStore.FILE).edit().clear().commit()
  }

  @Test
  fun widgetsAreKeptInTheOrderTheyWereAdded() {
    AppWidgetStore.add(context, SavedWidget(7, weather, "Weather: Forecast"))
    AppWidgetStore.add(context, SavedWidget(3, bus, "Bus"))
    assertEquals(listOf(7, 3), AppWidgetStore.read(context).map { it.id })
    assertEquals(bus, AppWidgetStore.find(context, 3)?.provider)
  }

  @Test
  fun aNameAlreadyTakenGetsANumber() {
    AppWidgetStore.add(context, SavedWidget(1, bus, "Bus"))
    AppWidgetStore.add(context, SavedWidget(2, bus, "bus"))
    AppWidgetStore.add(context, SavedWidget(3, bus, "Bus"))
    assertEquals(listOf("Bus", "bus 2", "Bus 3"), AppWidgetStore.read(context).map { it.name })
  }

  @Test
  fun renamingKeepsNamesApartAndIgnoresBlankNames() {
    AppWidgetStore.add(context, SavedWidget(1, bus, "Bus"))
    AppWidgetStore.add(context, SavedWidget(2, weather, "Weather"))
    AppWidgetStore.rename(context, 2, "  Bus  ")
    assertEquals("Bus 2", AppWidgetStore.find(context, 2)?.name)
    AppWidgetStore.rename(context, 2, "   ")
    assertEquals("Bus 2", AppWidgetStore.find(context, 2)?.name)
  }

  @Test
  fun theStatusReadoutReadsWidgetsUntilTakenOut() {
    AppWidgetStore.add(context, SavedWidget(1, bus, "Bus"))
    AppWidgetStore.add(context, SavedWidget(2, weather, "Weather"))
    AppWidgetStore.setInStatus(context, 1, false)
    assertEquals(listOf(2), AppWidgetStore.inStatus(context).map { it.id })
    AppWidgetStore.remove(context, 2)
    assertTrue(AppWidgetStore.inStatus(context).isEmpty())
    assertEquals(listOf(1), AppWidgetStore.read(context).map { it.id })
  }

  @Test
  fun noMoreThanTheMostWidgetsAreAdded() {
    for (id in 1..AppWidgetStore.MAX_WIDGETS) {
      assertTrue(AppWidgetStore.add(context, SavedWidget(id, bus, "Bus")))
    }
    assertFalse(AppWidgetStore.add(context, SavedWidget(99, bus, "Bus")))
    assertEquals(AppWidgetStore.MAX_WIDGETS, AppWidgetStore.read(context).size)
  }

  @Test
  fun aDamagedListIsReadAsFarAsItCanBe() {
    assertTrue(AppWidgetStore.parse("not json").isEmpty())
    val widgets =
      AppWidgetStore.parse(
        """[{"id":4,"provider":"com.example.bus/.Departures","name":"Bus","inStatus":false},
           {"id":0,"provider":"com.example.bus/.Departures","name":"No id"},
           {"id":5,"provider":"","name":"No provider"},
           {"id":6,"provider":"com.example.bus/.Departures","name":"   "},
           {"id":4,"provider":"com.example.bus/.Departures","name":"Same id"},
           "text"]"""
      )
    assertEquals(1, widgets.size)
    assertEquals(SavedWidget(4, ComponentName("com.example.bus", "com.example.bus.Departures"), "Bus", false), widgets[0])
  }

  @Test
  fun theListReadsBackAsItWasWritten() {
    val widgets = listOf(SavedWidget(1, bus, "Bus", inStatus = false), SavedWidget(2, weather, "Weather"))
    assertEquals(widgets, AppWidgetStore.parse(AppWidgetStore.format(widgets)))
  }

  @Test
  fun namesAreCutAndTrimmed() {
    assertNull(AppWidgetStore.clean(" \n "))
    assertEquals("Next bus", AppWidgetStore.clean("  Next\n bus "))
    assertEquals(AppWidgetStore.MAX_NAME, AppWidgetStore.clean("x".repeat(500))!!.length)
  }

  @Test
  fun widgetsTheSystemDeletedLeaveAndUnsavedOnesAreDeleted() {
    val saved = listOf(SavedWidget(1, bus, "Bus"), SavedWidget(2, weather, "Weather"))
    val (kept, orphans) = AppWidgetStore.reconcile(saved, intArrayOf(2, 3, 4), pending = 4)
    assertEquals(listOf(2), kept.map { it.id })
    // 4 is being added.
    assertEquals(listOf(3), orphans)
  }

  @Test
  fun commandsNameTheirWidget() {
    AppWidgetStore.add(context, SavedWidget(12, bus, "Bus"))
    val value = AppWidgetCommands.valueOf(12)
    assertTrue(AppWidgetCommands.isCommand(value))
    assertEquals(12, AppWidgetCommands.idOf(value))
    assertEquals(context.getString(R.string.shortcut_read_app_widget, "Bus"), AppWidgetCommands.label(context, value))
    assertEquals(listOf(value), AppWidgetCommands.commands(context).map { it.value })
    // A removed widget's command has no name; other values aren't these commands.
    assertNull(AppWidgetCommands.label(context, AppWidgetCommands.valueOf(13)))
    assertFalse(AppWidgetCommands.isCommand("APP_WIDGET:x"))
    assertFalse(AppWidgetCommands.isCommand("APP_WIDGET:-1"))
    assertFalse(AppWidgetCommands.isCommand("MACRO:1"))
  }

  @Test
  fun aWidgetThatCanGrowIsReadAtAPhonesWidgetSize() {
    val info =
      AppWidgetProviderInfo().apply {
        minWidth = 110
        minHeight = 40
        resizeMode = AppWidgetProviderInfo.RESIZE_HORIZONTAL
      }
    assertEquals(320 to 40, AppWidgetReader.sizeDp(info, density = 1f))
    // Within the size it can grow to.
    info.maxResizeWidth = 250
    assertEquals(250 to 40, AppWidgetReader.sizeDp(info, density = 1f))
    // A widget that can't grow keeps its size, in dp.
    info.resizeMode = AppWidgetProviderInfo.RESIZE_NONE
    assertEquals(55 to 40, AppWidgetReader.sizeDp(info, density = 2f))
  }
}
