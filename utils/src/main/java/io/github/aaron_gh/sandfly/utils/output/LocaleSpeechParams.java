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

import android.os.Bundle;
import android.speech.tts.Voice;
import androidx.annotation.VisibleForTesting;
import com.google.android.libraries.accessibility.utils.log.LogUtils;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Map;
import java.util.MissingResourceException;
import java.util.Set;
import java.util.Collection;
import java.util.Collections;
import java.util.concurrent.Executor;
import java.util.concurrent.RejectedExecutionException;
import java.util.function.LongSupplier;
import java.util.function.Supplier;
import org.checkerframework.checker.nullness.qual.Nullable;

/**
 * The speech parameters that {@link android.speech.tts.TextToSpeech#setLanguage} sets for each
 * language, found once per language and engine over a connection of their own, away from the main
 * thread, and sent with each utterance instead of setting the language on the engine in use.
 * Setting the language calls the engine several times, and an engine such as MultiTTS can take
 * seconds to answer while it speaks, which held up the main thread, and every gesture with it.
 *
 * <p>{@link #lookup} never waits: until a language is found, or when the engine has none for it,
 * it returns null and the text is spoken in the language the engine is set to. A language that
 * wasn't found is looked for again after {@link #RETRY_MS}. At most {@link #MAX_LOCALES} languages
 * are kept, and at most {@link #MAX_PENDING} wait to be looked for. One task at a time looks for
 * them for an engine, and closes its connection when none are left. Thread-safe.
 *
 * <p>The languages found are saved in a {@link Store}, by engine, so that they are known at once
 * after a restart. When an engine connects, {@link #prepare} loads them, and looks up in the
 * background the languages text is likely to be marked with, and the saved ones again, in case a
 * voice was installed or removed since.
 */
final class LocaleSpeechParams {
  private static final String TAG = "LocaleSpeechParams";

  @VisibleForTesting static final int MAX_LOCALES = 32;
  @VisibleForTesting static final int MAX_PENDING = 8;

  /** How long a language the engine didn't give is left before it is looked for again. */
  @VisibleForTesting static final long RETRY_MS = 60_000;

  /** How long lookups wait to connect again after the engine couldn't be connected to then. */
  @VisibleForTesting static final long CONNECT_AGAIN_MS = 2_000;

  // The keys TextToSpeech#setLanguage sets in its own parameters, which each utterance's parameters
  // override. They are hidden in TextToSpeech.Engine.
  @VisibleForTesting static final String KEY_VOICE_NAME = "voiceName";
  @VisibleForTesting static final String KEY_LANGUAGE = "language";
  @VisibleForTesting static final String KEY_COUNTRY = "country";
  @VisibleForTesting static final String KEY_VARIANT = "variant";

  /** The parameters for one language: those of the engine's default voice for it. */
  record Params(String voiceName, String language, String country, String variant) {
    /** Adds the parameters to an utterance's {@code bundle}. */
    void putInto(Bundle bundle) {
      bundle.putString(KEY_VOICE_NAME, voiceName);
      bundle.putString(KEY_LANGUAGE, language);
      bundle.putString(KEY_COUNTRY, country);
      bundle.putString(KEY_VARIANT, variant);
    }

    /**
     * Returns the parameters {@link android.speech.tts.TextToSpeech#setLanguage} sets for {@code
     * voice}, the voice it chose, or null without one.
     */
    static @Nullable Params of(@Nullable Voice voice) {
      if (voice == null || voice.getName() == null || voice.getLocale() == null) {
        return null;
      }
      Locale locale = voice.getLocale();
      String language = "";
      try {
        language = locale.getISO3Language();
      } catch (MissingResourceException e) {
        // Left empty, as setLanguage leaves it.
      }
      String country = "";
      try {
        country = locale.getISO3Country();
      } catch (MissingResourceException e) {
        // Left empty, as setLanguage leaves it.
      }
      return new Params(voice.getName(), language, country, locale.getVariant());
    }
  }

  /** Looks languages up on an engine. */
  interface Connector {
    /**
     * Connects to {@code engine}, or returns null when it can't now, such as while another
     * connection to it is open, so that the languages are looked for at a later lookup. Called on
     * the executor's thread.
     *
     * @throws Exception when the connection fails, so that the waiting languages aren't looked for
     *     again until {@link #RETRY_MS} later
     */
    @Nullable Connection connect(String engine) throws Exception;
  }

  /** A connection to an engine. */
  interface Connection {
    /** Returns the parameters for {@code locale}, or null if the engine has no voice for it. */
    @Nullable Params resolve(Locale locale) throws Exception;

    /** Closes the connection. */
    void close();
  }

  /** Saves the languages found, by engine. */
  interface Store {
    /**
     * Returns the languages saved for {@code engine}, least recently used first, or none if they
     * were saved for another version of it. Called on the executor's thread.
     */
    Map<Locale, Params> load(String engine) throws Exception;

    /**
     * Saves {@code found}, least recently used first, as the languages of {@code engine}. Called on
     * the executor's thread.
     */
    void save(String engine, Map<Locale, Params> found) throws Exception;
  }

