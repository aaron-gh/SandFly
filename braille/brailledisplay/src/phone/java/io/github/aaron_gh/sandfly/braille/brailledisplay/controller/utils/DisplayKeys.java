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

package io.github.aaron_gh.sandfly.braille.brailledisplay.controller.utils;

import static io.github.aaron_gh.sandfly.braille.common.translate.BrailleTranslateUtils.getDotsDescription;

import android.content.Context;
import android.content.res.Resources;
import androidx.annotation.Nullable;
import io.github.aaron_gh.sandfly.braille.brailledisplay.R;
import io.github.aaron_gh.sandfly.braille.brailledisplay.SupportedCommand;
import io.github.aaron_gh.sandfly.braille.brltty.BrailleDisplayProperties;
import io.github.aaron_gh.sandfly.braille.brltty.BrailleInputEvent;
import io.github.aaron_gh.sandfly.braille.brltty.BrailleKeyBinding;
import io.github.aaron_gh.sandfly.braille.common.DisplayChords;
import io.github.aaron_gh.sandfly.braille.common.DisplayKeyOverrides;
import io.github.aaron_gh.sandfly.braille.interfaces.BrailleCharacter;
import io.github.aaron_gh.sandfly.braille.interfaces.ScreenReaderCommands;
import java.util.ArrayList;
import java.util.List;

/** Braille display keys that can be assigned to commands, and their descriptions. */
public final class DisplayKeys {
  private static final int DOTS_MASK = 0xFF;

  private DisplayKeys() {}

  /**
   * Returns the {@link DisplayKeyOverrides} key of an input event, or null when the keys that
   * produced it can't be assigned: typing, panning and routing keys, and Space and Backspace
   * pressed together with dots.
   */
  @Nullable
  public static String keyOf(int command, int argument) {
    if (command == BrailleInputEvent.CMD_BRAILLE_KEY) {
      int dots = argument & DOTS_MASK;
      boolean space = (argument & BrailleInputEvent.DOTS_WITH_SPACE) != 0;
      boolean backspace = (argument & BrailleInputEvent.DOTS_WITH_BACKSPACE) != 0;
      if (dots == 0 || space == backspace) {
        return null;
      }
      return space
          ? DisplayKeyOverrides.chordKey(dots)
          : DisplayKeyOverrides.backspaceChordKey(dots);
    }
    if (command < 0 || passesCapture(command)) {
      return null;
    }
    return DisplayKeyOverrides.commandKey(command);
  }

  /**
   * Returns the event of the display command that dots pressed without Space or Backspace run by
   * default, such as Delete for dot 7, or {@code event} when they type.
   */
  public static BrailleInputEvent withDefaultCommand(BrailleInputEvent event) {
    if (event.getCommand() != BrailleInputEvent.CMD_BRAILLE_KEY) {
      return event;
    }
    int argument = event.getArgument();
    if ((argument & (BrailleInputEvent.DOTS_WITH_SPACE | BrailleInputEvent.DOTS_WITH_BACKSPACE))
        != 0) {
      return event;
    }
    int command = DisplayChords.commandOf(/* space= */ false, argument & DOTS_MASK);
    return command == DisplayChords.NO_COMMAND
        ? event
        : new BrailleInputEvent(command, /* argument= */ 0, event.getEventTime());
  }

  /** Returns whether an unbound Space or Backspace chord produced the input event. */
  public static boolean isUnboundChord(int command, int argument) {
    return command == BrailleInputEvent.CMD_BRAILLE_KEY
        && (argument & (BrailleInputEvent.DOTS_WITH_SPACE | BrailleInputEvent.DOTS_WITH_BACKSPACE))
            != 0;
  }

  /**
   * Returns whether panning or routing keys produced the command. They keep working while keys are
   * captured.
   */
  public static boolean passesCapture(int command) {
    return switch (command) {
      case BrailleInputEvent.CMD_NAV_PAN_UP,
          BrailleInputEvent.CMD_NAV_PAN_DOWN,
          BrailleInputEvent.CMD_ROUTE,
          BrailleInputEvent.CMD_LONG_PRESS_ROUTE,
          BrailleInputEvent.CMD_ACTIVATE_CURRENT,
          BrailleInputEvent.CMD_LONG_PRESS_ROUTE_CURRENT ->
          true;
      default -> false;
    };
  }

  /** Returns whether keys can be assigned to the display command. */
  public static boolean isAssignable(int command) {
    return switch (command) {
      case BrailleInputEvent.CMD_NAV_PAN_UP,
          BrailleInputEvent.CMD_NAV_PAN_DOWN,
          BrailleInputEvent.CMD_ROUTE,
          BrailleInputEvent.CMD_LONG_PRESS_ROUTE,
          BrailleInputEvent.CMD_ACTIVATE_CURRENT,
          BrailleInputEvent.CMD_LONG_PRESS_ROUTE_CURRENT,
          BrailleInputEvent.CMD_BRAILLE_KEY,
          BrailleInputEvent.CMD_SELECTION_START,
          BrailleInputEvent.CMD_SELECTION_END,
          BrailleInputEvent.CMD_INCREASE_AUTO_SCROLL_DURATION,
          BrailleInputEvent.CMD_DECREASE_AUTO_SCROLL_DURATION ->
          false;
      default -> command >= 0;
    };
  }

