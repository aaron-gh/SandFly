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

package io.github.aaron_gh.sandfly.screenreader;

import android.content.Context;
import android.os.SystemClock;
import android.text.TextUtils;
import android.view.accessibility.AccessibilityEvent;
import androidx.annotation.VisibleForTesting;
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat;
import io.github.aaron_gh.sandfly.utils.AccessibilityEventUtils;
import io.github.aaron_gh.sandfly.utils.AccessibilityNodeInfoUtils;
import io.github.aaron_gh.sandfly.utils.PerformActionUtils;
import io.github.aaron_gh.sandfly.utils.Performance.EventId;
import io.github.aaron_gh.sandfly.utils.Role;
import io.github.aaron_gh.sandfly.utils.WebInterfaceUtils;
import io.github.aaron_gh.sandfly.utils.input.TextEventInterpretation;
import io.github.aaron_gh.sandfly.utils.input.TextEventInterpreter;
import io.github.aaron_gh.sandfly.utils.output.EmojiSpeech;
import io.github.aaron_gh.sandfly.libraries.utils.log.LogUtils;
import java.util.ArrayDeque;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.LongSupplier;
import org.checkerframework.checker.nullness.qual.Nullable;

/**
 * Speaks a move by character, word or paragraph through text that the app moves through itself,
 * before the app makes the move, and leaves out the speech of the app's event for it.
 *
 * <p>The app still performs {@code ACTION_NEXT_AT_MOVEMENT_GRANULARITY} or {@code
 * ACTION_PREVIOUS_AT_MOVEMENT_GRANULARITY}, so that its cursor and selection move as before. The
 * moved-over text is worked out from the node's text and the app's position by the rules of
 * Android's iterators ({@link FrameworkTextSegments}), and spoken as the event the app sends for
 * the move would be spoken: a cursor move in a focused edit text, and a traversal elsewhere.
 *
 * <p>The position is the cursor of a focused edit text, read from the node at the start of each
 * move. In other text the app keeps the position, so it is followed here: it is known after
 * SandFly clears the selection on locking navigation to the item, and after the app's traversal
 * event for a move that was not spoken first. A move the app reports differently is spoken from
 * the app's event, which cuts off the first speech, and stops speaking first in that text until
 * navigation is locked to an item again.
 *
 * <p>Not spoken first: lines, which need the app's layout; web content; passwords; edit texts
 * showing a hint or holding a selection; selection mode; words in text split by dictionary, or with
 * emoji words that SandFly names; characters that are emoji.
 *
 * <p>Where the app's move would go elsewhere than SandFly's, SandFly sets the cursor or selection
 * and says the move itself ({@link GranularityTraversal#traverseWhereTheAppMovesElsewhere}); the
 * app's selection event for it is then left out ({@link #onMovedBySandFly}).
 */
public final class FrameworkTextMoves {

  private static final String TAG = "FrameworkTextMoves";

  /** Speaks the events made here, as the app's events would be spoken. */
  public interface Speaker {
    /** Whether a cursor move is spoken now. It is not while voice recognition is active. */
    boolean canSpeak();

    /** Speaks {@code event}, made here for {@code node}, as {@code interpretation} says. */
    void speak(
        AccessibilityEvent event,
        AccessibilityNodeInfoCompat node,
        TextEventInterpretation interpretation,
        @Nullable EventId eventId);

    /** Stops the speech of a move that the app did not make. */
    void stop();
  }

  private final Context context;
  private final Records<AccessibilityNodeInfoCompat> records =
      new Records<>(SystemClock::uptimeMillis);
  private @Nullable Speaker speaker;

  FrameworkTextMoves(Context context) {
    this.context = context;
  }

  void setSpeaker(@Nullable Speaker speaker) {
    this.speaker = speaker;
  }

  /** Forgets all positions and moves, when navigation is no longer locked to an item. */
  void clear() {
    records.clear();
  }

  /** Told that SandFly cleared the selection of {@code nodes}: the app's next move starts afresh. */
  void onSelectionCleared(List<AccessibilityNodeInfoCompat> nodes) {
    for (AccessibilityNodeInfoCompat node : nodes) {
      records.setNoPosition(node);
    }
  }

