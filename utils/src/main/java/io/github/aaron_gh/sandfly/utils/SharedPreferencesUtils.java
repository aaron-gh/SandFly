/*
 * Copyright (C) 2011 Google Inc.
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

package io.github.aaron_gh.sandfly.utils;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Resources;
import android.os.UserManager;
import android.preference.PreferenceManager;
import androidx.core.content.ContextCompat;
import io.github.aaron_gh.sandfly.libraries.utils.log.LogUtils;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Utility methods for interacting with {@link SharedPreferences} objects. */
public class SharedPreferencesUtils {
  private static final String TAG = "SharedPreferencesUtils";
  // The most keys of settings added from a credential-protected copy that the log names.
  private static final int MAX_LOGGED_KEYS = 20;

  /**
   * Returns the value of an integer preference stored as a string. This is necessary when using a
   * {@link android.preference.ListPreference} to manage an integer preference, since the entries
   * must be String values.
   *
   * @param prefs Shared preferences from which to obtain the value
   * @param res Resources from which to obtain the key and default value
   * @param keyResId Resource identifier for the key
   * @param defaultResId Resource identifier for the default value
   * @return The preference value, or the default value if not set
   */
  public static int getIntFromStringPref(
      SharedPreferences prefs, Resources res, int keyResId, int defaultResId) {
    // A value of another type or a non-number, from an imported file or an older version, reads as
    // the default instead of stopping the screen reader.
    try {
      return Integer.parseInt(
          prefs.getString(res.getString(keyResId), res.getString(defaultResId)));
    } catch (ClassCastException | NumberFormatException e) {
      return Integer.parseInt(res.getString(defaultResId));
    }
  }

  /**
   * Returns the value of a floating point preference stored as a string. This is necessary when
   * using a {@link android.preference.ListPreference} to manage a floating point preference, since
   * the entries must be String values.
   *
   * @param prefs Shared preferences from which to obtain the value
   * @param res Resources from which to obtain the key and default value
   * @param keyResId Resource identifier for the key
   * @param defaultResId Resource identifier for the default value
   * @return The preference value, or the default value if not set
   */
  public static float getFloatFromStringPref(
      SharedPreferences prefs, Resources res, int keyResId, int defaultResId) {
    try {
      return Float.parseFloat(
          prefs.getString(res.getString(keyResId), res.getString(defaultResId)));
    } catch (ClassCastException | NumberFormatException e) {
      return Float.parseFloat(res.getString(defaultResId));
    }
  }

  /**
   * Returns the value of a string preference.
   *
   * @param prefs Shared preferences from which to obtain the value
   * @param res Resources from which to obtain the key and default value
   * @param keyResId Resource identifier for the key
   * @param defaultResId Resource identifier for the default value
   * @return The preference value, or the default value if not set
   */
  public static String getStringPref(
      SharedPreferences prefs, Resources res, int keyResId, int defaultResId) {
    return prefs.getString(
        res.getString(keyResId), ((defaultResId == 0) ? null : res.getString(defaultResId)));
  }

  /**
   * Stores the value of a String preference.
   *
   * @param prefs Shared preferences from which to obtain the value
   * @param res Resources from which to obtain the key and default value
   * @param keyResId Resource identifier for the key
   * @param value The value to store
   */
  public static void putStringPref(
      SharedPreferences prefs, Resources res, int keyResId, String value) {
    final SharedPreferences.Editor editor = prefs.edit();
    editor.putString(res.getString(keyResId), value);
    editor.apply();
  }

  /**
   * Stores the value of a String preference.
   *
   * @param prefs Shared preferences from which to obtain the value
   * @param key the preference key
   * @param value The value to store
   */
  public static void putStringPref(SharedPreferences prefs, String key, String value) {
    final SharedPreferences.Editor editor = prefs.edit();
    editor.putString(key, value);
    editor.apply();
  }

  /**
   * Returns the value of an integer preference.
   *
   * @param prefs Shared preferences from which to obtain the value
   * @param res Resources from which to obtain the key and default value
   * @param keyResId Resource identifier for the key
   * @param defaultResId Resource identifier for the default value
   * @return The preference value, or the default value if not set
   */
  public static int getIntPref(
      SharedPreferences prefs, Resources res, int keyResId, int defaultResId) {
    if (defaultResId == 0) {
      throw new IllegalArgumentException("defaultResId should not be 0");
    }
    return prefs.getInt(res.getString(keyResId), res.getInteger(defaultResId));
  }

