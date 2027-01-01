/*
 * Copyright 2023 Google Inc.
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

package io.github.aaron_gh.sandfly.brailleime;

import static io.github.aaron_gh.sandfly.braille.common.BrailleImeAction.ADD_NEWLINE;
import static io.github.aaron_gh.sandfly.braille.common.BrailleImeAction.ADD_SPACE_OR_NEXT_ITEM;
import static io.github.aaron_gh.sandfly.braille.common.BrailleImeAction.BEGINNING_OF_PAGE;
import static io.github.aaron_gh.sandfly.braille.common.BrailleImeAction.CHOOSE_FIELD_SUGGESTION;
import static io.github.aaron_gh.sandfly.braille.common.BrailleImeAction.COPY;
import static io.github.aaron_gh.sandfly.braille.common.BrailleImeAction.CUT;
import static io.github.aaron_gh.sandfly.braille.common.BrailleImeAction.DELETE_CHARACTER_OR_PREVIOUS_ITEM;
import static io.github.aaron_gh.sandfly.braille.common.BrailleImeAction.DELETE_WORD;
import static io.github.aaron_gh.sandfly.braille.common.BrailleImeAction.DICTATE;
import static io.github.aaron_gh.sandfly.braille.common.BrailleImeAction.EMOJI_SEARCH;
import static io.github.aaron_gh.sandfly.braille.common.BrailleImeAction.END_OF_PAGE;
import static io.github.aaron_gh.sandfly.braille.common.BrailleImeAction.HELP_AND_OTHER_ACTIONS;
import static io.github.aaron_gh.sandfly.braille.common.BrailleImeAction.HIDE_KEYBOARD;
import static io.github.aaron_gh.sandfly.braille.common.BrailleImeAction.MOVE_CURSOR_BACKWARD;
import static io.github.aaron_gh.sandfly.braille.common.BrailleImeAction.MOVE_CURSOR_FORWARD;
import static io.github.aaron_gh.sandfly.braille.common.BrailleImeAction.NEXT_BRAILLE_MODE;
import static io.github.aaron_gh.sandfly.braille.common.BrailleImeAction.NEXT_BRAILLE_TABLE;
import static io.github.aaron_gh.sandfly.braille.common.BrailleImeAction.NEXT_CHARACTER;
import static io.github.aaron_gh.sandfly.braille.common.BrailleImeAction.NEXT_FIELD_SUGGESTION;
import static io.github.aaron_gh.sandfly.braille.common.BrailleImeAction.NEXT_GRANULARITY;
import static io.github.aaron_gh.sandfly.braille.common.BrailleImeAction.NEXT_LINE;
import static io.github.aaron_gh.sandfly.braille.common.BrailleImeAction.NEXT_WORD;
import static io.github.aaron_gh.sandfly.braille.common.BrailleImeAction.PASTE;
import static io.github.aaron_gh.sandfly.braille.common.BrailleImeAction.PREVIOUS_CHARACTER;
import static io.github.aaron_gh.sandfly.braille.common.BrailleImeAction.PREVIOUS_FIELD_SUGGESTION;
import static io.github.aaron_gh.sandfly.braille.common.BrailleImeAction.PREVIOUS_GRANULARITY;
import static io.github.aaron_gh.sandfly.braille.common.BrailleImeAction.PREVIOUS_LINE;
import static io.github.aaron_gh.sandfly.braille.common.BrailleImeAction.PREVIOUS_WORD;
import static io.github.aaron_gh.sandfly.braille.common.BrailleImeAction.SELECT_ALL;
import static io.github.aaron_gh.sandfly.braille.common.BrailleImeAction.SELECT_CURRENT_TO_END;
import static io.github.aaron_gh.sandfly.braille.common.BrailleImeAction.SELECT_CURRENT_TO_START;
import static io.github.aaron_gh.sandfly.braille.common.BrailleImeAction.SELECT_NEXT_CHARACTER;
import static io.github.aaron_gh.sandfly.braille.common.BrailleImeAction.SELECT_NEXT_LINE;
import static io.github.aaron_gh.sandfly.braille.common.BrailleImeAction.SELECT_NEXT_WORD;
import static io.github.aaron_gh.sandfly.braille.common.BrailleImeAction.SELECT_PREVIOUS_CHARACTER;
import static io.github.aaron_gh.sandfly.braille.common.BrailleImeAction.SELECT_PREVIOUS_LINE;
import static io.github.aaron_gh.sandfly.braille.common.BrailleImeAction.SELECT_PREVIOUS_WORD;
import static io.github.aaron_gh.sandfly.braille.common.BrailleImeAction.SUBMIT_TEXT;
import static io.github.aaron_gh.sandfly.braille.common.BrailleImeAction.SWITCH_KEYBOARD;
import static io.github.aaron_gh.sandfly.braille.common.BrailleImeAction.TOGGLE_ORIENTATION_LOCK;

import android.content.Context;
import androidx.annotation.Nullable;
import io.github.aaron_gh.sandfly.braille.common.BrailleImeAction;
import io.github.aaron_gh.sandfly.braille.common.BrailleUserPreferences;
import io.github.aaron_gh.sandfly.braille.interfaces.BrailleCharacter;
import io.github.aaron_gh.sandfly.brailleime.input.DotHoldSwipe;
import io.github.aaron_gh.sandfly.brailleime.input.DotStartSwipe;
import io.github.aaron_gh.sandfly.brailleime.input.Gesture;
import io.github.aaron_gh.sandfly.brailleime.input.Swipe;
import io.github.aaron_gh.sandfly.brailleime.input.Swipe.Direction;
import io.github.aaron_gh.sandfly.brailleime.input.UnassignedGesture;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableSet;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

/** Collection of braille gestures and actions. */
public final class BrailleImeGestureAction {
  private static final String TAG = "BrailleImeGestureAction";
  private static final int MAX_SWIPE_TOUCH_POINT = 4;
  /** The most fingers of the swipe of a gesture that holds dots with the other hand. */
  private static final int MAX_HOLD_SWIPE_TOUCH_POINT = 3;
  // We assume users are right-handed by default, meaning they would hold the dots with their left
  // fingers and swipe with their right.
  private static final ImmutableMap<BrailleImeAction, Gesture> DEFAULT_ACTION_GESTURE =
      ImmutableMap.<BrailleImeAction, Gesture>builder()
          .put(MOVE_CURSOR_BACKWARD, new Swipe(Direction.UP, /* touchCount= */ 1))
          .put(MOVE_CURSOR_FORWARD, new Swipe(Direction.DOWN, /* touchCount= */ 1))
          .put(ADD_SPACE_OR_NEXT_ITEM, new Swipe(Direction.RIGHT, /* touchCount= */ 1))
          .put(DELETE_CHARACTER_OR_PREVIOUS_ITEM, new Swipe(Direction.LEFT, /* touchCount= */ 1))
          .put(SUBMIT_TEXT, new Swipe(Direction.UP, /* touchCount= */ 2))
          .put(HIDE_KEYBOARD, new Swipe(Direction.DOWN, /* touchCount= */ 2))
          .put(ADD_NEWLINE, new Swipe(Direction.RIGHT, /* touchCount= */ 2))
          .put(DELETE_WORD, new Swipe(Direction.LEFT, /* touchCount= */ 2))
          .put(HELP_AND_OTHER_ACTIONS, new Swipe(Direction.UP, /* touchCount= */ 3))
          .put(SWITCH_KEYBOARD, new Swipe(Direction.DOWN, /* touchCount= */ 3))
          .put(NEXT_GRANULARITY, new Swipe(Direction.RIGHT, /* touchCount= */ 3))
          .put(PREVIOUS_GRANULARITY, new Swipe(Direction.LEFT, /* touchCount= */ 3))
          .put(
              PREVIOUS_LINE,
              new DotHoldSwipe(
                  new Swipe(Direction.UP, /* touchCount= */ 1), new BrailleCharacter(4)))
          .put(
              NEXT_LINE,
              new DotHoldSwipe(
                  new Swipe(Direction.DOWN, /* touchCount= */ 1), new BrailleCharacter(4)))
          .put(
              SELECT_PREVIOUS_LINE,
              new DotHoldSwipe(
                  new Swipe(Direction.UP, /* touchCount= */ 2), new BrailleCharacter(4)))
          .put(
              SELECT_NEXT_LINE,
              new DotHoldSwipe(
                  new Swipe(Direction.DOWN, /* touchCount= */ 2), new BrailleCharacter(4)))
          .put(
              CUT,
              new DotHoldSwipe(
                  new Swipe(Direction.UP, /* touchCount= */ 3), new BrailleCharacter(4)))
          .put(
              COPY,
              new DotHoldSwipe(
                  new Swipe(Direction.DOWN, /* touchCount= */ 3), new BrailleCharacter(4)))
          .put(
              PASTE,
              new DotHoldSwipe(
                  new Swipe(Direction.RIGHT, /* touchCount= */ 3), new BrailleCharacter(4)))
          .put(
              SELECT_ALL,
              new DotHoldSwipe(
                  new Swipe(Direction.LEFT, /* touchCount= */ 3), new BrailleCharacter(4)))
          .put(
              SELECT_CURRENT_TO_START,
              new DotHoldSwipe(
                  new Swipe(Direction.UP, /* touchCount= */ 2), new BrailleCharacter(4, 5)))
          .put(
              SELECT_CURRENT_TO_END,
              new DotHoldSwipe(
                  new Swipe(Direction.DOWN, /* touchCount= */ 2), new BrailleCharacter(4, 5)))
          .put(
              PREVIOUS_WORD,
              new DotHoldSwipe(
                  new Swipe(Direction.UP, /* touchCount= */ 1), new BrailleCharacter(5)))
          .put(
              NEXT_WORD,
              new DotHoldSwipe(
                  new Swipe(Direction.DOWN, /* touchCount= */ 1), new BrailleCharacter(5)))
          .put(
              SELECT_PREVIOUS_WORD,
              new DotHoldSwipe(
                  new Swipe(Direction.UP, /* touchCount= */ 2), new BrailleCharacter(5)))
          .put(
              SELECT_NEXT_WORD,
              new DotHoldSwipe(
                  new Swipe(Direction.DOWN, /* touchCount= */ 2), new BrailleCharacter(5)))
          .put(
              PREVIOUS_CHARACTER,
              new DotHoldSwipe(
                  new Swipe(Direction.UP, /* touchCount= */ 1), new BrailleCharacter(6)))
          .put(
              NEXT_CHARACTER,
              new DotHoldSwipe(
                  new Swipe(Direction.DOWN, /* touchCount= */ 1), new BrailleCharacter(6)))
          .put(
              SELECT_PREVIOUS_CHARACTER,
              new DotHoldSwipe(
                  new Swipe(Direction.UP, /* touchCount= */ 2), new BrailleCharacter(6)))
          .put(
              SELECT_NEXT_CHARACTER,
              new DotHoldSwipe(
                  new Swipe(Direction.DOWN, /* touchCount= */ 2), new BrailleCharacter(6)))
          .put(
              BEGINNING_OF_PAGE,
              new DotHoldSwipe(
                  new Swipe(Direction.UP, /* touchCount= */ 1), new BrailleCharacter(4, 5)))
          .put(
              END_OF_PAGE,
              new DotHoldSwipe(
                  new Swipe(Direction.DOWN, /* touchCount= */ 1), new BrailleCharacter(4, 5)))
          .put(
              TOGGLE_ORIENTATION_LOCK,
              new DotHoldSwipe(
                  new Swipe(Direction.UP, /* touchCount= */ 1), new BrailleCharacter(4, 5, 6)))
          .put(
              NEXT_BRAILLE_TABLE,
              new DotHoldSwipe(
                  new Swipe(Direction.DOWN, /* touchCount= */ 1), new BrailleCharacter(4, 5, 6)))
          .put(
              EMOJI_SEARCH,
              new DotHoldSwipe(
                  new Swipe(Direction.RIGHT, /* touchCount= */ 1), new BrailleCharacter(4, 5, 6)))
          .put(
              NEXT_BRAILLE_MODE,
              new DotHoldSwipe(
                  new Swipe(Direction.LEFT, /* touchCount= */ 1), new BrailleCharacter(4, 5, 6)))
          .put(
              DICTATE,
              new DotHoldSwipe(
                  new Swipe(Direction.RIGHT, /* touchCount= */ 1), new BrailleCharacter(4)))
          .put(
              PREVIOUS_FIELD_SUGGESTION,
              new DotHoldSwipe(
                  new Swipe(Direction.UP, /* touchCount= */ 1), new BrailleCharacter(5, 6)))
          .put(
              NEXT_FIELD_SUGGESTION,
              new DotHoldSwipe(
                  new Swipe(Direction.DOWN, /* touchCount= */ 1), new BrailleCharacter(5, 6)))
          .put(
              CHOOSE_FIELD_SUGGESTION,
              new DotHoldSwipe(
                  new Swipe(Direction.RIGHT, /* touchCount= */ 1), new BrailleCharacter(5, 6)))
          .buildOrThrow();

