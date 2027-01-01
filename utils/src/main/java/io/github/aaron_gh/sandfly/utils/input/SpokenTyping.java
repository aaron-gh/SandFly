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

package io.github.aaron_gh.sandfly.utils.input;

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
 *
 * <p>Text that the braille keyboard's translation replaced, such as a halant that moves after the
 * consonant typed after it, is recorded apart, with the text before and after, so that the app's
 * report of the replacement isn't echoed either.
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

  private static final class Replacement {
    final String before;
    final String after;
    final long time;

    Replacement(String before, String after, long time) {
      this.before = before;
      this.after = after;
      this.time = time;
    }
  }

  private final List<Record> records = new ArrayList<>();
  private final List<Replacement> replacements = new ArrayList<>();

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

  /**
   * Records that the braille keyboard's translation replaced [before], text it typed, with [after],
   * at [uptimeMs].
   */
  public synchronized void recordReplacement(
      @Nullable CharSequence before, @Nullable CharSequence after, long uptimeMs) {
    if (before == null || after == null || before.length() == 0) {
      return;
    }
    if (replacements.size() >= MAX_RECORDS) {
      replacements.remove(0);
    }
    replacements.add(new Replacement(before.toString(), after.toString(), uptimeMs));
  }

  /**
   * Whether a change at [eventTimeMs] that replaced [removed] with [added] is a replacement, or a
   * run of replacements in a row, that the braille keyboard's translation made: [removed] is part
   * of the text before, and putting [added] in its place gives the text after. Apps report the
   * whole replaced text or only the part that changed. The records it matches, and older ones, are
   * forgotten.
   */
  public synchronized boolean consumeReplacement(
      @Nullable CharSequence removed, @Nullable CharSequence added, long eventTimeMs) {
    while (!replacements.isEmpty() && eventTimeMs - replacements.get(0).time > MAX_AGE_MS) {
      replacements.remove(0);
    }
    if (removed == null || added == null || removed.length() == 0) {
      return false;
    }
    String removedText = removed.toString();
    String addedText = added.toString();
    for (int start = 0; start < replacements.size(); start++) {
      String before = replacements.get(start).before;
      for (int end = start; end < replacements.size(); end++) {
        if (end > start && !replacements.get(end).before.equals(replacements.get(end - 1).after)) {
          // Not one replacement after the other.
          break;
        }
        if (isReplacement(before, replacements.get(end).after, removedText, addedText)) {
          replacements.subList(0, end + 1).clear();
          return true;
        }
      }
    }
    return false;
  }

  /** Whether putting [added] in place of [removed], somewhere in [before], gives [after]. */
  @VisibleForTesting
  static boolean isReplacement(String before, String after, String removed, String added) {
    if (after.length() - added.length() != before.length() - removed.length()) {
      // The lengths don't add up.
      return false;
    }
    for (int at = before.indexOf(removed); at >= 0; at = before.indexOf(removed, at + 1)) {
      if (after.startsWith(before.substring(0, at))
          && after.startsWith(added, at)
          && after.endsWith(before.substring(at + removed.length()))) {
        return true;
      }
    }
    return false;
  }

  /** Forgets all records. */
  public synchronized void clear() {
    records.clear();
    replacements.clear();
  }
}