  /**
   * Returns whether {@code key} can be assigned to a command: Space or Backspace with dots, a
   * separate key, or the keys of a display command listed in Braille display commands whose keys
   * can change.
   */
  public static boolean isAssignableKey(Context context, String key) {
    if (DisplayKeyOverrides.chordDotsOf(key) > 0
        || DisplayKeyOverrides.backspaceChordDotsOf(key) > 0) {
      return true;
    }
    int command = DisplayKeyOverrides.commandOf(key);
    if (command < 0) {
      return false;
    }
    if (DisplayKeyOverrides.defaultCommandOf(command) != command) {
      return true;
    }
    return isAssignable(command)
        && find(SupportedCommand.getAvailableSupportedCommands(context), command) != null;
  }

  /** Returns the name of a {@link DisplayKeyOverrides} target, or an empty string if unknown. */
  public static String targetLabel(Context context, String target) {
    int command = DisplayKeyOverrides.commandOf(target);
    if (command >= 0) {
      SupportedCommand supportedCommand = find(SupportedCommand.getAllCommands(context), command);
      return supportedCommand == null
          ? ""
          : supportedCommand.getCommandDescription(context.getResources());
    }
    String value = DisplayKeyOverrides.screenReaderValueOf(target);
    if (value != null) {
      ScreenReaderCommands commands = ScreenReaderCommands.Provider.get();
      String label = commands == null ? null : commands.label(context, value);
      return label == null ? value : label;
    }
    return "";
  }

  @Nullable
  private static SupportedCommand find(List<SupportedCommand> commands, int command) {
    for (SupportedCommand supportedCommand : commands) {
      if (supportedCommand.getCommand() == command) {
        return supportedCommand;
      }
    }
    return null;
  }

  /** Describes keys for the connected display, or for any display when none is connected. */
  public static class Describer {
    private final Context context;
    @Nullable private final BrailleDisplayProperties props;
    @Nullable private final ArrayList<BrailleKeyBinding> sortedBindings;

    public Describer(Context context, @Nullable BrailleDisplayProperties props) {
      this.context = context;
      this.props = props;
      sortedBindings =
          props == null ? null : BrailleKeyBindingUtils.getSortedBindingsForDisplay(props);
    }

    /** Returns how to press {@code key}, or an empty string when the display has no such keys. */
    public String describe(String key) {
      Resources resources = context.getResources();
      int dots = DisplayKeyOverrides.chordDotsOf(key);
      if (dots > 0) {
        return hasBrailleKeyboard() ? describeChord(resources, R.string.bd_key_space, dots) : "";
      }
      dots = DisplayKeyOverrides.backspaceChordDotsOf(key);
      if (dots > 0) {
        return describeChord(resources, R.string.bd_key_backspace, dots);
      }
      int command = DisplayKeyOverrides.commandOf(key);
      if (command < 0) {
        return "";
      }
      // Space chords are keys of their own. Dots without Space, such as dot 7 for Delete, are
      // described with the display's other keys of the command.
      SupportedCommand supportedCommand = find(SupportedCommand.getAllCommands(context), command);
      String dotKeys =
          supportedCommand != null
                  && DisplayChords.hasChord(command)
                  && !DisplayChords.isSpaceChord(command)
                  && hasBrailleKeyboard()
              ? supportedCommand.getKeyDescription(resources)
              : "";
      if (props != null && sortedBindings != null) {
        BrailleKeyBinding binding =
            BrailleKeyBindingUtils.getBrailleKeyBindingForCommand(command, sortedBindings);
        return join(
            dotKeys,
            binding == null
                ? ""
                : BrailleKeyBindingUtils.getFriendlyKeyNamesForCommand(
                    binding, props.getFriendlyKeyNames(), context));
      }
      if (supportedCommand == null) {
        return "";
      }
      return DisplayChords.hasChord(command) ? dotKeys : supportedCommand.getKeyDescription(resources);
    }

    /** Returns whether the connected display, or any display when none is, has braille keys. */
    private boolean hasBrailleKeyboard() {
      return props == null || props.hasBrailleKeyboard();
    }

    /** Returns how to press the keys that run {@code target}, or an empty string for none. */
    public String describeKeysFor(DisplayKeyOverrides overrides, String target) {
      return describeAll(overrides.keysFor(target));
    }

    /**
     * Returns how to press the separate keys that still run display command {@code command}, or an
     * empty string for none.
     */
    public String describeSeparateKeysFor(DisplayKeyOverrides overrides, int command) {
      List<String> keys = new ArrayList<>();
      for (String key : overrides.keysFor(DisplayKeyOverrides.commandTarget(command))) {
        int keyCommand = DisplayKeyOverrides.commandOf(key);
        if (keyCommand >= 0 && DisplayKeyOverrides.defaultCommandOf(keyCommand) != keyCommand) {
          keys.add(key);
        }
      }
      return describeAll(keys);
    }

    /** Joins two key descriptions, either of which can be empty. */
    public String join(String first, String second) {
      if (first.isEmpty()) {
        return second;
      }
      return second.isEmpty()
          ? first
          : context.getString(R.string.bd_commands_delimiter, first, second);
    }

    private String describeAll(List<String> keys) {
      String result = "";
      for (String key : keys) {
        result = join(result, describe(key));
      }
      return result;
    }

    private static String describeChord(Resources resources, int keyName, int dots) {
      String keys =
          resources.getString(
              R.string.bd_commands_delimiter,
              resources.getString(keyName),
              getDotsDescription(resources, new BrailleCharacter((byte) dots)));
      return resources.getString(R.string.bd_commands_press_template, keys);
    }
  }
}