  private static final ImmutableMap<BrailleImeAction, ImmutableList<Gesture>>
      DEFAULT_ACTION_GESTURE_MIRRORED = createMapWithMirroredDots();

  /** The actions that one-handed four-finger swipes take from gestures with held dots. */
  private static final ImmutableMap<BrailleImeAction, Gesture> ONE_HANDED_FOUR_FINGER_SWIPES =
      ImmutableMap.of(
          NEXT_BRAILLE_TABLE, new Swipe(Direction.UP, /* touchCount= */ 4),
          NEXT_BRAILLE_MODE, new Swipe(Direction.DOWN, /* touchCount= */ 4),
          DICTATE, new Swipe(Direction.RIGHT, /* touchCount= */ 4),
          EMOJI_SEARCH, new Swipe(Direction.LEFT, /* touchCount= */ 4));

  /** The most fingers of a one-handed swipe. */
  private static final int MAX_ONE_HANDED_SWIPE_TOUCH_POINT = 4;

  /**
   * The one-handed gestures, for the slate layouts and building cells one dot at a time, where only
   * one hand is on the screen: the swipes of the default gestures, without the gestures that hold
   * dots with one hand and swipe with the other. Four-finger swipes take some of those actions.
   */
  private static final ImmutableMap<BrailleImeAction, ImmutableList<Gesture>>
      DEFAULT_ACTION_GESTURE_ONE_HANDED = createOneHandedMap();