  /** Told that SandFly moved the cursor of {@code node} other than by a move spoken here. */
  void onCursorSet(AccessibilityNodeInfoCompat node) {
    records.forget(node);
  }

  /**
   * The app's position in {@code node}, text other than an edit text, where its last move ended, or
   * -1 if that isn't known.
   */
  int position(AccessibilityNodeInfoCompat node) {
    return Math.max(records.position(node), Records.NO_POSITION);
  }

  /**
   * The app's position in {@code node}, text other than an edit text: where its last move ended,
   * {@link Records#NO_POSITION}, or {@link Records#UNKNOWN}.
   */
  int recordedPosition(AccessibilityNodeInfoCompat node) {
    return records.position(node);
  }

  /**
   * Told that SandFly set the selection of {@code node} to {@code anchor} and {@code cursor} for a
   * move by character or word that it said itself, in place of the app's move. The app's event for
   * the selection is left out, and in text other than an edit text the app's next move starts at
   * {@code cursor}.
   */
  void onMovedBySandFly(AccessibilityNodeInfoCompat node, int anchor, int cursor) {
    records.expectEcho(node, anchor, cursor);
    if (!isEditing(node)) {
      records.setPosition(node, cursor);
    }
  }

  /**
   * Speaks the move at {@code granularity} through {@code node} that the app is about to make, if
   * it can be worked out. {@code focus} is the accessibility focus read from the app for this move,
   * or null.
   *
   * @return the move spoken, to pass to {@link #onMoveDone}, or null if nothing was spoken
   */
  @Nullable Move speakFirst(
      AccessibilityNodeInfoCompat node,
      @Nullable AccessibilityNodeInfoCompat focus,
      int granularity,
      boolean forward,
      boolean selectionMode,
      @Nullable EventId eventId) {
    Speaker speaker = this.speaker;
    if (speaker == null
        || selectionMode
        || !FrameworkTextSegments.supports(granularity)
        || (node.getMovementGranularities() & granularity) == 0
        || node.isPassword()
        || WebInterfaceUtils.isWebContainer(node)) {
      return null;
    }
    @Nullable Move move;
    try {
      move = predict(node, focus, granularity, forward);
    } catch (RuntimeException e) {
      LogUtils.e(TAG, "Cannot work out the move: %s", e);
      return null;
    }
    if (move == null || !speaker.canSpeak()) {
      return null;
    }
    long now = SystemClock.uptimeMillis();
    if (move.editing
        && granularity == AccessibilityNodeInfoCompat.MOVEMENT_GRANULARITY_CHARACTER) {
      // The phonetic word chosen with or in place of a letter is for a move by character.
      PerformActionUtils.setLastCharacterMove(now);
    }
    LogUtils.d(
        TAG,
        "Speak move first: editing=%s granularity=%d forward=%s range=%d-%d",
        move.editing,
        granularity,
        forward,
        move.start,
        move.end);
    records.onSpoken(
        node,
        new Records.Pending<>(
            node, move.editing, forward, granularity, move.start, move.end, move.cursorAfter, now));
    speaker.speak(eventFor(move, node, now), node, move.interpretation, eventId);
    return move;
  }

  /** Told whether the app made a move at the granularity, spoken first as {@code move} or not. */
  void onMoveDone(AccessibilityNodeInfoCompat node, @Nullable Move move, boolean moved) {
    if (move != null) {
      if (!moved) {
        LogUtils.i(TAG, "The app did not make the move spoken first");
        records.onSpokenMoveFailed(node);
        Speaker speaker = this.speaker;
        if (speaker != null) {
          speaker.stop();
        }
      }
    } else if (moved && !isEditing(node)) {
      records.onUnspokenMove(node);
    }
  }

