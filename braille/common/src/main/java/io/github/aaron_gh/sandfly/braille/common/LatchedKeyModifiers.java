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

package io.github.aaron_gh.sandfly.braille.common;

import androidx.annotation.Nullable;

/**
 * Control, Alt and Shift turned on for the next key that a Keyboard keys command presses, or the
 * next letter typed on a braille display. The meta state is a mask of KeyEvent META_*_ON flags.
 */
public final class LatchedKeyModifiers {
  private static volatile int metaState;

  /** Dots of the letters a to z, with dot 1 as bit 0. */
  private static final int[] LETTER_DOTS = {
    0x01, 0x03, 0x09, 0x19, 0x11, 0x0B, 0x1B, 0x13, 0x0A, 0x1A, 0x05, 0x07, 0x0D,
    0x1D, 0x15, 0x0F, 0x1F, 0x17, 0x0E, 0x1E, 0x25, 0x27, 0x3A, 0x2D, 0x3D, 0x35,
  };

  private static final int DOT_7 = 0x40;

  private LatchedKeyModifiers() {}

  /** Returns the latched meta state, 0 for none. */
  public static int get() {
    return metaState;
  }

  /** Turns {@code meta} on, or off when it is on, and returns the new state. */
  public static synchronized int toggle(int meta) {
    metaState ^= meta;
    return metaState;
  }

  /** Returns the latched meta state and turns it off. */
  public static synchronized int take() {
    int taken = metaState;
    metaState = 0;
    return taken;
  }

  /** Turns the latched modifiers off. */
  public static void clear() {
    metaState = 0;
  }

  /**
   * Returns the letter, "A" to "Z", that braille {@code dots} write, or null. Dot 7 makes a capital,
   * which a key press sends with Shift, as in eight-dot computer braille.
   */
  @Nullable
  public static String letterOf(int dots) {
    int letterDots = dots & ~DOT_7;
    for (int i = 0; i < LETTER_DOTS.length; i++) {
      if (LETTER_DOTS[i] == letterDots) {
        return String.valueOf((char) ('A' + i));
      }
    }
    return null;
  }

  /** Returns whether {@code dots} include dot 7, the capital of eight-dot computer braille. */
  public static boolean isCapital(int dots) {
    return (dots & DOT_7) != 0;
  }
}