  private static final ImmutableSet<BrailleCharacter> VALID_HOLD =
      ImmutableSet.of(
          new BrailleCharacter(1),
          new BrailleCharacter(2),
          new BrailleCharacter(3),
          new BrailleCharacter(4),
          new BrailleCharacter(5),
          new BrailleCharacter(6),
          new BrailleCharacter(1, 2),
          new BrailleCharacter(1, 3),
          new BrailleCharacter(2, 3),
          new BrailleCharacter(1, 2, 3),
          new BrailleCharacter(4, 5),
          new BrailleCharacter(4, 6),
          new BrailleCharacter(5, 6),
          new BrailleCharacter(4, 5, 6));

  /**
   * Returns the default gesture of the given action. If no match exists, return {@link
   * UnassignedGesture}.
   */
  public static List<Gesture> getDefaultGesture(BrailleImeAction action) {
    return getDefaultGesture(action, /* oneHanded= */ false);
  }

  /** Returns the default gesture of the given action, of the one-handed gestures with oneHanded. */
  public static List<Gesture> getDefaultGesture(BrailleImeAction action, boolean oneHanded) {
    for (Entry<BrailleImeAction, ImmutableList<Gesture>> entry : defaults(oneHanded).entrySet()) {
      if (entry.getKey().equals(action)) {
        return new ArrayList<>(entry.getValue());
      }
    }
    return Arrays.asList(new UnassignedGesture());
  }