  /**
   * Whether the move reported by {@code event}, a text selection or traversal event, was spoken
   * first, so that its speech is left out. A move the app made differently is spoken from the
   * event.
   */
  public boolean isSpokenFirst(AccessibilityEvent event) {
    if (records.isEmpty()) {
      return false;
    }
    @Nullable AccessibilityNodeInfoCompat source = AccessibilityEventUtils.sourceCompat(event);
    if (source == null) {
      return false;
    }
    Records.Verdict verdict;
    int from = Math.min(event.getFromIndex(), event.getToIndex());
    int to = Math.max(event.getFromIndex(), event.getToIndex());
    if (event.getEventType() == AccessibilityEvent.TYPE_VIEW_TEXT_TRAVERSED_AT_MOVEMENT_GRANULARITY) {
      boolean forward =
          event.getAction() != AccessibilityNodeInfoCompat.ACTION_PREVIOUS_AT_MOVEMENT_GRANULARITY;
      verdict = records.onTraversed(source, forward, event.getMovementGranularity(), from, to);
    } else {
      verdict = records.onSelection(source, event.getFromIndex(), event.getToIndex());
    }
    if (verdict == Records.Verdict.CORRECTED) {
      LogUtils.i(
          TAG,
          "The app moved other than spoken first: %s %d-%d from %s",
          AccessibilityEventUtils.typeToString(event.getEventType()),
          event.getFromIndex(),
          event.getToIndex(),
          event.getPackageName());
    }
    return verdict == Records.Verdict.SPOKEN;
  }

  /** A move worked out before the app makes it, and what to say for it. */
  static final class Move {
    final boolean editing;
    final int granularity;
    final int start;
    final int end;
    final int cursorAfter;
    final CharSequence text;
    final TextEventInterpretation interpretation;

    Move(
        boolean editing,
        int granularity,
        int start,
        int end,
        int cursorAfter,
        CharSequence text,
        TextEventInterpretation interpretation) {
      this.editing = editing;
      this.granularity = granularity;
      this.start = start;
      this.end = end;
      this.cursorAfter = cursorAfter;
      this.text = text;
      this.interpretation = interpretation;
    }
  }

  /** Whether moves through {@code node} move the cursor of a focused edit text. */
  private static boolean isEditing(AccessibilityNodeInfoCompat node) {
    return Role.getRole(node) == Role.ROLE_EDIT_TEXT && node.isFocused();
  }

  @VisibleForTesting
  @Nullable Move predict(
      AccessibilityNodeInfoCompat node,
      @Nullable AccessibilityNodeInfoCompat focus,
      int granularity,
      boolean forward) {
    boolean editing = isEditing(node);
    AccessibilityNodeInfoCompat textNode;
    int cursor;
    if (editing) {
      // The cursor is read from the node as the move starts: typing and the keyboard move it too.
      if (focus == null || !focus.equals(node) || focus.isShowingHintText()) {
        return null;
      }
      textNode = focus;
      cursor = textNode.getTextSelectionEnd();
      if (cursor < 0 || textNode.getTextSelectionStart() != cursor) {
        return null;
      }
    } else {
      // Text with input focus can be selected by the user, and is spoken from its cursor moves.
      if (node.isEditable() || node.isFocused()) {
        return null;
      }
      textNode = node;
      cursor = records.position(node);
      if (cursor == Records.UNKNOWN) {
        return null;
      }
    }
    @Nullable CharSequence text = AccessibilityNodeInfoUtils.getText(textNode);
    if (TextUtils.isEmpty(text) || cursor > text.length()) {
      return null;
    }
    String string = text.toString();
    if (!editing) {
      // The app's traversal event is spoken from this text.
      @Nullable CharSequence spoken = TextEventInterpreter.getTraversedNodeText(textNode);
      if (spoken == null || !string.equals(spoken.toString())) {
        return null;
      }
    }
    if (granularity == AccessibilityNodeInfoCompat.MOVEMENT_GRANULARITY_WORD
        && (FrameworkTextSegments.hasDictionaryWords(string)
            || (EmojiSpeech.stopsOnEmojiWords() && EmojiSpeech.hasEmojiWords(text)))) {
      return null;
    }
    int @Nullable [] segment =
        FrameworkTextSegments.move(string, granularity, forward, cursor, Locale.getDefault());
    if (segment == null) {
      // At the edge of the text the app's action fails, and the edge is handled as before.
      return null;
    }
    if (granularity == AccessibilityNodeInfoCompat.MOVEMENT_GRANULARITY_CHARACTER
        && EmojiSpeech.emojiAround(context, text, segment[0]) != null) {
      return null;
    }
    int cursorAfter = forward ? segment[1] : segment[0];
    TextEventInterpretation interpretation;
    if (editing) {
      // As TextEventInterpreter interprets the field's selection event for the move.
      interpretation =
          new TextEventInterpretation(TextEventInterpretation.SELECTION_MOVE_CURSOR_NO_SELECTION);
      interpretation.setTraversedText(
          TextEventInterpreter.getSubsequenceWithSpans(
              text, Math.min(cursor, cursorAfter), Math.max(cursor, cursorAfter)));
    } else {
      // As TextEventInterpreter interprets the app's traversal event.
      interpretation =
          new TextEventInterpretation(TextEventInterpretation.SELECTION_TEXT_TRAVERSAL);
      CharSequence traversed;
      if (granularity == AccessibilityNodeInfoCompat.MOVEMENT_GRANULARITY_CHARACTER) {
        int @Nullable [] range =
            TextEventInterpreter.characterRange(context, text, segment[0], segment[1], forward);
        traversed =
            (range == null)
                ? ""
                : TextEventInterpreter.getSubsequenceWithSpans(text, range[0], range[1]);
      } else {
        traversed = TextEventInterpreter.getSubsequenceWithSpans(text, segment[0], segment[1]);
      }
      interpretation.setTraversedText(traversed);
    }
    interpretation.setTextOrDescription(text);
    interpretation.setIsPassword(false);
    interpretation.setReason("Spoken before the app moves");
    interpretation.setReadOnly();
    return new Move(
        editing, granularity, segment[0], segment[1], cursorAfter, text, interpretation);
  }

