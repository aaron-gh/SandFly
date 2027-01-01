/*
 * Copyright 2027 SandFly contributors
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package io.github.aaron_gh.sandfly.brailleime.input;

import static io.github.aaron_gh.sandfly.braille.common.translate.BrailleTranslateUtils.getDotsDescription;

import android.content.res.Resources;
import androidx.annotation.Nullable;
import io.github.aaron_gh.sandfly.braille.interfaces.BrailleCharacter;
import io.github.aaron_gh.sandfly.brailleime.R;
import io.github.aaron_gh.sandfly.brailleime.input.Swipe.Direction;
import java.util.Locale;
import java.util.function.Predicate;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * A one-finger swipe that starts on a dot: where a tap types that dot. It has no action by default;
 * a one-finger swipe counts as one only when the gesture of its dot and direction has an action, and
 * is a plain {@link Swipe} otherwise.
 */
public class DotStartSwipe implements Gesture {
  private static final Pattern REGEX_PATTERN =
      Pattern.compile("start_dot(?<dot>[1-8])_swipe_(?<direction>[A-Za-z]+)_1");

  /** The highest dot number, of eight-dot braille. */
  public static final int MAX_DOT = 8;

  private final Swipe swipe;
  private final int dot;

  /** A swipe in {@code direction} that starts on {@code dot}, from 1 to {@link #MAX_DOT}. */
  public DotStartSwipe(Direction direction, int dot) {
    if (!isDot(dot)) {
      throw new IllegalArgumentException("Invalid dot " + dot);
    }
    this.swipe = new Swipe(direction, /* touchCount= */ 1);
    this.dot = dot;
  }

  /** The gesture saved as {@code id}; throws IllegalArgumentException when it is not one. */
  public DotStartSwipe(String id) {
    Matcher matcher = REGEX_PATTERN.matcher(id);
    if (!matcher.matches()) {
      throw new IllegalArgumentException("Invalid id");
    }
    this.swipe =
        new Swipe(
            Direction.valueOf(matcher.group("direction").toUpperCase(Locale.ENGLISH)),
            /* touchCount= */ 1);
    this.dot = Integer.parseInt(matcher.group("dot"));
  }

  /**
   * The gesture that {@code swipe}, which started on {@code startDot} (0 when on none), makes: the
   * swipe from that dot when {@code hasAction} says it has an action, otherwise the plain swipe.
   * Only one-finger swipes start on a dot.
   */
  public static Gesture choose(Swipe swipe, int startDot, Predicate<DotStartSwipe> hasAction) {
    if (swipe.getTouchCount() != 1 || !isDot(startDot)) {
      return swipe;
    }
    DotStartSwipe dotStartSwipe = new DotStartSwipe(swipe.getDirection(), startDot);
    return hasAction.test(dotStartSwipe) ? dotStartSwipe : swipe;
  }

  /** Whether {@code dot} is a dot number, from 1 to {@link #MAX_DOT}. */
  public static boolean isDot(int dot) {
    return dot >= 1 && dot <= MAX_DOT;
  }

  /** The dot the swipe starts on. */
  public int getStartDot() {
    return dot;
  }

  @Override
  public Swipe getSwipe() {
    return new Swipe(swipe);
  }

  /** No dots are held. */
  @Override
  public BrailleCharacter getHeldDots() {
    return new BrailleCharacter();
  }

  /** The swipe starts on the dot it names, so it has no mirrored gesture. */
  @Override
  public Gesture mirrorDots() {
    return new DotStartSwipe(swipe.getDirection(), dot);
  }

  @Override
  public String getDescription(Resources resources) {
    return resources.getString(
        R.string.gesture_dot_start_swipe,
        swipe.getDirection().getDescription(resources),
        getDotsDescription(resources, new BrailleCharacter(dot)));
  }

  @Override
  public String getId() {
    return "start_dot" + dot + "_" + swipe.getId();
  }

  @Override
  public String toString() {
    return "DotStartSwipe{dot=" + dot + ", direction=" + swipe.getDirection() + "}";
  }

  @Override
  public int hashCode() {
    return 37 * swipe.hashCode() + dot;
  }

  @Override
  public boolean equals(@Nullable Object obj) {
    if (!(obj instanceof DotStartSwipe that)) {
      return false;
    }
    return swipe.equals(that.swipe) && dot == that.dot;
  }
}