  /**
   * Stores the value of an integer preference.
   *
   * @param prefs Shared preferences from which to obtain the value
   * @param res Resources from which to obtain the key and default value
   * @param keyResId Resource identifier for the key
   * @param value The value to store
   */
  public static void putIntPref(SharedPreferences prefs, Resources res, int keyResId, int value) {
    final SharedPreferences.Editor editor = prefs.edit();
    editor.putInt(res.getString(keyResId), value);
    editor.apply();
  }

  /**
   * Returns the value of a boolean preference.
   *
   * @param prefs Shared preferences from which to obtain the value
   * @param res Resources from which to obtain the key and default value
   * @param keyResId Resource identifier for the key
   * @param defaultResId Resource identifier for the default value
   * @return The preference value, or the default value if not set
   */
  public static boolean getBooleanPref(
      SharedPreferences prefs, Resources res, int keyResId, int defaultResId) {
    return prefs.getBoolean(res.getString(keyResId), res.getBoolean(defaultResId));
  }

  /**
   * Returns the value of a boolean preference.
   *
   * @param prefs Shared preferences from which to obtain the value
   * @param res Resources from which to obtain the key and default value
   * @param keyResId Resource identifier for the key
   * @param defaultValue The default value
   * @return The preference value, or the default value if not set
   */
  public static boolean getBooleanPref(
      SharedPreferences prefs, Resources res, int keyResId, boolean defaultValue) {
    return prefs.getBoolean(res.getString(keyResId), defaultValue);
  }

  /**
   * Stores the value of a boolean preference.
   *
   * @param prefs Shared preferences from which to obtain the value
   * @param res Resources from which to obtain the key and default value
   * @param keyResId Resource identifier for the key
   * @param value The value to store
   */
  public static void putBooleanPref(
      SharedPreferences prefs, Resources res, int keyResId, boolean value) {
    storeBooleanAsync(prefs, res.getString(keyResId), value);
  }

  /**
   * Stores the value of a boolean preference async.
   *
   * @param prefs Shared preferences from which to obtain the value
   * @param key The pref key
   * @param value The value to store
   */
  public static void storeBooleanAsync(SharedPreferences prefs, String key, boolean value) {
    SharedPreferences.Editor editor = prefs.edit();
    editor.putBoolean(key, value);
    editor.apply();
  }

  /**
   * Gets the appropriate SharedPreferences depending on the device capabilities. On systems that
   * support device-protected storage (Android N or later with compatible device), returns
   * SharedPreferences backed by device-protected storage. Otherwise, returns SharedPreferences
   * backed by a standard credential-protected storage context.
   */
  public static SharedPreferences getSharedPreferences(Context context) {
    // Android keeps one instance per preferences file, so the one found last for the same
    // application is the same instance. Finding it again creates a device-protected context and
    // works out the file's path, on every call, which SandFly makes for most events and keys.
    Context app = context.getApplicationContext();
    DefaultPreferences cached = defaultPreferences;
    if (app != null && cached != null && cached.app == app) {
      return cached.prefs;
    }
    SharedPreferences prefs;
    Context deContext = ContextCompat.createDeviceProtectedStorageContext(context);
    if (deContext != null) {
      prefs = PreferenceManager.getDefaultSharedPreferences(deContext);
    } else {
      prefs = PreferenceManager.getDefaultSharedPreferences(context);
    }
    if (app != null) {
      defaultPreferences = new DefaultPreferences(app, prefs);
    }
    return prefs;
  }

  /** The default preferences that {@link #getSharedPreferences(Context)} found last, and their app. */
  private static final class DefaultPreferences {
    final Context app;
    final SharedPreferences prefs;

    DefaultPreferences(Context app, SharedPreferences prefs) {
      this.app = app;
      this.prefs = prefs;
    }
  }

  private static volatile DefaultPreferences defaultPreferences;

