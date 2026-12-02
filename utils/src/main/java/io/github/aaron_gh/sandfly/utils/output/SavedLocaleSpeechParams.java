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

package com.google.android.accessibility.utils.output;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import androidx.annotation.VisibleForTesting;
import androidx.core.content.pm.PackageInfoCompat;
import com.google.android.accessibility.utils.SharedPreferencesUtils;
import com.google.android.accessibility.utils.output.LocaleSpeechParams.Params;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.ToLongFunction;
import org.checkerframework.checker.nullness.qual.Nullable;

/**
 * Saves the languages {@link LocaleSpeechParams} found, in a preferences file of its own in
 * device-protected storage, so that they are read before the device is first unlocked. Each
 * engine's languages are saved with the engine's version code, and aren't loaded for another
 * version. At most {@link #MAX_ENGINES} engines are kept, the least recently saved dropped first,
 * and {@link LocaleSpeechParams#MAX_LOCALES} languages for each.
 */
final class SavedLocaleSpeechParams implements LocaleSpeechParams.Store {
  @VisibleForTesting static final String PREFS_NAME = "tts_language_voices";
  @VisibleForTesting static final int MAX_ENGINES = 4;

  /** The engines with saved languages, least recently saved first, separated by newlines. */
  private static final String KEY_ENGINES = "engines";

  private static final String VERSION_SUFFIX = "/version";
  private static final String LANGUAGES_SUFFIX = "/languages";

  /** The version code of an engine that isn't installed. */
  @VisibleForTesting static final long NOT_INSTALLED = -1;

  private final SharedPreferences prefs;
  private final ToLongFunction<String> versionOf;

  SavedLocaleSpeechParams(SharedPreferences prefs, ToLongFunction<String> versionOf) {
    this.prefs = prefs;
    this.versionOf = versionOf;
  }

  /** Returns the store for {@code context}'s app. */
  static SavedLocaleSpeechParams of(Context context) {
    Context app = context.getApplicationContext();
    return new SavedLocaleSpeechParams(
        SharedPreferencesUtils.getSharedPreferences(app, PREFS_NAME),
        engine -> {
          try {
            return PackageInfoCompat.getLongVersionCode(
                app.getPackageManager().getPackageInfo(engine, 0));
          } catch (PackageManager.NameNotFoundException e) {
            return NOT_INSTALLED;
          }
        });
  }

  @Override
  public synchronized Map<Locale, Params> load(String engine) {
    Map<Locale, Params> found = new LinkedHashMap<>();
    long version = versionOf.applyAsLong(engine);
    if (version == NOT_INSTALLED
        || !prefs.contains(engine + VERSION_SUFFIX)
        || prefs.getLong(engine + VERSION_SUFFIX, NOT_INSTALLED) != version) {
      return found;
    }
    @Nullable String saved = prefs.getString(engine + LANGUAGES_SUFFIX, null);
    if (saved == null) {
      return found;
    }
    List<String> lines = Arrays.asList(saved.split("\n"));
    // The most recently used are last.
    int from = Math.max(0, lines.size() - LocaleSpeechParams.MAX_LOCALES);
    for (String line : lines.subList(from, lines.size())) {
      String[] fields = line.split("\t", -1);
      if (fields.length != 5 || fields[0].isEmpty() || fields[1].isEmpty()) {
        continue;
      }
      found.put(
          Locale.forLanguageTag(fields[0]), new Params(fields[1], fields[2], fields[3], fields[4]));
    }
    return found;
  }

  @Override
  public synchronized void save(String engine, Map<Locale, Params> found) {
    long version = versionOf.applyAsLong(engine);
    if (version == NOT_INSTALLED) {
      return;
    }
    StringBuilder languages = new StringBuilder();
    int skip = Math.max(0, found.size() - LocaleSpeechParams.MAX_LOCALES);
    for (Map.Entry<Locale, Params> entry : found.entrySet()) {
      if (skip > 0) {
        skip--;
        continue;
      }
      String tag = entry.getKey().toLanguageTag();
      Params params = entry.getValue();
      String[] fields = {
        tag, params.voiceName(), params.language(), params.country(), params.variant()
      };
      if (!savable(fields)) {
        continue;
      }
      if (languages.length() > 0) {
        languages.append('\n');
      }
      languages.append(String.join("\t", fields));
    }
    List<String> engines = new ArrayList<>(engines());
    engines.remove(engine);
    engines.add(engine);
    SharedPreferences.Editor editor = prefs.edit();
    while (engines.size() > MAX_ENGINES) {
      String dropped = engines.remove(0);
      editor.remove(dropped + VERSION_SUFFIX).remove(dropped + LANGUAGES_SUFFIX);
    }
    editor
        .putString(KEY_ENGINES, String.join("\n", engines))
        .putLong(engine + VERSION_SUFFIX, version)
        .putString(engine + LANGUAGES_SUFFIX, languages.toString())
        .apply();
  }

  /** The engines with saved languages, least recently saved first. */
  private List<String> engines() {
    @Nullable String saved = prefs.getString(KEY_ENGINES, null);
    List<String> engines = new ArrayList<>();
    if (saved != null) {
      for (String engine : saved.split("\n")) {
        if (!engine.isEmpty()) {
          engines.add(engine);
        }
      }
    }
    return engines;
  }

  /** Whether the fields can be saved on one line, separated by tabs. */
  private static boolean savable(String[] fields) {
    for (String field : fields) {
      if (field == null || field.indexOf('\n') >= 0 || field.indexOf('\t') >= 0) {
        return false;
      }
    }
    return true;
  }
}
