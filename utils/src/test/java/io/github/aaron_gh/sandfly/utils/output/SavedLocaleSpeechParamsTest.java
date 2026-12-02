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

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.content.SharedPreferences;
import com.google.android.accessibility.utils.output.LocaleSpeechParams.Params;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

/** Checks how the languages found for each engine are saved and loaded. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class SavedLocaleSpeechParamsTest {
  private static final String ENGINE = "org.example.tts";

  private final Map<String, Long> versions = new HashMap<>();
  private final SharedPreferences prefs =
      RuntimeEnvironment.getApplication()
          .getSharedPreferences(SavedLocaleSpeechParams.PREFS_NAME, Context.MODE_PRIVATE);
  private final SavedLocaleSpeechParams store =
      new SavedLocaleSpeechParams(
          prefs,
          engine -> versions.getOrDefault(engine, SavedLocaleSpeechParams.NOT_INSTALLED));

  private static Map<Locale, Params> languages(Locale... locales) {
    Map<Locale, Params> found = new LinkedHashMap<>();
    for (Locale locale : locales) {
      found.put(locale, new Params("voice-" + locale.toLanguageTag(), "ara", "EGY", ""));
    }
    return found;
  }

  @Test
  public void savedLanguages_loadInTheSameOrder() {
    versions.put(ENGINE, 7L);
    Map<Locale, Params> found =
        languages(Locale.forLanguageTag("ar-EG"), Locale.forLanguageTag("sr-Latn"), Locale.FRENCH);

    store.save(ENGINE, found);

    Map<Locale, Params> loaded = store.load(ENGINE);
    assertEquals(found, loaded);
    assertEquals(List.copyOf(found.keySet()), List.copyOf(loaded.keySet()));
  }

  @Test
  public void anotherEngineVersion_loadsNothing() {
    versions.put(ENGINE, 7L);
    store.save(ENGINE, languages(Locale.FRENCH));

    versions.put(ENGINE, 8L);

    assertTrue(store.load(ENGINE).isEmpty());
  }

  @Test
  public void uninstalledEngine_loadsAndSavesNothing() {
    store.save(ENGINE, languages(Locale.FRENCH));

    assertTrue(store.load(ENGINE).isEmpty());
    assertTrue(prefs.getAll().isEmpty());
  }

  @Test
  public void atMostTheKeptNumberOfLanguages_areSaved_theMostRecent() {
    versions.put(ENGINE, 1L);
    Locale[] locales = new Locale[LocaleSpeechParams.MAX_LOCALES + 3];
    for (int i = 0; i < locales.length; i++) {
      locales[i] = Locale.forLanguageTag("x-test" + i);
    }

    store.save(ENGINE, languages(locales));

    Map<Locale, Params> loaded = store.load(ENGINE);
    assertEquals(LocaleSpeechParams.MAX_LOCALES, loaded.size());
    assertTrue(loaded.containsKey(locales[locales.length - 1]));
    assertTrue(!loaded.containsKey(locales[0]));
  }

  @Test
  public void atMostTheKeptNumberOfEngines_areSaved_theLeastRecentDropped() {
    for (int i = 0; i <= SavedLocaleSpeechParams.MAX_ENGINES; i++) {
      versions.put("engine" + i, 1L);
      store.save("engine" + i, languages(Locale.FRENCH));
    }

    assertTrue(store.load("engine0").isEmpty());
    assertEquals(1, store.load("engine1").size());
    assertEquals(1, store.load("engine" + SavedLocaleSpeechParams.MAX_ENGINES).size());
  }

  @Test
  public void fieldsThatDontFitOnALine_areLeftOut() {
    versions.put(ENGINE, 1L);
    Map<Locale, Params> found = new LinkedHashMap<>();
    found.put(Locale.FRENCH, new Params("bad\tname", "fra", "", ""));
    found.put(Locale.GERMAN, new Params("de-voice", "deu", "", ""));

    store.save(ENGINE, found);

    assertEquals(List.of(Locale.GERMAN), List.copyOf(store.load(ENGINE).keySet()));
  }
}
