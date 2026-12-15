/* Copyright 2026 SandFly contributors. Licensed under the Apache License, Version 2.0. */
package io.github.aaron_gh.sandfly.braille.interfaces;

import androidx.annotation.Nullable;

/**
 * Braille display commands for an explorer that is on, such as SandFly's math and chart
 * explorers: the display offers each command here first, while the explorer's braille is shown.
 */
public final class BrailleExplorerKeys {
  /** Moves of the explorer that display commands give. */
  public enum Action {
    NEXT,
    PREVIOUS,
    ZOOM_IN,
    ZOOM_OUT,
    FIRST,
    LAST,
    ACTIVATE,
    WHERE_AM_I,
    ROUTE,
    EXIT,
    /** Any other command, which ends the explorer and then runs. */
    OTHER,
  }

  /** The explorer that takes commands. */
  public interface Listener {
    /**
     * Handles [action]; [textIndex] is the position in the shown text of a routing key's cell.
     * Returns whether the command is used up.
     */
    boolean onAction(Action action, int textIndex);
  }

  private static volatile @Nullable Listener listener;

  private BrailleExplorerKeys() {}

  public static void start(Listener value) {
    listener = value;
  }

  public static void stop(Listener value) {
    if (listener == value) {
      listener = null;
    }
  }

  /** Offers [action] to the explorer that is on. Returns whether it used the command up. */
  public static boolean offer(Action action, int textIndex) {
    Listener current = listener;
    return current != null && current.onAction(action, textIndex);
  }

  public static boolean isActive() {
    return listener != null;
  }

  private static volatile boolean nemethShown;

  /** Set by the display: whether the equation it shows is in Nemeth rather than UEB. */
  public static void setNemethShown(boolean value) {
    nemethShown = value;
  }

  public static boolean isNemethShown() {
    return nemethShown;
  }
}