  /** Returns the list of default actions of the given gesture. */
  public static List<BrailleImeAction> getDefaultAction(Gesture gesture) {
    return getDefaultAction(gesture, /* oneHanded= */ false);
  }

  /** Returns the default actions of the given gesture, of the one-handed gestures with oneHanded. */
  public static List<BrailleImeAction> getDefaultAction(Gesture gesture, boolean oneHanded) {
    List<BrailleImeAction> brailleImeActionList = new ArrayList<>();
    for (Entry<BrailleImeAction, ImmutableList<Gesture>> entry : defaults(oneHanded).entrySet()) {
      if (entry.getValue().contains(gesture)) {
        brailleImeActionList.add(entry.getKey());
      }
    }
    return brailleImeActionList;
  }

  /** Gets the list of {@link BrailleImeAction} with the same root. */
  public static List<BrailleImeAction> getActionWithSameRoot(BrailleImeAction brailleImeAction) {
    List<BrailleImeAction> list = new ArrayList<>();
    if (brailleImeAction.getRootAction() != brailleImeAction) {
      list.add(brailleImeAction.getRootAction());
    }
    for (BrailleImeAction action : BrailleImeAction.values()) {
      if (action != brailleImeAction
          && action != brailleImeAction.getRootAction()
          && action.getRootAction() == brailleImeAction.getRootAction()) {
        list.add(action);
      }
    }
    return list;
  }

