/*
 * Copyright 2026 Backtalk contributors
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

import android.Manifest
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.media.AudioManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.wifi.SupplicantState
import android.net.wifi.WifiManager
import android.os.Build
import android.provider.Settings
import android.telephony.SubscriptionInfo
import android.telephony.SubscriptionManager
import android.telephony.TelephonyCallback
import android.telephony.TelephonyDisplayInfo
import android.telephony.TelephonyManager
import androidx.annotation.RequiresApi
import androidx.annotation.StringRes
import androidx.annotation.VisibleForTesting
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.monitor.BatteryMonitor
import io.github.aaron_gh.sandfly.screenreader.permission.PermissionUtils
import io.github.aaron_gh.sandfly.screenreader.utils.DateTimeUtils
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils
import io.github.aaron_gh.sandfly.libraries.utils.log.LogUtils
import java.util.function.BooleanSupplier

/**
 * A part of the status readout. The names are saved in preferences, so do not rename them. A
 * [summary] of 0 means the item has none.
 */
enum class StatusItem(@StringRes val title: Int, @StringRes val summary: Int = 0) {
  TIME(R.string.status_item_time, R.string.status_item_time_summary),
  DAY_OF_WEEK(R.string.status_item_day_of_week),
  DATE(R.string.status_item_date),
  WEEK_NUMBER(R.string.status_item_week_number),
  BATTERY(R.string.status_item_battery, R.string.status_item_battery_summary),
  WIFI(R.string.status_item_wifi, R.string.status_item_wifi_summary),
  MOBILE(R.string.status_item_mobile, R.string.status_item_mobile_summary),
  DATA_NETWORK(R.string.status_item_data_network),
  RINGER(R.string.status_item_ringer, R.string.status_item_ringer_summary),
  AIRPLANE_MODE(R.string.status_item_airplane_mode, R.string.status_item_airplane_mode_summary),
  HIDDEN_SCREEN(R.string.status_item_hidden_screen, R.string.status_item_hidden_screen_summary),
  APP_WIDGETS(R.string.title_app_widgets),
}

/**
 * Describes what the status bar shows, such as the time, battery, and network state, and whether
 * the screen is hidden. Items that are in their usual state, such as the ringer when it rings or a
 * screen that isn't hidden, are left out.
 */
class StatusReader(private val context: Context, private val batteryMonitor: BatteryMonitor) {
  private val wifiManager = context.getSystemService(WifiManager::class.java)
  private val telephonyManager = context.getSystemService(TelephonyManager::class.java)
  private val audioManager = context.getSystemService(AudioManager::class.java)
  private val notificationManager = context.getSystemService(NotificationManager::class.java)
  private val subscriptionManager = context.getSystemService(SubscriptionManager::class.java)
  private val connectivityManager = context.getSystemService(ConnectivityManager::class.java)

  // The network type the status bar shows for each active SIM, by subscription ID, which says 5G
  // where the data network type says LTE.
  private val overrideNetworkTypes = mutableMapOf<Int, Int>()
  private val displayInfoCallbacks = mutableMapOf<Int, Pair<TelephonyManager, TelephonyCallback>>()
  private var subscriptionsListener: SubscriptionManager.OnSubscriptionsChangedListener? = null

  /** Whether SandFly's hide screen curtain covers the screen now. */
  var screenHidden: BooleanSupplier = BooleanSupplier { false }