  /**
   * Gets the appropriate SharedPreferences depending on the device capabilities by {@code name}. On
   * systems that support device-protected storage (Android N or later with compatible device),
   * returns SharedPreferences backed by device-protected storage. Otherwise, returns
   * SharedPreferences backed by a standard credential-protected storage context.
   */
  public static SharedPreferences getSharedPreferences(Context context, String name) {
    Context deContext = ContextCompat.createDeviceProtectedStorageContext(context);
    if (deContext != null) {
      return deContext.getSharedPreferences(name, Context.MODE_PRIVATE);
    }
    return context.getSharedPreferences(name, Context.MODE_PRIVATE);
  }

  /**
   * Adds to the default preferences in device-protected storage the settings of a copy of the file
   * in credential-protected storage that the device-protected file doesn't have, and removes the
   * copy. Context.moveSharedPreferencesFrom copied the copy over the device-protected file: a
   * settings screen that wrote a few keys to credential-protected storage reset every other
   * setting at the next start. Credential-protected storage can't be read before the first unlock,
   * so nothing is done then.
   */
  public static void migrateSharedPreferences(Context context) {
    if (context.isDeviceProtectedStorage()) {
      return;
    }
    Context deContext = ContextCompat.createDeviceProtectedStorageContext(context);
    if (deContext == null) {
      return;
    }
    UserManager users = context.getSystemService(UserManager.class);
    if (users != null && !users.isUserUnlocked()) {
      LogUtils.i(TAG, "Locked: credential-protected default preferences not checked");
      return;
    }
    String name = PreferenceManager.getDefaultSharedPreferencesName(context);
    File source = preferencesFile(context, name);
    File sourceBackup = new File(source.getPath() + ".bak");
    if (!source.exists() && !sourceBackup.exists()) {
      LogUtils.i(TAG, "No credential-protected default preferences");
      return;
    }
    File target = preferencesFile(deContext, name);
    LogUtils.w(
        TAG,
        "Credential-protected default preferences found: file %s, backup %s;"
            + " device-protected file %s, backup %s",
        source.exists() ? source.length() + " bytes" : "missing",
        sourceBackup.exists(),
        target.exists() ? target.length() + " bytes" : "missing",
        new File(target.getPath() + ".bak").exists());
    Map<String, ?> values = context.getSharedPreferences(name, Context.MODE_PRIVATE).getAll();
    SharedPreferences targetPrefs = getSharedPreferences(context);
    SharedPreferences.Editor editor = targetPrefs.edit();
    List<String> added = new ArrayList<>();
    for (Map.Entry<String, ?> entry : values.entrySet()) {
      String key = entry.getKey();
      if (key != null && !targetPrefs.contains(key) && put(editor, key, entry.getValue())) {
        added.add(key);
      }
    }
    // Written before the copy is removed, so that a failure loses nothing.
    if (!added.isEmpty() && !editor.commit()) {
      LogUtils.e(TAG, "Cannot write the device-protected default preferences");
      return;
    }
    if (!context.deleteSharedPreferences(name)) {
      LogUtils.w(TAG, "Cannot remove the credential-protected default preferences");
    }
    LogUtils.w(
        TAG,
        "Added %d of %d settings of the credential-protected copy, those not set: %s",
        added.size(),
        values.size(),
        added.size() > MAX_LOGGED_KEYS ? added.subList(0, MAX_LOGGED_KEYS) + "..." : added);
  }

  /** The file of the preferences {@code name} in the storage of {@code context}. */
  private static File preferencesFile(Context context, String name) {
    return new File(new File(context.getDataDir(), "shared_prefs"), name + ".xml");
  }

  /** Puts {@code value} as {@code key}. Returns false for a type preferences can't hold. */
  @SuppressWarnings("unchecked")
  private static boolean put(SharedPreferences.Editor editor, String key, Object value) {
    if (value instanceof String) {
      editor.putString(key, (String) value);
    } else if (value instanceof Boolean) {
      editor.putBoolean(key, (Boolean) value);
    } else if (value instanceof Integer) {
      editor.putInt(key, (Integer) value);
    } else if (value instanceof Long) {
      editor.putLong(key, (Long) value);
    } else if (value instanceof Float) {
      editor.putFloat(key, (Float) value);
    } else if (value instanceof Set) {
      editor.putStringSet(key, (Set<String>) value);
    } else {
      return false;
    }
    return true;
  }

  /** Removes the preferences. */
  public static void remove(SharedPreferences pref, String... keys) {
    for (String key : keys) {
      if (pref.contains(key)) {
        pref.edit().remove(key).apply();
      }
    }
  }
}