  /**
   * Returns the gesture of the given action. If no match exists, return {@link UnassignedGesture}.
   */
  public static List<Gesture> getGesture(Context context, BrailleImeAction action) {
    return getGesture(
        context, action, BrailleUserPreferences.readOneHandedGestures(context));
  }

  /**
   * Returns the gesture of the given action among the gestures in use, or with oneHanded the
   * one-handed gestures. If no match exists, return {@link UnassignedGesture}.
   */
  public static List<Gesture> getGesture(
      Context context, BrailleImeAction action, boolean oneHanded) {
    ImmutableMap<BrailleImeAction, ImmutableList<Gesture>> map =
        getActionGestureMap(context, oneHanded);
    if (map.containsKey(action)) {
      return new ArrayList<>(map.get(action));
    }
    return Arrays.asList(new UnassignedGesture());
  }

  private static ImmutableList<Gesture> getGesture(
      Map<BrailleImeAction, List<String>> actioGesturenMap, BrailleImeAction action) {
    ImmutableList.Builder<Gesture> gesturesBuilder = ImmutableList.builder();
    for (String gestureId : actioGesturenMap.get(action)) {
      Gesture gesture = getGestureById(gestureId);
      if (gesture != null) {
        gesturesBuilder.add(gesture);
      }
    }
    return gesturesBuilder.build();
  }

  /** Returns the gesture of the given action or null if no match exists. */
  public static List<BrailleImeAction> getAction(Context context, Gesture gesture) {
    return getAction(context, gesture, BrailleUserPreferences.readOneHandedGestures(context));
  }

  /** Returns the actions of the given gesture, among the one-handed gestures with oneHanded. */
  public static List<BrailleImeAction> getAction(
      Context context, Gesture gesture, boolean oneHanded) {
    ImmutableMap<BrailleImeAction, ImmutableList<Gesture>> map =
        getActionGestureMap(context, oneHanded);
    List<BrailleImeAction> brailleImeActionList = new ArrayList<>();
    for (Entry<BrailleImeAction, ImmutableList<Gesture>> entry : map.entrySet()) {
      if (entry.getValue().contains(gesture)) {
        brailleImeActionList.add(entry.getKey());
      }
    }
    return brailleImeActionList;
  }

