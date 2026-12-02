/*
 * Copyright (C) 2023 Google Inc.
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

package com.google.android.accessibility.brailleime;

import com.google.android.accessibility.braille.common.Constants.BrailleType;
import com.google.auto.value.AutoValue;

/** The options of braille input. */
@AutoValue
public abstract class BrailleInputOptions {
  /** Whether braille input is for tutorial mode. */
  public abstract boolean tutorialMode();

  /** Whether dots should reverse. */
  public abstract boolean reverseDots();

  /** Whether the top and bottom dots of each column trade places. */
  public abstract boolean flipDotsVertically();

  /** The amount of braille dots. Classic braille is 6 while computer braille is 8. */
  public abstract BrailleType brailleType();

  /** Two upright columns of dots, as with a slate and stylus, or {@link SlateLayout#NONE}. */
  public abstract SlateLayout slateLayout();

  /** The dots in two upright columns on a device held upright facing the user. */
  public enum SlateLayout {
    /** The layout follows tabletop or screen-away mode. */
    NONE,
    /** Dots 4 5 6 down the left side and 1 2 3 down the right, as a slate and stylus writes. */
    SLATE,
    /** Dots 1 2 3 down the left side and 4 5 6 down the right, as a cell is read. */
    REVERSE;

    /** The slate layout of {@code touchDots}, or NONE where it isn't one. */
    public static SlateLayout of(com.google.android.accessibility.braille.common.TouchDots touchDots) {
      return switch (touchDots) {
        case SLATE_AND_STYLUS -> SLATE;
        case REVERSE_SLATE_AND_STYLUS -> REVERSE;
        default -> NONE;
      };
    }
  }

  public static Builder builder() {
    return new AutoValue_BrailleInputOptions.Builder()
        .setTutorialMode(false)
        .setBrailleType(BrailleType.SIX_DOT)
        .setReverseDots(false)
        .setFlipDotsVertically(false)
        .setSlateLayout(SlateLayout.NONE);
  }

  /** Builder for {@link BrailleInputOptions}. */
  @AutoValue.Builder
  public abstract static class Builder {
    public abstract Builder setTutorialMode(boolean tutorialMode);

    public abstract Builder setReverseDots(boolean reverseDots);

    public abstract Builder setFlipDotsVertically(boolean flipDotsVertically);

    public abstract Builder setBrailleType(BrailleType brailleType);

    public abstract Builder setSlateLayout(SlateLayout slateLayout);

    public abstract BrailleInputOptions build();
  }
}