  /** Starts following the network type that the status bar shows for each active SIM. */
  fun start() {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S || subscriptionsListener != null) {
      return
    }
    val subscriptionManager = subscriptionManager ?: return
    if (!hasPermission(Manifest.permission.READ_PHONE_STATE)) {
      return
    }
    // It is called once as it is added, and again when a SIM is added, removed or changed.
    val listener =
      object : SubscriptionManager.OnSubscriptionsChangedListener() {
        override fun onSubscriptionsChanged() {
          if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            followDisplayInfo()
          }
        }
      }
    try {
      subscriptionManager.addOnSubscriptionsChangedListener(context.mainExecutor, listener)
      subscriptionsListener = listener
    } catch (e: SecurityException) {
      LogUtils.w(TAG, "Cannot follow the SIMs: %s", e)
    }
  }

  fun stop() {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
      subscriptionsListener?.let { subscriptionManager?.removeOnSubscriptionsChangedListener(it) }
      for ((manager, callback) in displayInfoCallbacks.values) {
        manager.unregisterTelephonyCallback(callback)
      }
    }
    subscriptionsListener = null
    displayInfoCallbacks.clear()
    overrideNetworkTypes.clear()
  }

  /** Whether the charger is connected or the battery is charging. */
  fun isCharging(): Boolean = batteryMonitor.isCharging

  /** The battery level in percent, or [BatteryMonitor.UNKNOWN_LEVEL] before it is known. */
  fun batteryLevel(): Int = batteryMonitor.level

  /** Follows the network type of each active SIM, and stops following removed ones. */
  @RequiresApi(Build.VERSION_CODES.S)
  private fun followDisplayInfo() {
    if (subscriptionsListener == null) {
      return
    }
    val telephonyManager = telephonyManager ?: return
    val ids = activeSubscriptions().map { it.subscriptionId }.toSet()
    val removed = displayInfoCallbacks.keys - ids
    for (id in removed) {
      displayInfoCallbacks.remove(id)?.let { (manager, callback) ->
        manager.unregisterTelephonyCallback(callback)
      }
      overrideNetworkTypes.remove(id)
    }
    for (id in ids - displayInfoCallbacks.keys) {
      val manager = telephonyManager.createForSubscriptionId(id)
      val callback = DisplayInfoCallback(id)
      try {
        manager.registerTelephonyCallback(context.mainExecutor, callback)
        displayInfoCallbacks[id] = manager to callback
      } catch (e: SecurityException) {
        LogUtils.w(TAG, "Cannot follow the network type: %s", e)
      }
    }
  }

  /** The active SIMs in slot order, or none without the phone permission. */
  private fun activeSubscriptions(): List<SubscriptionInfo> =
    try {
      subscriptionManager?.activeSubscriptionInfoList.orEmpty()
    } catch (e: SecurityException) {
      emptyList()
    }

  /**
   * Describes the items turned on in the status readout settings, in their order. Without
   * [askForLocation], it never asks for the location permission that the Wi-Fi name needs, for when
   * the user did not just ask for the status. [appWidgets] are the texts of the App widgets item,
   * which the caller reads first, as reading widgets can take a while.
   */
  @JvmOverloads
  fun describe(
    items: List<StatusItem> =
      StatusSettings.enabledItems(SharedPreferencesUtils.getSharedPreferences(context)),
    askForLocation: Boolean = true,
    appWidgets: List<String> = emptyList(),
  ): String =
    items
      .mapNotNull { describe(it, askForLocation, appWidgets) }
      .filter { it.isNotBlank() }
      .joinToString(", ")

  private fun describe(item: StatusItem, askForLocation: Boolean, appWidgets: List<String>): String? =
    when (item) {
      StatusItem.TIME -> DateTimeUtils.getCurrentTime(context)
      StatusItem.DAY_OF_WEEK -> DateTimeUtils.getCurrentDayOfWeek(context)
      StatusItem.DATE -> DateTimeUtils.getCurrentDate(context)
      StatusItem.WEEK_NUMBER ->
        context.getString(R.string.template_status_week_number, DateTimeUtils.getCurrentWeekNumber())
      StatusItem.BATTERY -> batteryMonitor.batteryStateDescription.trim()
      StatusItem.WIFI -> describeWifi(askForLocation)
      StatusItem.MOBILE -> describeMobile()
      StatusItem.DATA_NETWORK -> describeDataNetwork()
      StatusItem.RINGER -> describeRinger()
      StatusItem.AIRPLANE_MODE ->
        if (isAirplaneModeOn()) context.getString(R.string.status_airplane_mode) else null
      StatusItem.HIDDEN_SCREEN ->
        if (screenHidden.asBoolean) context.getString(R.string.screen_dimmed) else null
      StatusItem.APP_WIDGETS -> appWidgets.joinToString(", ").ifEmpty { null }
    }

  @Suppress("DEPRECATION") // connectionInfo is the only way to get the name without a callback.
  private fun describeWifi(askForLocation: Boolean): String? {
    val wifiManager = wifiManager ?: return null
    if (!wifiManager.isWifiEnabled) {
      return context.getString(R.string.status_wifi_off)
    }
    val info = wifiManager.connectionInfo
    // networkId is hidden (-1) without location permission, but the supplicant state is not.
    if (info == null || info.supplicantState != SupplicantState.COMPLETED) {
      return context.getString(R.string.status_wifi_not_connected)
    }
    val bars = describeBars(wifiSignalLevel(wifiManager, info.rssi), wifiMaxSignalLevel(wifiManager))
    val name = info.ssid?.removeSurrounding("\"")?.takeUnless { it == WifiManager.UNKNOWN_SSID }
    if (name == null) {
      if (askForLocation) {
        requestLocationPermissionOnce()
      }
      return context.getString(R.string.template_status_wifi, bars)
    }
    return context.getString(R.string.template_status_wifi_named, name, bars)
  }

  @Suppress("DEPRECATION") // The instance methods need API 30.
  private fun wifiSignalLevel(wifiManager: WifiManager, rssi: Int): Int =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
      wifiManager.calculateSignalLevel(rssi)
    } else {
      WifiManager.calculateSignalLevel(rssi, LEGACY_WIFI_LEVELS)
    }

  private fun wifiMaxSignalLevel(wifiManager: WifiManager): Int =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
      wifiManager.maxSignalLevel
    } else {
      LEGACY_WIFI_LEVELS - 1
    }

  /**
   * Describes the mobile network, or each SIM's network one after the other on a phone with more
   * than one active SIM.
   */
  private fun describeMobile(): String? {
    val telephonyManager = telephonyManager ?: return null
    if (isAirplaneModeOn()) {
      return null
    }
    val subscriptions = activeSubscriptions()
    if (subscriptions.size < 2) {
      val id = subscriptions.singleOrNull()?.subscriptionId
      val overrideNetworkType = id?.let { overrideNetworkTypes[it] }
      return describeMobile(telephonyManager, overrideNetworkType, fallbackName = null)
    }
    return subscriptions
      .mapNotNull {
        describeMobile(
          telephonyManager.createForSubscriptionId(it.subscriptionId),
          overrideNetworkTypes[it.subscriptionId],
          fallbackName = it.displayName?.toString(),
        )
      }
      .joinToString(", ")
      .ifEmpty { null }
  }

  /**
   * Describes one SIM's network. [fallbackName], such as the name the SIM was given, is said when
   * there is no carrier name, so that each SIM can be told apart.
   */
  private fun describeMobile(
    telephonyManager: TelephonyManager,
    overrideNetworkType: Int?,
    fallbackName: String?,
  ): String? {
    if (telephonyManager.simState != TelephonyManager.SIM_STATE_READY) {
      return null
    }
    val carrier =
      telephonyManager.networkOperatorName?.trim().takeUnless { it.isNullOrEmpty() }
        ?: fallbackName?.trim()
    val network =
      // A comma keeps speech engines from reading the carrier and network type as one word.
      listOf(carrier, networkTypeName(telephonyManager, overrideNetworkType))
        .filterNot { it.isNullOrBlank() }
        .joinToString(", ")
    val level =
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) telephonyManager.signalStrength?.level
      else null
    if (level == null) {
      return network.ifEmpty { null }
    }
    if (level == 0 && network.isEmpty()) {
      return context.getString(R.string.status_mobile_no_service)
    }
    return context.getString(
      R.string.template_status_mobile,
      network.ifEmpty { context.getString(R.string.status_mobile) },
      describeBars(level, MOBILE_MAX_SIGNAL_LEVEL),
    )
  }

  private fun networkTypeName(
    telephonyManager: TelephonyManager,
    overrideNetworkType: Int?,
  ): String? {
    when (overrideNetworkType) {
      TelephonyDisplayInfo.OVERRIDE_NETWORK_TYPE_NR_NSA,
      TelephonyDisplayInfo.OVERRIDE_NETWORK_TYPE_NR_ADVANCED -> return "5G"
      TelephonyDisplayInfo.OVERRIDE_NETWORK_TYPE_LTE_CA,
      TelephonyDisplayInfo.OVERRIDE_NETWORK_TYPE_LTE_ADVANCED_PRO -> return "LTE+"
    }
    val type =
      try {
        telephonyManager.dataNetworkType.takeUnless {
          it == TelephonyManager.NETWORK_TYPE_UNKNOWN
        } ?: telephonyManager.voiceNetworkType
      } catch (e: SecurityException) {
        return null
      }
    return when (type) {
      TelephonyManager.NETWORK_TYPE_NR -> "5G"
      TelephonyManager.NETWORK_TYPE_LTE,
      TelephonyManager.NETWORK_TYPE_IWLAN -> "LTE"
      TelephonyManager.NETWORK_TYPE_UMTS,
      TelephonyManager.NETWORK_TYPE_HSDPA,
      TelephonyManager.NETWORK_TYPE_HSUPA,
      TelephonyManager.NETWORK_TYPE_HSPA,
      TelephonyManager.NETWORK_TYPE_HSPAP,
      TelephonyManager.NETWORK_TYPE_EVDO_0,
      TelephonyManager.NETWORK_TYPE_EVDO_A,
      TelephonyManager.NETWORK_TYPE_EVDO_B,
      TelephonyManager.NETWORK_TYPE_TD_SCDMA -> "3G"
      TelephonyManager.NETWORK_TYPE_GPRS,
      TelephonyManager.NETWORK_TYPE_EDGE,
      TelephonyManager.NETWORK_TYPE_CDMA,
      TelephonyManager.NETWORK_TYPE_1xRTT,
      TelephonyManager.NETWORK_TYPE_GSM -> "2G"
      else -> null
    }
  }

  /**
   * Names the network that Android sends data over, the default network: with Wi-Fi and mobile data
   * both connected, either can carry it.
   */
  private fun describeDataNetwork(): String? {
    val manager = connectivityManager ?: return null
    val capabilities: NetworkCapabilities? =
      try {
        manager.activeNetwork?.let { manager.getNetworkCapabilities(it) }
      } catch (e: SecurityException) {
        LogUtils.w(TAG, "Cannot read the data network: %s", e)
        return null
      }
    return dataNetworkText(capabilities)
  }

  /**
   * Names the network of [capabilities], the default network, or says there is none for null.
   * Through a VPN, names the network under it, which Android adds to the capabilities of the VPN.
   */
  @VisibleForTesting
  internal fun dataNetworkText(capabilities: NetworkCapabilities?): String? {
    val name =
      when {
        capabilities == null -> R.string.status_data_none
        capabilities.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) ->
          R.string.status_data_ethernet
        capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> R.string.status_data_wifi
        capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) ->
          R.string.status_data_mobile
        capabilities.hasTransport(NetworkCapabilities.TRANSPORT_VPN) -> R.string.status_data_vpn
        else -> return null
      }
    return context.getString(name)
  }

  private fun describeRinger(): String? {
    val parts = mutableListOf<String>()
    val filter = notificationManager?.currentInterruptionFilter
    if (
      filter != null &&
        filter != NotificationManager.INTERRUPTION_FILTER_ALL &&
        filter != NotificationManager.INTERRUPTION_FILTER_UNKNOWN
    ) {
      parts += context.getString(R.string.status_do_not_disturb)
    }
    when (audioManager?.ringerMode) {
      AudioManager.RINGER_MODE_VIBRATE -> parts += context.getString(R.string.status_ringer_vibrate)
      AudioManager.RINGER_MODE_SILENT -> parts += context.getString(R.string.status_ringer_silent)
    }
    return parts.joinToString(", ").ifEmpty { null }
  }

  private fun describeBars(level: Int, maxLevel: Int): String =
    context.getString(R.string.template_status_bars, level, maxLevel)

  private fun isAirplaneModeOn(): Boolean =
    Settings.Global.getInt(context.contentResolver, Settings.Global.AIRPLANE_MODE_ON, 0) != 0

  private fun hasPermission(permission: String): Boolean =
    context.checkSelfPermission(permission) == PackageManager.PERMISSION_GRANTED

  /** Asks for location permission the first time the Wi-Fi name is hidden without it. */
  private fun requestLocationPermissionOnce() {
    if (hasPermission(Manifest.permission.ACCESS_FINE_LOCATION)) {
      return
    }
    val prefs = SharedPreferencesUtils.getSharedPreferences(context)
    if (prefs.getBoolean(PREF_LOCATION_REQUESTED, false)) {
      return
    }
    prefs.edit().putBoolean(PREF_LOCATION_REQUESTED, true).apply()
    PermissionUtils.requestPermissions(
      context,
      Manifest.permission.ACCESS_FINE_LOCATION,
      Manifest.permission.ACCESS_COARSE_LOCATION,
    )
  }

  @RequiresApi(Build.VERSION_CODES.S)
  private inner class DisplayInfoCallback(private val subscriptionId: Int) :
    TelephonyCallback(), TelephonyCallback.DisplayInfoListener {
    override fun onDisplayInfoChanged(displayInfo: TelephonyDisplayInfo) {
      // A callback removed while this was queued leaves no entry behind.
      if (displayInfoCallbacks[subscriptionId]?.second === this) {
        overrideNetworkTypes[subscriptionId] = displayInfo.overrideNetworkType
      }
    }
  }

  companion object {
    private const val TAG = "StatusReader"
    private const val PREF_LOCATION_REQUESTED = "status_location_permission_requested"
    private const val LEGACY_WIFI_LEVELS = 5
    // SignalStrength levels run from 0 to 4.
    private const val MOBILE_MAX_SIGNAL_LEVEL = 4

    @JvmField
    val DEFAULT_ITEMS =
      listOf(
        StatusItem.TIME,
        StatusItem.DAY_OF_WEEK,
        StatusItem.DATE,
        StatusItem.WEEK_NUMBER,
        StatusItem.BATTERY,
        StatusItem.WIFI,
        StatusItem.MOBILE,
        StatusItem.DATA_NETWORK,
        StatusItem.RINGER,
        StatusItem.AIRPLANE_MODE,
        StatusItem.HIDDEN_SCREEN,
        StatusItem.APP_WIDGETS,
      )
  }
}