  /**
   * The SandFly command given to {@code gesture}, as its command value, or null when the gesture has
   * none and runs its braille keyboard action, if any.
   */
  @Nullable
  public static String getCommand(Context context, Gesture gesture, boolean oneHanded) {
    if (!FeatureFlagReader.useGestureCustomization(context)) {
      return null;
    }
    return BrailleUserPreferences.readGestureCommandMap(context, oneHanded).get(gesture.getId());
  }

  /**
   * Whether {@code gesture} runs a SandFly command or a braille keyboard action, among the
   * one-handed gestures with oneHanded.
   */
  public static boolean hasAction(Context context, Gesture gesture, boolean oneHanded) {
    if (getCommand(context, gesture, oneHanded) != null) {
      return true;
    }
    return getAction(context, gesture, oneHanded).stream()
        .anyMatch(action -> action == action.getRootAction());
  }

  /** The SandFly command of {@code gesture} among the gestures in use, or null. */
  @Nullable
  public static String getCommand(Context context, Gesture gesture) {
    return getCommand(context, gesture, BrailleUserPreferences.readOneHandedGestures(context));
  }

  /**
   * The gesture saved as {@code id}, a swipe, a swipe with held dots or a swipe from a dot, or null.
   */
  @Nullable
  public static Gesture gestureFromId(String id) {
    Gesture gesture = getGestureById(id);
    return gesture instanceof UnassignedGesture ? null : gesture;
  }

  /** The IDs of the gestures given the SandFly command {@code value}, in the order given. */
  public static List<String> getCommandGestures(Context context, String value, boolean oneHanded) {
    List<String> ids = new ArrayList<>();
    for (Entry<String, String> entry :
        BrailleUserPreferences.readGestureCommandMap(context, oneHanded).entrySet()) {
      if (entry.getValue().equals(value)) {
        ids.add(entry.getKey());
      }
    }
    return ids;
  }

  /**
   * Gives {@code gesture} the SandFly command {@code value}: braille keyboard actions that had the
   * gesture lose it, and a command it had is replaced.
   */
  public static void assignCommand(
      Context context, Gesture gesture, String value, boolean oneHanded) {
    for (BrailleImeAction action : getAction(context, gesture, oneHanded)) {
      List<Gesture> gestures = getGesture(context, action, oneHanded);
      gestures.remove(gesture);
      List<String> ids = new ArrayList<>();
      for (Gesture remaining : gestures) {
        ids.add(remaining.getId());
      }
      if (ids.isEmpty()) {
        ids.add(new UnassignedGesture().getId());
      }
      BrailleUserPreferences.writeGestureAction(
          context, new android.util.Pair<>(action, ids), oneHanded);
    }
    BrailleUserPreferences.writeGestureCommand(context, gesture.getId(), value, oneHanded);
  }

  /** Returns true if the gesture is valid. */
  public static boolean isValid(Gesture gesture) {
    return isValid(gesture, /* oneHanded= */ false);
  }

  /**
   * Returns true if the gesture is valid; among the one-handed gestures, only swipes of up to four
   * fingers and swipes from a dot are.
   */
  public static boolean isValid(Gesture gesture, boolean oneHanded) {
    if (gesture instanceof DotStartSwipe) {
      return true;
    }
    if (oneHanded) {
      return gesture instanceof Swipe swipe
          && swipe.getTouchCount() <= MAX_ONE_HANDED_SWIPE_TOUCH_POINT;
    }
    if (gesture instanceof Swipe swipe && swipe.getTouchCount() <= MAX_SWIPE_TOUCH_POINT) {
      return true;
    }
    return gesture instanceof DotHoldSwipe dotHoldSwipe
        && dotHoldSwipe.getSwipe().getTouchCount() <= MAX_HOLD_SWIPE_TOUCH_POINT
        && VALID_HOLD.contains(dotHoldSwipe.getHeldDots());
  }

