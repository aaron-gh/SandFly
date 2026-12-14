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

import android.Manifest
import android.annotation.SuppressLint
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothManager
import android.content.Context
import android.media.AudioDeviceInfo
import android.media.AudioManager
import android.os.Build
import androidx.annotation.VisibleForTesting
import io.github.aaron_gh.sandfly.libraries.utils.log.LogUtils
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.notifications.DeviceStateReader
import io.github.aaron_gh.sandfly.screenreader.permission.PermissionUtils
import java.lang.reflect.Method

/**
 * The Speak Bluetooth battery percentage command: the battery level of each connected Bluetooth
 * device, as Android last received it from the device. Everything is read once when the command
 * runs; nothing stays registered.
 *
 * BluetoothDevice.getBatteryLevel and isConnected are system APIs. Android lists them as SDK
 * members in its hidden API flags, so reflection reaches them; when it doesn't, the level is
 * unknown and connected devices come from the Bluetooth audio outputs.
 */
object BluetoothBattery {
  private const val TAG = "BluetoothBattery"

  /** A connected device and its battery level in percent, or null when it gives none. */
  data class Device(val name: String, val level: Int?)

  private val BLUETOOTH_OUTPUTS =
    setOf(
      AudioDeviceInfo.TYPE_BLUETOOTH_A2DP,
      AudioDeviceInfo.TYPE_BLUETOOTH_SCO,
      AudioDeviceInfo.TYPE_BLE_HEADSET,
      AudioDeviceInfo.TYPE_BLE_SPEAKER,
    )

  private val getBatteryLevel: Method? by lazy { hiddenMethod("getBatteryLevel") }
  private val isConnected: Method? by lazy { hiddenMethod("isConnected") }

  /**
   * What the command says, or null when SandFly may not read Bluetooth devices: then it asks for
   * the Nearby devices permission instead.
   */
  @JvmStatic
  fun announcement(context: Context): String? {
    if (!DeviceStateReader.canUseBluetooth(context)) {
      PermissionUtils.requestPermissions(context, Manifest.permission.BLUETOOTH_CONNECT)
      return null
    }
    return describe(context, connectedDevices(context))
  }

  @VisibleForTesting
  fun describe(context: Context, devices: List<Device>): String {
    if (devices.isEmpty()) return context.getString(R.string.bluetooth_battery_no_device)
    return devices.joinToString(". ") { device ->
      val level =
        device.level?.let { context.getString(R.string.template_battery_level, it.toString()) }
          ?: context.getString(R.string.template_battery_level_unknown)
      "${device.name}, $level"
    }
  }

  /** [raw] from getBatteryLevel as a percentage, or null for unknown or Bluetooth off. */
  @VisibleForTesting
  fun levelOf(raw: Int?): Int? = raw?.takeIf { it in 0..100 }

  @SuppressLint("MissingPermission")
  private fun connectedDevices(context: Context): List<Device> {
    val adapter = context.getSystemService(BluetoothManager::class.java)?.adapter ?: return emptyList()
    return try {
      if (!adapter.isEnabled) return emptyList()
      val audioAddresses by lazy { audioOutputAddresses(context) }
      adapter.bondedDevices
        .orEmpty()
        .filter { device ->
          (call(isConnected, device) as? Boolean) ?: (device.address.uppercase() in audioAddresses)
        }
        .map { Device(nameOf(it), levelOf(call(getBatteryLevel, it) as? Int)) }
        .sortedBy { it.name.lowercase() }
    } catch (e: RuntimeException) {
      // SecurityException when the permission was taken away, or a Bluetooth service failure.
      LogUtils.w(TAG, "Bluetooth devices not read: %s", e)
      emptyList()
    }
  }

  @SuppressLint("MissingPermission")
  private fun nameOf(device: BluetoothDevice): String =
    (if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) device.alias else null)
      ?.takeIf { it.isNotBlank() }
      ?: device.name?.takeIf { it.isNotBlank() }
      ?: device.address

  /** Addresses of the Bluetooth audio outputs, for when isConnected can't be called. */
  private fun audioOutputAddresses(context: Context): Set<String> {
    // AudioDeviceInfo has addresses from Android 9.
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) return emptySet()
    val audio = context.getSystemService(AudioManager::class.java) ?: return emptySet()
    return audio
      .getDevices(AudioManager.GET_DEVICES_OUTPUTS)
      .filter { it.type in BLUETOOTH_OUTPUTS && it.address.isNotEmpty() }
      .map { it.address.uppercase() }
      .toSet()
  }

  private fun hiddenMethod(name: String): Method? =
    try {
      BluetoothDevice::class.java.getMethod(name)
    } catch (e: ReflectiveOperationException) {
      LogUtils.w(TAG, "BluetoothDevice.%s not available: %s", name, e)
      null
    } catch (e: RuntimeException) {
      LogUtils.w(TAG, "BluetoothDevice.%s not available: %s", name, e)
      null
    }

  /** [method] called on [device], or null when it is missing or fails. */
  private fun call(method: Method?, device: BluetoothDevice): Any? =
    try {
      method?.invoke(device)
    } catch (e: ReflectiveOperationException) {
      LogUtils.w(TAG, "BluetoothDevice.%s failed: %s", method?.name, e.cause ?: e)
      null
    } catch (e: RuntimeException) {
      LogUtils.w(TAG, "BluetoothDevice.%s failed: %s", method?.name, e)
      null
    }
}
