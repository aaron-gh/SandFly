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

package com.google.android.accessibility.talkback.status

import android.net.NetworkCapabilities
import com.google.android.accessibility.talkback.monitor.BatteryMonitor
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowNetworkCapabilities

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class StatusReaderDataNetworkTest {
  private val context = RuntimeEnvironment.getApplication()
  private val reader = StatusReader(context, BatteryMonitor(context))

  private fun network(vararg transports: Int): NetworkCapabilities {
    val capabilities = ShadowNetworkCapabilities.newInstance()
    transports.forEach { shadowOf(capabilities).addTransportType(it) }
    return capabilities
  }

  @Test
  fun wifiIsNamed() {
    assertEquals(
      "Data over Wi-Fi",
      reader.dataNetworkText(network(NetworkCapabilities.TRANSPORT_WIFI)),
    )
  }

  @Test
  fun mobileDataIsNamed() {
    assertEquals(
      "Data over mobile data",
      reader.dataNetworkText(network(NetworkCapabilities.TRANSPORT_CELLULAR)),
    )
  }

  @Test
  fun ethernetIsNamed() {
    assertEquals(
      "Data over Ethernet",
      reader.dataNetworkText(network(NetworkCapabilities.TRANSPORT_ETHERNET)),
    )
  }

  @Test
  fun aVpnNamesTheNetworkUnderIt() {
    assertEquals(
      "Data over mobile data",
      reader.dataNetworkText(
        network(NetworkCapabilities.TRANSPORT_VPN, NetworkCapabilities.TRANSPORT_CELLULAR)
      ),
    )
    assertEquals(
      "Data over VPN",
      reader.dataNetworkText(network(NetworkCapabilities.TRANSPORT_VPN)),
    )
  }

  @Test
  fun noDefaultNetworkIsSaid() {
    assertEquals("No data connection", reader.dataNetworkText(null))
  }

  @Test
  fun otherNetworksAreLeftOut() {
    assertNull(reader.dataNetworkText(network(NetworkCapabilities.TRANSPORT_BLUETOOTH)))
  }
}