  /** Returns the action gesture map. */
  private static ImmutableMap<BrailleImeAction, ImmutableList<Gesture>> getActionGestureMap(
      Context context, boolean oneHanded) {
    ImmutableMap<BrailleImeAction, ImmutableList<Gesture>> defaults = defaults(oneHanded);
    if (!FeatureFlagReader.useGestureCustomization(context)) {
      return defaults;
    }
    Map<BrailleImeAction, List<String>> customizedActioGesturenMap =
        BrailleUserPreferences.readGestureActionMap(context, oneHanded);
    Map<String, String> commands = BrailleUserPreferences.readGestureCommandMap(context, oneHanded);
    Map<BrailleImeAction, ImmutableList<Gesture>> currentlyUsingActionGestureMap = new HashMap<>();
    for (BrailleImeAction defaultAction : defaults.keySet()) {
      ImmutableList<Gesture> list;
      if (customizedActioGesturenMap.containsKey(defaultAction)) {
        list = getGesture(customizedActioGesturenMap, defaultAction);
      } else if (customizedActioGesturenMap.containsKey(defaultAction.getRootAction())) {
        list = getGesture(customizedActioGesturenMap, defaultAction.getRootAction());
      } else {
        list =
            withoutGesturesAssignedElsewhere(
                defaults.get(defaultAction),
                defaultAction,
                customizedActioGesturenMap);
      }
      currentlyUsingActionGestureMap.put(defaultAction, withoutCommandGestures(list, commands));
    }
    return ImmutableMap.copyOf(currentlyUsingActionGestureMap);
  }

  /** Leaves out the gestures that run a SandFly command instead of a keyboard action. */
  private static ImmutableList<Gesture> withoutCommandGestures(
      ImmutableList<Gesture> gestures, Map<String, String> commands) {
    if (commands.isEmpty()) {
      return gestures;
    }
    ImmutableList.Builder<Gesture> builder = ImmutableList.builder();
    for (Gesture gesture : gestures) {
      if (!commands.containsKey(gesture.getId())) {
        builder.add(gesture);
      }
    }
    ImmutableList<Gesture> result = builder.build();
    return result.isEmpty() ? ImmutableList.of(new UnassignedGesture()) : result;
  }

  /**
   * Leaves out the default gestures that the user has assigned to another action. Assigning a
   * gesture takes it from any action that had it, but a default added later, as by an update, could
   * otherwise clash with a gesture the user already assigned, and then which action runs would be
   * left to chance.
   */
  private static ImmutableList<Gesture> withoutGesturesAssignedElsewhere(
      ImmutableList<Gesture> defaultGestures,
      BrailleImeAction action,
      Map<BrailleImeAction, List<String>> customizedActionGestureMap) {
    ImmutableList.Builder<Gesture> gesturesBuilder = ImmutableList.builder();
    for (Gesture gesture : defaultGestures) {
      if (!isAssignedElsewhere(gesture, action, customizedActionGestureMap)) {
        gesturesBuilder.add(gesture);
      }
    }
    ImmutableList<Gesture> gestures = gesturesBuilder.build();
    return gestures.isEmpty() ? ImmutableList.of(new UnassignedGesture()) : gestures;
  }

  private static boolean isAssignedElsewhere(
      Gesture gesture,
      BrailleImeAction action,
      Map<BrailleImeAction, List<String>> customizedActionGestureMap) {
    if (gesture instanceof UnassignedGesture) {
      return false;
    }
    for (Entry<BrailleImeAction, List<String>> entry : customizedActionGestureMap.entrySet()) {
      if (entry.getKey().getRootAction() != action.getRootAction()
          && entry.getValue().contains(gesture.getId())) {
        return true;
      }
    }
    return false;
  }