  /** Makes the event the app sends for {@code move}, without its source. */
  @SuppressWarnings("deprecation") // AccessibilityEvent(int) needs Android 11.
  private static AccessibilityEvent eventFor(
      Move move, AccessibilityNodeInfoCompat node, long time) {
    AccessibilityEvent event;
    if (move.editing) {
      event = AccessibilityEvent.obtain(AccessibilityEvent.TYPE_VIEW_TEXT_SELECTION_CHANGED);
      event.setFromIndex(move.cursorAfter);
      event.setToIndex(move.cursorAfter);
      event.setItemCount(move.text.length());
    } else {
      event =
          AccessibilityEvent.obtain(
              AccessibilityEvent.TYPE_VIEW_TEXT_TRAVERSED_AT_MOVEMENT_GRANULARITY);
      event.setFromIndex(move.start);
      event.setToIndex(move.end);
      event.setAction(
          (move.cursorAfter == move.end)
              ? AccessibilityNodeInfoCompat.ACTION_NEXT_AT_MOVEMENT_GRANULARITY
              : AccessibilityNodeInfoCompat.ACTION_PREVIOUS_AT_MOVEMENT_GRANULARITY);
      event.setMovementGranularity(move.granularity);
    }
    event.setEventTime(time);
    event.setClassName(node.getClassName());
    event.setPackageName(node.getPackageName());
    event.setContentDescription(node.getContentDescription());
    event.getText().add(move.text);
    event.setEnabled(node.isEnabled());
    event.setPassword(false);
    return event;
  }

  /**
   * The app's position in each text moved through, and the moves spoken first whose events have
   * not arrived, for any kind of {@code node}, so that the rules can be tested.
   */
  static final class Records<N> {
    /** The position is not known. */
    static final int UNKNOWN = Integer.MIN_VALUE;

    /** No position: the app's next move starts at the start, or at the end going back. */
    static final int NO_POSITION = -1;

    /** Most items followed at once, more than the items one item's text is moved through in. */
    private static final int MAX_NODES = 64;

    /** Most moves spoken first whose events have not arrived. */
    private static final int MAX_PENDING = 16;

    /** How long a move's events can take to arrive, after which they are not waited for. */
    private static final long MAX_PENDING_AGE_MS = 3000;