  /** A language looked for: its parameters, or null with when it wasn't found. */
  private record Found(@Nullable Params params, long failedAt) {}

  private final Connector connector;
  private final Executor executor;
  private final LongSupplier clock;
  private final Store store;

  /** The languages to look up when an engine connects. Called on the executor's thread. */
  private final Supplier<Collection<Locale>> likelyLocales;

  // Use with this object.
  private @Nullable String engine;
  private final Map<Locale, Found> entries =
      new LinkedHashMap<>(16, 0.75f, /* accessOrder= */ true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<Locale, Found> eldest) {
          return size() > MAX_LOCALES;
        }
      };

  /** Languages speech waits for, looked up first. */
  private final Set<Locale> pending = new LinkedHashSet<>();

  /** Languages looked up in advance, after {@link #pending}. */
  private final Set<Locale> warm = new LinkedHashSet<>();

  /** Whether the saved languages of {@link #engine} are still to be loaded. */
  private boolean loadNeeded;

  /** Whether {@link #warm} is still to be filled, after {@link #prepare}. */
  private boolean warmNeeded;

  /** Whether {@link #entries} changed since they were saved. */
  private boolean changed;

  /**
   * The engine the running task looks languages up on, or null. A task for an engine that hung
   * doesn't keep the languages of the next engine from being looked up.
   */
  private @Nullable String runningTarget;
  private boolean closed;

  /** When a task may start after a connection couldn't be made then; see {@link Connector}. */
  private long connectAgainAt;

  LocaleSpeechParams(
      Connector connector,
      Executor executor,
      LongSupplier clock,
      Store store,
      Supplier<Collection<Locale>> likelyLocales) {
    this.connector = connector;
    this.executor = executor;
    this.clock = clock;
    this.store = store;
    this.likelyLocales = likelyLocales;
  }

  /**
   * Prepares the languages of {@code engine}, as it connects: loads those saved for it, and looks
   * up the likely languages and the saved ones in the background. Doesn't call the engine.
   */
  synchronized void prepare(String engine) {
    if (closed || !switchTo(engine)) {
      return;
    }
    warmNeeded = true;
    startIfNeeded();
  }

  /**
   * Returns the parameters to speak {@code locale} with on {@code engine}, or null if they aren't
   * known, in which case they are looked for unless the engine had none a short time ago. Doesn't
   * call the engine.
   */
  synchronized @Nullable Params lookup(String engine, Locale locale) {
    if (closed) {
      return null;
    }
    switchTo(engine);
    Found entry = entries.get(locale);
    if (entry != null) {
      if (entry.params() != null || clock.getAsLong() - entry.failedAt() < RETRY_MS) {
        return entry.params();
      }
      entries.remove(locale);
    }
    if (pending.size() < MAX_PENDING) {
      pending.add(locale);
    }
    startIfNeeded();
    return null;
  }

  /**
   * Forgets the languages the engine didn't give, and those whose voice isn't in {@code
   * voiceNames}, the voices the engine lists now, as after a voice was installed or removed.
   */
  synchronized void onVoicesListed(Set<String> voiceNames) {
    if (entries
        .values()
        .removeIf(
            entry -> entry.params() == null || !voiceNames.contains(entry.params().voiceName()))) {
      changed = true;
      String target = engine;
      if (target != null && !closed) {
        try {
          executor.execute(() -> saveIfChanged(target));
        } catch (RejectedExecutionException e) {
          // Saved by the next task.
        }
      }
    }
  }

  /** Stops looking for languages and forgets them, as speech is shut down. */
  synchronized void shutdown() {
    closed = true;
    entries.clear();
    pending.clear();
    warm.clear();
  }

  /** Makes {@code engine} the engine of the languages, and returns whether it changed. */
  private boolean switchTo(String engine) {
    if (engine.equals(this.engine)) {
      return false;
    }
    // Another engine's voices aren't this one's.
    this.engine = engine;
    entries.clear();
    pending.clear();
    warm.clear();
    loadNeeded = true;
    warmNeeded = false;
    changed = false;
    connectAgainAt = 0;
    return true;
  }

  /** Starts the task that loads and looks for the waiting languages, if it isn't running. */
  private void startIfNeeded() {
    boolean work = loadNeeded || warmNeeded || !pending.isEmpty() || !warm.isEmpty();
    if (!work
        || engine == null
        || engine.equals(runningTarget)
        || (!loadNeeded && !warmNeeded && clock.getAsLong() < connectAgainAt)) {
      return;
    }
    String target = engine;
    runningTarget = target;
    try {
      executor.execute(() -> look(target));
    } catch (RejectedExecutionException e) {
      // Tried again at the next lookup.
      runningTarget = null;
    }
  }

  /**
   * Loads the saved languages of {@code target} if they aren't yet, fills {@link #warm} after
   * {@link #prepare}, and looks for the waiting languages over one connection.
   */
  private void look(String target) {
    @Nullable Connection connection = null;
    try {
      loadAndWarm(target);
      while (true) {
        Locale locale;
        synchronized (this) {
          if (closed || !target.equals(engine)) {
            return;
          }
          // Left waiting until it is found, so that lookups don't add it again.
          if (!pending.isEmpty()) {
            locale = pending.iterator().next();
          } else if (!warm.isEmpty()) {
            locale = warm.iterator().next();
          } else {
            return;
          }
        }
        if (connection == null) {
          try {
            connection = connector.connect(target);
          } catch (Throwable t) {
            // Also errors such as OutOfMemoryError, which would end the process from this thread.
            LogUtils.w(TAG, "Connecting to %s to look up languages failed: %s", target, t);
            failPending(target);
            return;
          }
          if (connection == null) {
            synchronized (this) {
              connectAgainAt = clock.getAsLong() + CONNECT_AGAIN_MS;
            }
            return;
          }
        }
        @Nullable Params params = null;
        boolean failed = false;
        try {
          params = connection.resolve(locale);
        } catch (Throwable t) {
          LogUtils.w(TAG, "Looking up %s on %s failed: %s", locale, target, t);
          failed = true;
        }
        LogUtils.d(TAG, "%s on %s: %s", locale, target, params);
        synchronized (this) {
          pending.remove(locale);
          warm.remove(locale);
          Found known = entries.get(locale);
          // A saved language whose lookup failed keeps its voice; one the engine no longer has a
          // voice for loses it.
          boolean keep = failed && known != null && known.params() != null;
          if (!closed && target.equals(engine) && !keep) {
            entries.put(locale, new Found(params, params == null ? clock.getAsLong() : 0));
            changed = true;
          }
        }
      }
    } finally {
      if (connection != null) {
        try {
          connection.close();
        } catch (Throwable t) {
          // Closed anyway.
        }
      }
      saveIfChanged(target);
      synchronized (this) {
        if (target.equals(runningTarget)) {
          runningTarget = null;
        }
        // Languages for another engine, added while this one was looked up. Those for the same
        // engine, left when it couldn't connect now, wait for the next lookup.
        if (!closed && engine != null && !engine.equals(target)) {
          startIfNeeded();
        }
      }
    }
  }

  /**
   * Loads the saved languages of {@code target} if they aren't yet, and fills {@link #warm} after
   * {@link #prepare}: first the likely languages not known yet, then the saved ones again.
   */
  private void loadAndWarm(String target) {
    boolean load;
    boolean warmUp;
    synchronized (this) {
      if (closed || !target.equals(engine)) {
        return;
      }
      load = loadNeeded;
      warmUp = warmNeeded;
      loadNeeded = false;
      warmNeeded = false;
    }
    Map<Locale, Params> saved = Collections.emptyMap();
    if (load) {
      try {
        saved = store.load(target);
      } catch (Throwable t) {
        LogUtils.w(TAG, "Loading the languages of %s failed: %s", target, t);
      }
    }
    Collection<Locale> likely = Collections.emptyList();
    if (warmUp) {
      try {
        likely = likelyLocales.get();
      } catch (Throwable t) {
        LogUtils.w(TAG, "Listing the likely languages failed: %s", t);
      }
    }
    synchronized (this) {
      if (closed || !target.equals(engine)) {
        return;
      }
      for (Map.Entry<Locale, Params> entry : saved.entrySet()) {
        if (!entries.containsKey(entry.getKey())) {
          entries.put(entry.getKey(), new Found(entry.getValue(), 0));
        }
      }
      if (!warmUp) {
        return;
      }
      for (Locale locale : likely) {
        if (warm.size() >= MAX_LOCALES) {
          break;
        }
        if (!entries.containsKey(locale)) {
          warm.add(locale);
        }
      }
      for (Locale locale : saved.keySet()) {
        if (warm.size() >= MAX_LOCALES) {
          break;
        }
        warm.add(locale);
      }
    }
  }

  /** Saves the languages found for {@code target}, if they changed since. */
  private void saveIfChanged(String target) {
    Map<Locale, Params> found = new LinkedHashMap<>();
    synchronized (this) {
      if (closed || !changed || !target.equals(engine)) {
        return;
      }
      changed = false;
      for (Map.Entry<Locale, Found> entry : entries.entrySet()) {
        Params params = entry.getValue().params();
        if (params != null) {
          found.put(entry.getKey(), params);
        }
      }
    }
    try {
      store.save(target, found);
    } catch (Throwable t) {
      LogUtils.w(TAG, "Saving the languages of %s failed: %s", target, t);
    }
  }

  /** Notes that the languages waiting for {@code target} weren't found. */
  private synchronized void failPending(String target) {
    if (closed || !target.equals(engine)) {
      return;
    }
    long now = clock.getAsLong();
    for (Iterator<Locale> it = pending.iterator(); it.hasNext(); ) {
      entries.put(it.next(), new Found(null, now));
      it.remove();
    }
    // Looked up again at the next connection of the engine.
    warm.clear();
  }
}
