/* Copyright 2026 SandFly contributors. Licensed under the Apache License, Version 2.0. */
package io.github.aaron_gh.sandfly.braille.interfaces;

import androidx.annotation.Nullable;

/**
 * The screen reader's review cursor, for a braille display that follows it: the display shows the
 * review cursor's line, its commands move the review cursor, and it hears when the cursor moves.
 */
public final class BrailleReview {
  /** Moves and clicks of the review cursor that display commands give. */
  public enum Action {
    PREVIOUS_LINE,
    NEXT_LINE,
    PREVIOUS_WORD,
    NEXT_WORD,
    PREVIOUS_CHARACTER,
    NEXT_CHARACTER,
    TOP,
    BOTTOM,
    CLICK,
    LONG_CLICK,
  }

  /** The review cursor's line and the cursor's offset in it. */
  public static final class Line {
    public final String text;
    public final int offset;

    public Line(String text, int offset) {
      this.text = text;
      this.offset = offset;
    }
  }

  /** The review cursor. Called on the main thread. */
  public interface Source {
    /** The review cursor's line, or null when the screen has no text. */
    @Nullable
    Line line();

    /** Moves or clicks the review cursor, and says where it is. */
    void perform(Action action);

    /** Moves the review cursor to {@code offset} in its line. */
    void moveToOffset(int offset);
  }

  private static volatile @Nullable Source source;
  private static volatile @Nullable Runnable listener;

  private BrailleReview() {}

  public static void setSource(@Nullable Source value) {
    source = value;
  }

  public static @Nullable Source source() {
    return source;
  }

  /** Set by the braille display: told when the review cursor moves. */
  public static void setListener(@Nullable Runnable value) {
    listener = value;
  }

  /** Called by the review cursor when it moves or reads the screen again. */
  public static void changed() {
    Runnable current = listener;
    if (current != null) {
      current.run();
    }
  }
}
