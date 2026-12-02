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

package com.google.android.accessibility.utils.input;

import androidx.annotation.VisibleForTesting;
import java.util.ArrayList;
import java.util.List;
import org.checkerframework.checker.nullness.qual.Nullable;

/**
 * Text that the braille keyboard said as it typed it, before the app reported the change, so that
 * the text change isn't echoed a second time.
 *
 * <p>Apps can report several typed characters in one text change, so a change matches a run of
 * recorded texts in a row. Older records before the matched run are dropped with it, as the app
 * never reported them; records expire after {@link #MAX_AGE_MS}.
 */
public final class SpokenTyping {
  @VisibleForTesting static final long MAX_AGE_MS = 2000;
  @VisibleForTesting static final int MAX_RECORDS = 32;

  private static final class Record {
    final String text;
    final long time;

    Record(String text, long time) {
      this.text = text;
      this.time = time;
    }
  }

  private final List<Record> records = new ArrayList<>();

  /** Records that [text] was said at [uptimeMs], as it was typed. */
  public synchronized void record(@Nullable CharSequence text, long uptimeMs) {
    if (text == null || text.length() == 0) {
      return;
    }
    if (records.size() >= MAX_RECORDS) {
      records.remove(0);
    }
    records.add(new Record(text.toString(), uptimeMs));
  }

  /**
   * Whether [added], text added by a change at [eventTimeMs], was all said already as it was
   * typed. The records it matches, and older ones, are forgotten.
   */
  public synchronized boolean consume(@Nullable CharSequence added, long eventTimeMs) {
    while (!records.isEmpty() && eventTimeMs - records.get(0).time > MAX_AGE_MS) {
      records.remove(0);
    }
    if (added == null || added.length() == 0) {
      return false;
    }
    String text = added.toString();
    for (int start = 0; start < records.size(); start++) {
      StringBuilder run = new StringBuilder();
      for (int end = start; end < records.size(); end++) {
        run.append(records.get(end).text);
        if (run.length() > text.length() || !text.startsWith(run.toString())) {
          break;
        }
        if (run.length() == text.length()) {
          records.subList(0, end + 1).clear();
          return true;
        }
      }
    }
    return false;
  }

  /** Forgets all records. */
  public synchronized void clear() {
    records.clear();
  }
}
