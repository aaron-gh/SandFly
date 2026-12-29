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

package io.github.aaron_gh.sandfly.braille.brltty;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class RawKeyTrackerTest {
  private static final int DOT1 = 0 << 8 | 1;
  private static final int DOT4 = 0 << 8 | 4;
  private static final int SPACE = 0 << 8 | 9;
  private static final int ROCKER = 0 << 8 | 20;
  private static final int ROUTING = 1 << 8;

  private final RawKeyTracker tracker =
      new RawKeyTracker(
          new String[] {
            "0 1 1 Dot1", "0 4 8 Dot4", "0 9 256 Space", "1 255 0 RoutingKey", "0 20 0 LeftRockerUp"
          },
          new BrailleKeyBinding[] {
            new BrailleKeyBinding(BrailleInputEvent.CMD_ROUTE, new String[] {"RoutingKey"}, false, false),
            new BrailleKeyBinding(
                BrailleInputEvent.CMD_LONG_PRESS_ROUTE, new String[] {"RoutingKey"}, true, false),
            new BrailleKeyBinding(
                BrailleInputEvent.CMD_NAV_LINE_PREVIOUS, new String[] {"LeftRockerUp"}, false, false),
          },
          /* textCells= */ 40);

  private void press(long time, int... keys) {
    for (int key : keys) {
      tracker.onKey(key, true, time);
    }
  }

  private void release(long time, int... keys) {
    for (int key : keys) {
      tracker.onKey(key, false, time);
    }
  }

  private static int command(int result) {
    return result & 0xFFFF;
  }

  private static int argument(int result) {
    return result >>> 16;
  }

  @Test
  public void spaceWithDotsIsAChord() {
    press(0, SPACE, DOT4);
    release(10, DOT4, SPACE);
    int result = tracker.poll();
    assertEquals(BrailleInputEvent.CMD_BRAILLE_KEY, command(result));
    assertEquals(BrailleInputEvent.DOTS_WITH_SPACE | 0b1000, argument(result));
    assertEquals(-1, tracker.poll());
  }

  @Test
  public void dotsAloneAndSpaceAloneType() {
    press(0, DOT1);
    release(5, DOT1);
    assertEquals(1 << 16 | BrailleInputEvent.CMD_BRAILLE_KEY, tracker.poll());
    press(10, SPACE);
    release(15, SPACE);
    assertEquals(BrailleInputEvent.CMD_BRAILLE_KEY, tracker.poll());
  }

  @Test
  public void routingKeysRouteAndLongPress() {
    press(0, ROUTING | 5);
    release(50, ROUTING | 5);
    assertEquals(5 << 16 | BrailleInputEvent.CMD_ROUTE, tracker.poll());

    press(100, ROUTING | 45);
    release(150, ROUTING | 45);
    assertEquals(BrailleInputEvent.CMD_ACTIVATE_CURRENT, tracker.poll());

    press(200, ROUTING | 7);
    assertEquals(RawKeyTracker.LONG_PRESS_MS, tracker.longPressDelay(200));
    tracker.checkLongPress(200 + RawKeyTracker.LONG_PRESS_MS);
    assertEquals(7 << 16 | BrailleInputEvent.CMD_LONG_PRESS_ROUTE, tracker.poll());
    release(1000, ROUTING | 7);
    assertEquals(-1, tracker.poll());
  }

  @Test
  public void otherKeysAreCombinationsWithTheirKeyMapCommand() {
    press(0, ROCKER);
    release(5, ROCKER);
    int result = tracker.poll();
    assertEquals(BrailleInputEvent.CMD_KEY_COMBINATION, command(result));
    assertEquals("LeftRockerUp", KeyCombinations.keysOf(argument(result)));
    assertEquals(
        BrailleInputEvent.CMD_NAV_LINE_PREVIOUS, KeyCombinations.defaultCommandOf(argument(result)));

    press(10, SPACE, ROCKER);
    release(15, ROCKER, SPACE);
    result = tracker.poll();
    assertEquals("LeftRockerUp+Space", KeyCombinations.keysOf(argument(result)));
    assertEquals(-1, KeyCombinations.defaultCommandOf(argument(result)));
  }

  @Test
  public void heldDotsAndLineKeysRepeat() {
    press(0, DOT1);
    assertEquals(RawKeyTracker.LONG_PRESS_MS, tracker.longPressDelay(0));
    tracker.checkLongPress(RawKeyTracker.LONG_PRESS_MS);
    assertEquals(1 << 16 | BrailleInputEvent.CMD_BRAILLE_KEY, tracker.poll());
    long next = RawKeyTracker.LONG_PRESS_MS + RawKeyTracker.REPEAT_INTERVAL_MS;
    assertEquals(RawKeyTracker.REPEAT_INTERVAL_MS, tracker.longPressDelay(RawKeyTracker.LONG_PRESS_MS));
    tracker.checkLongPress(next);
    assertEquals(1 << 16 | BrailleInputEvent.CMD_BRAILLE_KEY, tracker.poll());
    release(next + 10, DOT1);
    assertEquals(-1, tracker.poll());

    press(1000, ROCKER);
    tracker.checkLongPress(1000 + RawKeyTracker.LONG_PRESS_MS);
    assertEquals(BrailleInputEvent.CMD_KEY_COMBINATION, command(tracker.poll()));
    release(1600, ROCKER);
    assertEquals(-1, tracker.poll());
  }

  @Test
  public void chordsDoNotRepeat() {
    press(0, SPACE, DOT4);
    assertEquals(-1, tracker.longPressDelay(0));
    release(2000, DOT4, SPACE);
    assertEquals(BrailleInputEvent.CMD_BRAILLE_KEY, command(tracker.poll()));
  }

  @Test
  public void papenmeierSwitchesAreModesOfTheBars() {
    RawKeyTracker papenmeier =
        new RawKeyTracker(
            new String[] {"2 0 0 BarUp1", "3 0 0 LeftSwitchRear", "3 3 0 RightSwitchFront"},
            new BrailleKeyBinding[] {
              new BrailleKeyBinding(
                  BrailleInputEvent.CMD_NAV_LINE_PREVIOUS, new String[] {"BarUp1"}, false, false),
            },
            /* textCells= */ 40);
    int bar = 2 << 8;
    int leftRear = 3 << 8;
    int rightFront = 3 << 8 | 3;

    // A switch held away from the centre doesn't keep the bar from running.
    papenmeier.onKey(leftRear, true, 0);
    papenmeier.onKey(bar, true, 10);
    papenmeier.onKey(bar, false, 20);
    int result = papenmeier.poll();
    assertEquals(BrailleInputEvent.CMD_KEY_COMBINATION, command(result));
    assertEquals("BarUp1+LeftSwitchRear", KeyCombinations.keysOf(argument(result)));
    assertEquals(
        BrailleInputEvent.CMD_NAVIGATE_BY_READING_GRANULARITY_OR_ADJUST_READING_CONTROL_BACKWARD,
        KeyCombinations.defaultCommandOf(argument(result)));

    papenmeier.onKey(leftRear, false, 30);
    papenmeier.onKey(rightFront, true, 40);
    papenmeier.onKey(bar, true, 50);
    papenmeier.onKey(bar, false, 60);
    result = papenmeier.poll();
    assertEquals("PRESS_KEY:DPAD_UP", KeyCombinations.defaultValueOf(argument(result)));

    // Centred, the bar runs its own command.
    papenmeier.onKey(rightFront, false, 70);
    papenmeier.onKey(bar, true, 80);
    papenmeier.onKey(bar, false, 90);
    result = papenmeier.poll();
    assertEquals("BarUp1", KeyCombinations.keysOf(argument(result)));
    assertEquals(
        BrailleInputEvent.CMD_NAV_LINE_PREVIOUS, KeyCombinations.defaultCommandOf(argument(result)));
  }
}
