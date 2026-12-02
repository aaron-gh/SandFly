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

package com.google.android.accessibility.talkback.gesture;

import java.util.Arrays;

/**
 * How long this touch screen takes to report that a swipe's finger has moved. Some screens keep a
 * landing finger's position for 40 ms or more, so until then a swipe can't be told from a finger
 * held still: a shorter Focus delay would explore every swipe. Learned from the swipes recognized,
 * as the time from the finger down to the first report of another position. Main thread.
 */
public final class SwipeReportDelay {

  // Swipes remembered, the most recent ones.
  private static final int MAX_SAMPLES = 16;

  // Swipes needed before the learned time is used instead of DEFAULT_FLOOR_MS.
  private static final int MIN_SAMPLES = 4;

  /** The shortest touch exploration delay before any swipe has been measured. */
  public static final int DEFAULT_FLOOR_MS = 50;

  // Added to the time most swipes took, for the slower ones.
  private static final int MARGIN_MS = 10;
  private static final int MIN_FLOOR_MS = 10;
  private static final int MAX_FLOOR_MS = 100;

  private final long[] samples = new long[MAX_SAMPLES];
  private int count;
  private int next;

  /** Records that a recognized swipe's finger was first reported elsewhere {@code ms} after down. */
  public void record(long ms) {
    samples[next] = ms;
    next = (next + 1) % MAX_SAMPLES;
    count = Math.min(count + 1, MAX_SAMPLES);
  }

  /**
   * The shortest delay after a finger down at which touch exploration may start without taking
   * most swipes: the time by which four in five of the recent swipes had moved, and a margin.
   */
  public int floorMs() {
    if (count < MIN_SAMPLES) {
      return DEFAULT_FLOOR_MS;
    }
    long[] sorted = Arrays.copyOf(samples, count);
    Arrays.sort(sorted);
    long p80 = sorted[Math.min(count - 1, (count * 4) / 5)];
    return (int) Math.max(MIN_FLOOR_MS, Math.min(MAX_FLOOR_MS, p80 + MARGIN_MS));
  }
}
