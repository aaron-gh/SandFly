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

import android.content.Context
import android.os.Build
import android.provider.Settings
import android.telephony.SubscriptionManager
import android.telephony.TelephonyManager

/**
 * Reads the Mobile data switch on phones with more than one SIM, where the default
 * TelephonyManager can report a SIM other than the one that carries data.
 */
internal class MobileDataState(private val context: Context) {

  /** Whether mobile data is on, or null if it can't be read. */
  fun isEnabled(): Boolean? {
    val telephony = context.getSystemService(TelephonyManager::class.java)
    return resolve(
      defaultDataSubId = defaultDataSubId(),
      activeDataSubId = activeDataSubId(),
      activeSubIds = { activeSubIds() },
      readForSubId = { subId ->
        telephony?.let { readDataEnabled(it.createForSubscriptionId(subId)) }
      },
      readDefault = { telephony?.let { readDataEnabled(it) } },
      readGlobal = { name ->
        runCatching { Settings.Global.getInt(context.contentResolver, name) }.getOrNull()
      },
    )
  }

  /** The TelephonyManager of the SIM that carries data, or the default one. */
  fun dataTelephonyManager(): TelephonyManager? {
    val telephony = context.getSystemService(TelephonyManager::class.java) ?: return null
    val subId = defaultDataSubId() ?: activeDataSubId() ?: activeSubIds().firstOrNull()
    return if (subId == null) {
      telephony
    } else {
      runCatching { telephony.createForSubscriptionId(subId) }.getOrDefault(telephony)
    }
  }

  private fun defaultDataSubId(): Int? =
    validSubId(SubscriptionManager.getDefaultDataSubscriptionId())

  private fun activeDataSubId(): Int? =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
      validSubId(SubscriptionManager.getActiveDataSubscriptionId())
    } else {
      null
    }

  private fun activeSubIds(): List<Int> =
    try {
      context
        .getSystemService(SubscriptionManager::class.java)
        ?.activeSubscriptionInfoList
        ?.mapNotNull { validSubId(it.subscriptionId) }
        ?.distinct()
        ?.take(MAX_SIMS)
        .orEmpty()
    } catch (e: SecurityException) {
      // Without the phone permission, the SIMs aren't listed.
      emptyList()
    } catch (e: RuntimeException) {
      emptyList()
    }

  private fun readDataEnabled(telephony: TelephonyManager): Boolean? {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
      try {
        // The user's switch, without thermal or carrier policy overrides.
        return telephony.isDataEnabledForReason(TelephonyManager.DATA_ENABLED_REASON_USER)
      } catch (e: SecurityException) {
        // Read isDataEnabled below.
      } catch (e: RuntimeException) {
        // Some phones reject the reason query; read isDataEnabled below.
      }
    }
    return try {
      telephony.isDataEnabled
    } catch (e: SecurityException) {
      null
    } catch (e: RuntimeException) {
      null
    }
  }

  companion object {
    private const val MOBILE_DATA = "mobile_data"
    private const val MAX_SIMS = 8

    private fun validSubId(subId: Int): Int? =
      subId.takeIf { it != SubscriptionManager.INVALID_SUBSCRIPTION_ID && it >= 0 }

    /**
     * Resolves whether mobile data is on: the default data SIM and the SIM that carries data now,
     * then, with neither known, the other active SIMs, the default TelephonyManager and the
     * mobile_data settings. An active cellular network isn't taken as data being on, as one can be
     * up for MMS or IMS with data off.
     */
    internal fun resolve(
      defaultDataSubId: Int?,
      activeDataSubId: Int?,
      activeSubIds: () -> List<Int>,
      readForSubId: (Int) -> Boolean?,
      readDefault: () -> Boolean?,
      readGlobal: (String) -> Int?,
    ): Boolean? {
      val dataSubIds = listOfNotNull(defaultDataSubId, activeDataSubId).distinct()
      var dataSubOff = false
      for (subId in dataSubIds) {
        when (readForSubId(subId)) {
          true -> return true
          false -> dataSubOff = true
          null -> {}
        }
      }
      if (dataSubOff) {
        // On some phones with two SIMs, TelephonyManager lags behind or disagrees with
        // mobile_data<subId>.
        return dataSubIds.any { readGlobal("$MOBILE_DATA$it") == 1 }
      }
      val subIds = dataSubIds.ifEmpty { activeSubIds() }
      if (dataSubIds.isEmpty()) {
        var anyOff = false
        for (subId in subIds) {
          when (readForSubId(subId)) {
            true -> return true
            false -> anyOff = true
            null -> {}
          }
        }
        if (anyOff) {
          return false
        }
      }
      readDefault()?.let {
        return it
      }
      for (name in subIds.map { "$MOBILE_DATA$it" } + MOBILE_DATA) {
        readGlobal(name)?.let {
          return it == 1
        }
      }
      return null
    }
  }
}
