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

package io.github.aaron_gh.sandfly.screenreader.monitor

import android.content.Context
import io.github.aaron_gh.sandfly.screenreader.monitor.BluetoothBattery.Device
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class BluetoothBatteryTest {
  private lateinit var context: Context

  @Before
  fun setUp() {
    context = RuntimeEnvironment.getApplication()
  }

  @Test
  fun noDevice() {
    assertEquals("No Bluetooth device connected", BluetoothBattery.describe(context, emptyList()))
  }

  @Test
  fun eachDeviceWithItsLevel() {
    assertEquals(
      "Buds, Battery 80 percent. Watch, Battery level unknown",
      BluetoothBattery.describe(context, listOf(Device("Buds", 80), Device("Watch", null))),
    )
  }

  @Test
  fun levelsOutsidePercentagesAreUnknown() {
    assertNull(BluetoothBattery.levelOf(null))
    // BATTERY_LEVEL_UNKNOWN and BATTERY_LEVEL_BLUETOOTH_OFF.
    assertNull(BluetoothBattery.levelOf(-1))
    assertNull(BluetoothBattery.levelOf(-100))
    assertNull(BluetoothBattery.levelOf(101))
    assertEquals(0, BluetoothBattery.levelOf(0))
    assertEquals(100, BluetoothBattery.levelOf(100))
  }
}