  /**
   * Returns the gesture with the stored id. An id that isn't a swipe is tried as a hold-and-swipe
   * and a swipe from a dot, so a failed parse is expected and not logged; only an id that is none
   * of these, nor unassigned, is. The map is built at each swipe, so logging each failed parse
   * filled the log.
   */
  @Nullable
  private static Gesture getGestureById(String id) {
    try {
      return new Swipe(id);
    } catch (IllegalArgumentException e) {
      // Not a swipe.
    }
    try {
      return new DotHoldSwipe(id);
    } catch (IllegalArgumentException e) {
      // Not a hold-and-swipe.
    }
    try {
      return new DotStartSwipe(id);
    } catch (IllegalArgumentException e) {
      // Not a swipe from a dot.
    }
    Gesture gesture = new UnassignedGesture();
    if (!gesture.getId().equals(id)) {
      BrailleImeLog.w(TAG, "Unknown gesture id: " + id);
    }
    return gesture;
  }

  private static ImmutableMap<BrailleImeAction, ImmutableList<Gesture>> defaults(
      boolean oneHanded) {
    return oneHanded ? DEFAULT_ACTION_GESTURE_ONE_HANDED : DEFAULT_ACTION_GESTURE_MIRRORED;
  }

  private static ImmutableMap<BrailleImeAction, ImmutableList<Gesture>> createOneHandedMap() {
    ImmutableMap.Builder<BrailleImeAction, ImmutableList<Gesture>> builder = ImmutableMap.builder();
    for (Entry<BrailleImeAction, ImmutableList<Gesture>> entry :
        DEFAULT_ACTION_GESTURE_MIRRORED.entrySet()) {
      BrailleImeAction action = entry.getKey();
      Gesture fourFingers = ONE_HANDED_FOUR_FINGER_SWIPES.get(action.getRootAction());
      ImmutableList<Gesture> gestures;
      if (fourFingers != null) {
        gestures = ImmutableList.of(fourFingers);
      } else {
        ImmutableList.Builder<Gesture> swipes = ImmutableList.builder();
        for (Gesture gesture : entry.getValue()) {
          if (gesture instanceof Swipe) {
            swipes.add(gesture);
          }
        }
        gestures = swipes.build();
        if (gestures.isEmpty()) {
          gestures = ImmutableList.of(new UnassignedGesture());
        }
      }
      builder.put(action, gestures);
    }
    return builder.buildOrThrow();
  }

  private static ImmutableMap<BrailleImeAction, ImmutableList<Gesture>>
      createMapWithMirroredDots() {
    ImmutableMap.Builder<BrailleImeAction, ImmutableList<Gesture>> builder = ImmutableMap.builder();
    for (BrailleImeAction action : BrailleImeAction.values()) {
      ImmutableList<Gesture> gestures;
      if (DEFAULT_ACTION_GESTURE.containsKey(action)) {
        gestures = getDefaultGestures(action);
      } else if (!action.equals(action.getRootAction())) {
        gestures = getDefaultGestures(action.getRootAction());
      } else {
        gestures = ImmutableList.of(new UnassignedGesture());
      }
      builder.put(action, gestures);
    }
    return builder.buildOrThrow();
  }

  private static ImmutableList<Gesture> getDefaultGestures(BrailleImeAction action) {
    ImmutableList.Builder<Gesture> gesturesBuilder = ImmutableList.builder();
    Gesture defaultGesture = DEFAULT_ACTION_GESTURE.get(action);
    gesturesBuilder.add(defaultGesture);
    if (!defaultGesture.equals(defaultGesture.mirrorDots())) {
      gesturesBuilder.add(defaultGesture.mirrorDots());
    }
    return gesturesBuilder.build();
  }

  private BrailleImeGestureAction() {}
}
