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

package io.github.aaron_gh.sandfly.utils;

import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.IntPredicate;

/**
 * When to ask again for the root of each window whose root couldn't be fetched, such as a starting
 * window during a long splash screen. Fetching a root waits for the window's app, so asking at every
 * event or check while the app is busy holds up the main thread. The wait is twice as long as the
 * failed fetch took, from 250 ms to 2 s. At most 64 windows are kept; not thread-safe.
 */
public final class RootRetryTimes {
  static final long MIN_DELAY_MS = 250;
  static final long MAX_DELAY_MS = 2_000;
  static final int MAX_WINDOWS = 64;

  private final Map<Integer, Long> retryTimes = new LinkedHashMap<>();

  /** Whether the root of {@code windowId} isn't asked for again yet at {@code now}. */
  public boolean isWaiting(int windowId, long now) {
    Long retryTime = retryTimes.get(windowId);
    return retryTime != null && now < retryTime;
  }

  /**
   * Notes that the root of {@code windowId}, asked for at {@code askedAt}, couldn't be fetched by
   * {@code answeredAt}.
   */
  public void onFailed(int windowId, long askedAt, long answeredAt) {
    long delay = Math.min(MAX_DELAY_MS, Math.max(MIN_DELAY_MS, 2 * (answeredAt - askedAt)));
    retryTimes.remove(windowId);
    if (retryTimes.size() >= MAX_WINDOWS) {
      // The oldest entry, of a window that has most likely closed.
      Iterator<Integer> oldest = retryTimes.keySet().iterator();
      oldest.next();
      oldest.remove();
    }
    retryTimes.put(windowId, answeredAt + delay);
  }

  /** Notes that the root of {@code windowId} was fetched. */
  public void onFetched(int windowId) {
    retryTimes.remove(windowId);
  }

  /** Forgets the windows for which {@code shown} is false. */
  public void retainShown(IntPredicate shown) {
    retryTimes.keySet().removeIf(windowId -> !shown.test(windowId));
  }

  public void clear() {
    retryTimes.clear();
  }

  int size() {
    return retryTimes.size();
  }
}