    enum Verdict {
      /** The event reports a move spoken first. */
      SPOKEN,
      /** The event is not about a move spoken first. */
      NOT_SPOKEN,
      /** The event reports a move other than the one spoken first. */
      CORRECTED
    }

    /** A move spoken first. */
    static final class Pending<N> {
      final N node;
      final boolean editing;
      final boolean forward;
      final int granularity;
      final int start;
      final int end;
      final int cursorAfter;
      final long time;
      boolean selectionSeen;

      Pending(
          N node,
          boolean editing,
          boolean forward,
          int granularity,
          int start,
          int end,
          int cursorAfter,
          long time) {
        this.node = node;
        this.editing = editing;
        this.forward = forward;
        this.granularity = granularity;
        this.start = start;
        this.end = end;
        this.cursorAfter = cursorAfter;
        this.time = time;
      }

      boolean matches(boolean forward, int granularity, int start, int end) {
        return this.forward == forward
            && this.granularity == granularity
            && this.start == start
            && this.end == end;
      }
    }

    /** The app's position in one text that is not an edit text. */
    private static final class Place {
      int position = UNKNOWN;

      /** Moves not spoken first whose traversal events have not arrived. */
      int unconfirmed;

      /** Whether the position is learned from the event of the last move not spoken first. */
      boolean learning;

      /** Whether the app moved other than spoken first, so nothing more is spoken first. */
      boolean off;
    }

    private final LongSupplier clock;
    private final Map<N, Place> places =
        new LinkedHashMap<N, Place>() {
          @Override
          protected boolean removeEldestEntry(Map.Entry<N, Place> eldest) {
            return size() > MAX_NODES;
          }
        };
    private final ArrayDeque<Pending<N>> pending = new ArrayDeque<>();

    /** A selection SandFly set for a move it said itself, whose event is left out. */
    private static final class Echo<N> {
      final N node;
      final int low;
      final int high;
      final long time;

      Echo(N node, int anchor, int cursor, long time) {
        this.node = node;
        this.low = Math.min(anchor, cursor);
        this.high = Math.max(anchor, cursor);
        this.time = time;
      }
    }

    /** Selections SandFly set whose events have not arrived, oldest first. */
    private final ArrayDeque<Echo<N>> echoes = new ArrayDeque<>();

    Records(LongSupplier clock) {
      this.clock = clock;
    }

    void clear() {
      places.clear();
      pending.clear();
      echoes.clear();
    }

    boolean isEmpty() {
      return places.isEmpty() && pending.isEmpty() && echoes.isEmpty();
    }

    private Place place(N node) {
      Place place = places.get(node);
      if (place == null) {
        place = new Place();
        places.put(node, place);
      }
      return place;
    }

    /** The app's position in {@code node}, {@link #NO_POSITION}, or {@link #UNKNOWN}. */
    int position(N node) {
      Place place = places.get(node);
      return (place == null || place.off || place.unconfirmed > 0) ? UNKNOWN : place.position;
    }

    /** The app has no position in {@code node}, as after SandFly clears its selection. */
    void setNoPosition(N node) {
      setPosition(node, NO_POSITION);
    }

    /**
     * SandFly set the app's position in {@code node} to {@code position}. Events of earlier moves
     * still arriving make it unknown again.
     */
    void setPosition(N node, int position) {
      Place place = place(node);
      place.position = position;
      place.unconfirmed = 0;
      place.learning = false;
    }

    /**
     * SandFly set the selection of {@code node} to {@code anchor} and {@code cursor} and said the
     * move itself, so the next selection event of {@code node} with those ends is left out. An
     * app reports the anchor as the start or the end, whichever it is.
     */
    void expectEcho(N node, int anchor, int cursor) {
      prune();
      if (echoes.size() >= MAX_PENDING) {
        echoes.removeFirst();
      }
      echoes.addLast(new Echo<>(node, anchor, cursor, clock.getAsLong()));
    }

