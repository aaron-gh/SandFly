/* Copyright 2026 SandFly contributors. Licensed under the Apache License, Version 2.0. */
package io.github.aaron_gh.sandfly.utils;

import static io.github.aaron_gh.sandfly.utils.AccessibilityWindowInfoUtils.WINDOW_ID_NONE;

import android.os.SystemClock;
import io.github.aaron_gh.sandfly.libraries.utils.log.LogUtils;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executor;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Function;
import java.util.function.LongSupplier;
import java.util.function.UnaryOperator;
import org.checkerframework.checker.nullness.qual.Nullable;

/**
 * Limits the main thread's waits for event sources and window roots in windows that left a lookup
 * unanswered.
 *
 * <p>Asking for an event's source or a window's root waits for the window's app, up to 5 seconds
 * when it doesn't answer, and a lookup that got no answer is not remembered, so each further lookup
 * for the same event or window waits again. One window event is looked up several times, which held
 * the main thread for up to 28 seconds while the lock screen and always-on display windows changed
 * after a restart.
 *
 * <p>After a main-thread lookup in a window gets no answer for {@link #UNANSWERED_MS}, further
 * main-thread lookups in that window, of sources and roots alike, run on a worker, one at a time:
 * the main thread waits up to {@link #PROBE_WAIT_MS} for it, and goes on without the node while it
 * runs. The first answer, on time or late, ends this for the window. Other threads always wait for
 * the answer.
 */
final class SourceLookups {
  private static final String TAG = "SourceLookups";

  /** A lookup that returns nothing after this long got no answer from the window. */
  static final long UNANSWERED_MS = 2000;

  /** How long the main thread waits for a lookup in a window that left one unanswered. */
  static final long PROBE_WAIT_MS = 300;

  /** In place of an event type: the lookup asks for the window's root. */
  static final int ROOT = 0;

  /** Windows remembered at once; window ids aren't reused, so old ones only take room. */
  static final int MAX_WINDOWS = 8;

  static final SourceLookups INSTANCE =
      new SourceLookups(new NodeQueryExecutor("SourceLookup", 1, 1), SystemClock::uptimeMillis);

  private final Object lock = new Object();
  private final Executor probes;
  private final LongSupplier clock;

  /** Guarded by {@link #lock}. Oldest first. */
  private final LinkedHashSet<Integer> unansweredWindows = new LinkedHashSet<>();

  /** Guarded by {@link #lock}. Whether a worker lookup is running. */
  private boolean probing;

  SourceLookups(Executor probes, LongSupplier clock) {
    this.probes = probes;
    this.clock = clock;
  }

  /**
   * Returns {@code lookup} applied to {@code event}, or null without the full wait when on the
   * main thread in a window that left a lookup unanswered. {@code event} is an event, or a window
   * when {@code eventType} is {@link #ROOT}. {@code detach} makes a copy of it that stays valid on
   * another thread after the caller is done with it.
   */
  <E, T> @Nullable T lookUp(
      E event,
      int windowId,
      int eventType,
      boolean onMainThread,
      Function<E, @Nullable T> lookup,
      UnaryOperator<E> detach) {
    if (!onMainThread || windowId == WINDOW_ID_NONE) {
      return lookup.apply(event);
    }
    if (isUnanswered(windowId)) {
      return probe(event, windowId, lookup, detach);
    }
    long start = clock.getAsLong();
    T source = lookup.apply(event);
    long took = clock.getAsLong() - start;
    if (source == null && took >= UNANSWERED_MS) {
      synchronized (lock) {
        unansweredWindows.remove(windowId);
        unansweredWindows.add(windowId);
        Iterator<Integer> oldest = unansweredWindows.iterator();
        while (unansweredWindows.size() > MAX_WINDOWS && oldest.hasNext()) {
          oldest.next();
          oldest.remove();
        }
      }
      // Error level, so that published builds log it. No content, only ids and times.
      LogUtils.e(
          TAG,
          "Window %d: no %s after %d ms; further lookups wait at most %d ms",
          windowId,
          (eventType == ROOT)
              ? "root"
              : "source for " + AccessibilityEventUtils.typeToString(eventType),
          took,
          PROBE_WAIT_MS);
    }
    return source;
  }

  boolean isUnanswered(int windowId) {
    synchronized (lock) {
      return unansweredWindows.contains(windowId);
    }
  }

  private <E, T> @Nullable T probe(
      E event, int windowId, Function<E, @Nullable T> lookup, UnaryOperator<E> detach) {
    synchronized (lock) {
      if (probing) {
        return null;
      }
      probing = true;
    }
    E detached;
    try {
      detached = detach.apply(event);
    } catch (RuntimeException e) {
      synchronized (lock) {
        probing = false;
      }
      return null;
    }
    CountDownLatch done = new CountDownLatch(1);
    AtomicReference<@Nullable T> result = new AtomicReference<>();
    try {
      probes.execute(
          () -> {
            long start = clock.getAsLong();
            T source = null;
            try {
              source = lookup.apply(detached);
            } catch (RuntimeException e) {
              // As a window that answered with nothing; on the main thread this was the caller's.
              LogUtils.w(TAG, "Source lookup failed: %s", e);
            } finally {
              long took = clock.getAsLong() - start;
              boolean answered = source != null || took < UNANSWERED_MS;
              synchronized (lock) {
                probing = false;
                if (answered && unansweredWindows.remove(windowId)) {
                  LogUtils.e(TAG, "Window %d answered a lookup in %d ms", windowId, took);
                }
              }
              result.set(source);
              done.countDown();
            }
          });
    } catch (RejectedExecutionException e) {
      synchronized (lock) {
        probing = false;
      }
      return null;
    }
    try {
      if (done.await(PROBE_WAIT_MS, TimeUnit.MILLISECONDS)) {
        return result.get();
      }
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
    }
    return null;
  }
}
