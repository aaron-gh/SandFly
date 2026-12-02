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

package com.google.android.accessibility.talkback.selector

import android.content.Context
import androidx.core.content.edit
import com.google.android.accessibility.talkback.R
import com.google.android.accessibility.utils.SharedPreferencesUtils
import org.json.JSONException
import org.json.JSONObject

/**
 * Reading controls > Remember reading control in each app: the reading control the user last had
 * selected in each app, by package name, as the preference value of the reading control.
 */
object ReadingControlApps {
  /** Package name to reading control preference value, as a JSON object. */
  const val PREF_APPS = "pref_reading_control_apps"

  /** Whether Remember reading control in each app is on. */
  @JvmStatic
  fun isOn(context: Context): Boolean =
    SharedPreferencesUtils.getSharedPreferences(context)
      .getBoolean(
        context.getString(R.string.pref_selector_per_app_key),
        context.resources.getBoolean(R.bool.pref_selector_per_app_default),
      )

  /** The preference value of the reading control last selected in [app], or null if none. */
  @JvmStatic
  fun remembered(context: Context, app: String): String? =
    read(context).optString(app, "").ifEmpty { null }

  /** Remembers [prefValue] as the reading control selected in [app]. */
  @JvmStatic
  fun remember(context: Context, app: String, prefValue: String) {
    val apps = read(context)
    if (apps.optString(app) == prefValue) return
    apps.put(app, prefValue)
    SharedPreferencesUtils.getSharedPreferences(context).edit {
      putString(PREF_APPS, apps.toString())
    }
  }

  private fun read(context: Context): JSONObject {
    val json = SharedPreferencesUtils.getSharedPreferences(context).getString(PREF_APPS, null)
    return try {
      if (json == null) JSONObject() else JSONObject(json)
    } catch (e: JSONException) {
      JSONObject()
    }
  }
}
