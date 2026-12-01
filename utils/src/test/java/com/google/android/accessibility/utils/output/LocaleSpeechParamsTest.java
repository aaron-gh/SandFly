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
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.os.Bundle;
import android.speech.tts.Voice;
import com.google.android.accessibility.utils.output.LocaleSpeechParams.Connection;
import com.google.android.accessibility.utils.output.LocaleSpeechParams.Params;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Queue;
import java.util.Set;
import java.util.concurrent.Executor;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

/** Checks how the speech parameters of languages are looked up away from the main thread. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class LocaleSpeechParamsTest {
  private static final String ENGINE = "org.example.tts";
  private static final String OTHER_ENGINE = "org.example.other";
  private static final Locale ARABIC = new Locale("ar");
  private static final Locale FRENCH = Locale.FRANCE;
  private static final Locale KLINGON = new Locale("tlh");

  private final Queue<Runnable> tasks = new ArrayDeque<>();
  private long now = 1_000_000;

  /** Connections made, with the languages each looked up. */
  private final List<List<Locale>> connections = new ArrayList<>();

  private int closed;
  private boolean refuseConnection;
  private boolean failConnection;
  private boolean throwOnResolve;

  /** The saved languages, by engine. */
  private final Map<String, Map<Locale, Params>> saved = new HashMap<>();

  /** The languages likely to be marked, looked up when an engine connects. */
  private final List<Locale> likely = new ArrayList<>();

  private final LocaleSpeechParams.Store store =
      new LocaleSpeechParams.Store() {
        @Override
        public Map<Locale, Params> load(String engine) {
          return new LinkedHashMap<>(saved.getOrDefault(engine, Map.of()));
        }

        @Override
        public void save(String engine, Map<Locale, Params> found) {
          saved.put(engine, new LinkedHashMap<>(found));
        }
      };

  private final LocaleSpeechParams params = newParams(tasks::add);

  private LocaleSpeechParams newParams(Executor executor) {
    return new LocaleSpeechParams(
        this::connect, executor, () -> now, store, () -> new ArrayList<>(likely));
  }

  private @Nullable Connection connect(String engine) throws Exception {
    if (refuseConnection) {
      return null;
    }
    if (failConnection) {
      throw new IllegalStateException("no engine");
    }
    List<Locale> looked = new ArrayList<>();
    connections.add(looked);
    return new Connection() {
      @Override
      public @Nullable Params resolve(Locale locale) {
        looked.add(locale);
        if (throwOnResolve) {
          throw new IllegalStateException("engine stopped");
        }
        if (locale.equals(KLINGON)) {
          return null;
        }
        return new Params(engine + "-" + locale, locale.getLanguage(), "", "");
      }

      @Override
      public void close() {
        closed++;
      }
    };
  }

  private void runTasks() {
    Runnable task;
    while ((task = tasks.poll()) != null) {
      task.run();
    }
  }

  @Test
  public void unknownLanguage_isLookedUpInTheBackground_andKnownAfterwards() {
    assertNull(params.lookup(ENGINE, ARABIC));
    assertEquals(1, tasks.size());

    runTasks();

    Params arabic = params.lookup(ENGINE, ARABIC);
    assertEquals(ENGINE + "-ar", arabic.voiceName());
    assertEquals("ar", arabic.language());
    assertEquals(1, closed);
    // Known languages don't connect again.
    params.lookup(ENGINE, ARABIC);
    assertTrue(tasks.isEmpty());
  }

  @Test
  public void languagesWaiting_areLookedUpOverOneConnection() {
    params.lookup(ENGINE, ARABIC);
    params.lookup(ENGINE, FRENCH);
    params.lookup(ENGINE, ARABIC);
    assertEquals(1, tasks.size());

    runTasks();

    assertEquals(1, connections.size());
    assertEquals(List.of(ARABIC, FRENCH), connections.get(0));
    assertEquals(1, closed);
  }

  @Test
  public void languageWithoutVoice_isLookedUpAgainOnlyAfterTheRetryTime() {
    params.lookup(ENGINE, KLINGON);
    runTasks();

    assertNull(params.lookup(ENGINE, KLINGON));
    assertTrue(tasks.isEmpty());

    now += LocaleSpeechParams.RETRY_MS;
    assertNull(params.lookup(ENGINE, KLINGON));
    assertEquals(1, tasks.size());
  }

  @Test
  public void failedConnection_leavesTheWaitingLanguagesForTheRetryTime() {
    failConnection = true;
    params.lookup(ENGINE, ARABIC);
    runTasks();
    failConnection = false;

    assertNull(params.lookup(ENGINE, ARABIC));
    assertTrue(tasks.isEmpty());

    now += LocaleSpeechParams.RETRY_MS;
    params.lookup(ENGINE, ARABIC);
    runTasks();
    assertEquals(ENGINE + "-ar", params.lookup(ENGINE, ARABIC).voiceName());
  }

  @Test
  public void refusedConnection_isTriedAgainShortlyAfter() {
    refuseConnection = true;
    params.lookup(ENGINE, ARABIC);
    runTasks();
    refuseConnection = false;

    // Not at once, so that each utterance doesn't start a task while the engine is busy.
    params.lookup(ENGINE, ARABIC);
    assertTrue(tasks.isEmpty());

    now += LocaleSpeechParams.CONNECT_AGAIN_MS;
    params.lookup(ENGINE, ARABIC);
    runTasks();
    assertEquals(ENGINE + "-ar", params.lookup(ENGINE, ARABIC).voiceName());
  }

  @Test
  public void anotherEngine_forgetsTheLanguagesOfTheFirst() {
    params.lookup(ENGINE, ARABIC);
    runTasks();

    assertNull(params.lookup(OTHER_ENGINE, ARABIC));
    runTasks();

    assertEquals(OTHER_ENGINE + "-ar", params.lookup(OTHER_ENGINE, ARABIC).voiceName());
    assertNull(params.lookup(ENGINE, ARABIC));
  }

  @Test
  public void engineChange_whileLookingUp_keepsNoneOfTheFirstEnginesLanguages() {
    params.lookup(ENGINE, ARABIC);
    Runnable firstTask = tasks.poll();
    // The engine changes before the first task runs: a task for the new engine starts at once.
    params.lookup(OTHER_ENGINE, FRENCH);
    assertEquals(1, tasks.size());

    firstTask.run();
    runTasks();

    assertEquals(1, connections.size());
    assertEquals(List.of(FRENCH), connections.get(0));
    assertEquals(OTHER_ENGINE + "-fr_FR", params.lookup(OTHER_ENGINE, FRENCH).voiceName());
  }

  @Test
  public void waitingLanguages_areBounded() {
    for (int i = 0; i < LocaleSpeechParams.MAX_PENDING + 5; i++) {
      params.lookup(ENGINE, new Locale("x" + i));
    }
    runTasks();

    assertEquals(LocaleSpeechParams.MAX_PENDING, connections.get(0).size());
  }

  @Test
  public void keptLanguages_areBounded_leastRecentlyUsedFirst() {
    for (int i = 0; i <= LocaleSpeechParams.MAX_LOCALES; i++) {
      params.lookup(ENGINE, new Locale("x" + i));
      runTasks();
    }

    assertNull(params.lookup(ENGINE, new Locale("x0")));
    assertEquals(ENGINE + "-x1", params.lookup(ENGINE, new Locale("x1")).voiceName());
  }

  @Test
  public void voicesListed_forgetLanguagesWhoseVoiceIsGone_andThoseWithout() {
    params.lookup(ENGINE, ARABIC);
    params.lookup(ENGINE, FRENCH);
    params.lookup(ENGINE, KLINGON);
    runTasks();

    Set<String> voices = new HashSet<>();
    voices.add(ENGINE + "-ar");
    params.onVoicesListed(voices);
    // The change is saved.
    runTasks();
    assertEquals(Set.of(ARABIC), saved.get(ENGINE).keySet());

    assertEquals(ENGINE + "-ar", params.lookup(ENGINE, ARABIC).voiceName());
    assertTrue(tasks.isEmpty());
    assertNull(params.lookup(ENGINE, FRENCH));
    assertNull(params.lookup(ENGINE, KLINGON));
    // Both are looked up again at once.
    runTasks();
    assertEquals(List.of(FRENCH, KLINGON), connections.get(1));
  }

  @Test
  public void shutdown_stopsLookingUp_andClosesTheConnection() {
    params.lookup(ENGINE, ARABIC);
    params.shutdown();
    runTasks();

    assertTrue(connections.isEmpty());
    assertNull(params.lookup(ENGINE, ARABIC));
    assertTrue(tasks.isEmpty());
  }

  @Test
  public void rejectedTask_isStartedAgainAtTheNextLookup() {
    LocaleSpeechParams rejecting =
        newParams(
            runnable -> {
              throw new java.util.concurrent.RejectedExecutionException();
            });
    assertNull(rejecting.lookup(ENGINE, ARABIC));
    assertNull(rejecting.lookup(ENGINE, ARABIC));
    assertTrue(connections.isEmpty());
  }

  @Test
  public void params_areThoseSetLanguageSets() {
    Voice voice = new Voice("ar-xa-x-arz-local", new Locale("ar", "EG"), 400, 200, false, null);

    Params params = Params.of(voice);
    Bundle bundle = new Bundle();
    params.putInto(bundle);

    assertEquals("ar-xa-x-arz-local", bundle.getString(LocaleSpeechParams.KEY_VOICE_NAME));
    assertEquals("ara", bundle.getString(LocaleSpeechParams.KEY_LANGUAGE));
    assertEquals("EGY", bundle.getString(LocaleSpeechParams.KEY_COUNTRY));
    assertEquals("", bundle.getString(LocaleSpeechParams.KEY_VARIANT));
    assertNull(Params.of(null));
  }

  @Test
  public void params_keys_matchTheEngineKeys() {
    // TextToSpeech.Engine hides these keys; their values are part of the engine interface.
    assertEquals("voiceName", LocaleSpeechParams.KEY_VOICE_NAME);
    assertEquals("language", LocaleSpeechParams.KEY_LANGUAGE);
    assertEquals("country", LocaleSpeechParams.KEY_COUNTRY);
    assertEquals("variant", LocaleSpeechParams.KEY_VARIANT);
    assertFalse(LocaleSpeechParams.KEY_VOICE_NAME.isEmpty());
  }

  @Test
  public void foundLanguages_areSaved_andKnownAtOnceAfterARestart() {
    params.lookup(ENGINE, ARABIC);
    params.lookup(ENGINE, KLINGON);
    runTasks();
    assertEquals(Set.of(ARABIC), saved.get(ENGINE).keySet());

    LocaleSpeechParams restarted = newParams(tasks::add);
    restarted.prepare(ENGINE);
    runTasks();

    assertEquals(ENGINE + "-ar", restarted.lookup(ENGINE, ARABIC).voiceName());
  }

  @Test
  public void prepare_looksUpTheLikelyLanguages_andTheSavedOnesAgain_overOneConnection() {
    saved.put(ENGINE, new LinkedHashMap<>(Map.of(FRENCH, new Params("old-fr", "fr", "", ""))));
    likely.add(ARABIC);
    likely.add(FRENCH);

    params.prepare(ENGINE);
    runTasks();

    assertEquals(1, connections.size());
    // The likely languages not known yet first, then the saved ones again.
    assertEquals(List.of(ARABIC, FRENCH), connections.get(0));
    assertEquals(ENGINE + "-ar", params.lookup(ENGINE, ARABIC).voiceName());
    assertEquals(ENGINE + "-fr_FR", params.lookup(ENGINE, FRENCH).voiceName());
    assertEquals(ENGINE + "-fr_FR", saved.get(ENGINE).get(FRENCH).voiceName());
  }

  @Test
  public void savedLanguage_whoseVoiceIsGone_isForgotten() {
    saved.put(ENGINE, new LinkedHashMap<>(Map.of(KLINGON, new Params("old-tlh", "tlh", "", ""))));

    params.prepare(ENGINE);
    runTasks();

    assertNull(params.lookup(ENGINE, KLINGON));
    assertTrue(saved.get(ENGINE).isEmpty());
  }

  @Test
  public void speechLookups_comeBeforeTheLikelyLanguages() {
    likely.add(FRENCH);
    params.prepare(ENGINE);
    params.lookup(ENGINE, ARABIC);
    runTasks();

    assertEquals(List.of(ARABIC, FRENCH), connections.get(0));
  }

  @Test
  public void likelyLanguages_areBounded() {
    for (int i = 0; i < LocaleSpeechParams.MAX_LOCALES + 10; i++) {
      likely.add(new Locale("x" + i));
    }
    params.prepare(ENGINE);
    runTasks();

    assertEquals(LocaleSpeechParams.MAX_LOCALES, connections.get(0).size());
  }

  @Test
  public void prepare_sameEngineAgain_looksNothingUpAgain() {
    likely.add(ARABIC);
    params.prepare(ENGINE);
    runTasks();

    params.prepare(ENGINE);

    assertTrue(tasks.isEmpty());
    assertEquals(1, connections.size());
  }

  @Test
  public void refusedConnection_stillLoadsTheSavedLanguages() {
    saved.put(ENGINE, new LinkedHashMap<>(Map.of(ARABIC, new Params("saved-ar", "ara", "", ""))));
    refuseConnection = true;

    params.prepare(ENGINE);
    runTasks();

    assertEquals("saved-ar", params.lookup(ENGINE, ARABIC).voiceName());
  }

  @Test
  public void failedLookup_ofASavedLanguage_keepsItsVoice() {
    saved.put(ENGINE, new LinkedHashMap<>(Map.of(FRENCH, new Params("saved-fr", "fra", "", ""))));
    throwOnResolve = true;

    params.prepare(ENGINE);
    runTasks();

    assertEquals("saved-fr", params.lookup(ENGINE, FRENCH).voiceName());
  }
}