    /**
     * Whether a selection of {@code node} from {@code from} to {@code to} is one SandFly set. It
     * and the selections set before it in the same text are no longer waited for.
     */
    private boolean takeEcho(N node, int from, int to) {
      int low = Math.min(from, to);
      int high = Math.max(from, to);
      Echo<N> match = null;
      for (Echo<N> echo : echoes) {
        if (echo.node.equals(node) && echo.low == low && echo.high == high) {
          match = echo;
          break;
        }
      }
      if (match == null) {
        return false;
      }
      Iterator<Echo<N>> all = echoes.iterator();
      while (all.hasNext()) {
        Echo<N> echo = all.next();
        if (echo.node.equals(node)) {
          all.remove();
          if (echo == match) {
            break;
          }
        }
      }
      return true;
    }

    /**
     * The app's position in {@code node} was set by other means. Events of earlier moves still
     * arriving no longer tell it, until the event of the next move.
     */
    void forget(N node) {
      Place place = place(node);
      place.position = UNKNOWN;
      place.learning = false;
    }

    /** A move through {@code node} that was not spoken first was made. */
    void onUnspokenMove(N node) {
      Place place = place(node);
      place.position = UNKNOWN;
      place.unconfirmed++;
      place.learning = true;
    }

    void onSpoken(N node, Pending<N> move) {
      prune();
      if (pending.size() >= MAX_PENDING) {
        pending.removeFirst();
      }
      pending.addLast(move);
      if (!move.editing) {
        place(node).position = move.cursorAfter;
      }
    }

    /** The app did not make the last move spoken first through {@code node}. */
    void onSpokenMoveFailed(N node) {
      Iterator<Pending<N>> moves = pending.descendingIterator();
      while (moves.hasNext()) {
        if (moves.next().node.equals(node)) {
          moves.remove();
          break;
        }
      }
      turnOff(node);
    }

    private void turnOff(N node) {
      pending.removeIf(move -> move.node.equals(node));
      Place place = place(node);
      place.off = true;
      place.position = UNKNOWN;
    }

    /** The app reported a move over {@code start} to {@code end} of {@code node}. */
    Verdict onTraversed(N node, boolean forward, int granularity, int start, int end) {
      prune();
      boolean any = false;
      Pending<N> match = null;
      for (Pending<N> move : pending) {
        if (move.node.equals(node)) {
          any = true;
          if (move.matches(forward, granularity, start, end)) {
            match = move;
            break;
          }
        }
      }
      if (match != null) {
        // Moves before it whose events did not arrive are not waited for.
        Iterator<Pending<N>> moves = pending.iterator();
        while (moves.hasNext()) {
          Pending<N> move = moves.next();
          if (move.node.equals(node)) {
            moves.remove();
            if (move == match) {
              break;
            }
          }
        }
        return Verdict.SPOKEN;
      }
      if (any) {
        turnOff(node);
        return Verdict.CORRECTED;
      }
      Place place = places.get(node);
      if (place != null && !place.off) {
        if (place.unconfirmed > 0) {
          place.unconfirmed--;
          if (place.unconfirmed == 0 && place.learning) {
            place.position = forward ? end : start;
            place.learning = false;
          }
        } else {
          // A move SandFly did not ask for, or an event from before the position was known.
          place.position = UNKNOWN;
          place.learning = false;
        }
      }
      return Verdict.NOT_SPOKEN;
    }

    /** The app reported the selection of {@code node} as {@code from} to {@code to}. */
    Verdict onSelection(N node, int from, int to) {
      prune();
      if (takeEcho(node, from, to)) {
        return Verdict.SPOKEN;
      }
      for (Pending<N> move : pending) {
        if (move.node.equals(node) && move.editing && !move.selectionSeen) {
          if (from == to && to == move.cursorAfter) {
            move.selectionSeen = true;
            return Verdict.SPOKEN;
          }
          turnOff(node);
          return Verdict.CORRECTED;
        }
      }
      return Verdict.NOT_SPOKEN;
    }

    private void prune() {
      long now = clock.getAsLong();
      while (!pending.isEmpty() && now - pending.peekFirst().time > MAX_PENDING_AGE_MS) {
        pending.removeFirst();
      }
      while (!echoes.isEmpty() && now - echoes.peekFirst().time > MAX_PENDING_AGE_MS) {
        echoes.removeFirst();
      }
    }
  }
}
