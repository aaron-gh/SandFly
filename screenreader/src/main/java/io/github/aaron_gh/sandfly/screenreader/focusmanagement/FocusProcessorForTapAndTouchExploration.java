/*
 * Copyright (C) 2017 The Android Open Source Project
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

package io.github.aaron_gh.sandfly.screenreader.focusmanagement;

import static androidx.core.view.accessibility.AccessibilityWindowInfoCompat.TYPE_INPUT_METHOD;
import static io.github.aaron_gh.sandfly.screenreader.Interpretation.Touch.Action.LIFT;
import static io.github.aaron_gh.sandfly.screenreader.Interpretation.Touch.Action.LONG_PRESS;
import static io.github.aaron_gh.sandfly.screenreader.Interpretation.Touch.Action.TAP;
import static io.github.aaron_gh.sandfly.screenreader.Interpretation.Touch.Action.TOUCH_ENTERED_UNFOCUSED_NODE;
import static io.github.aaron_gh.sandfly.screenreader.Interpretation.Touch.Action.TOUCH_FOCUSED_NODE;
import static io.github.aaron_gh.sandfly.screenreader.Interpretation.Touch.Action.TOUCH_NOTHING;
import static io.github.aaron_gh.sandfly.screenreader.Interpretation.Touch.Action.TOUCH_START;
import static io.github.aaron_gh.sandfly.screenreader.Interpretation.Touch.Action.TOUCH_UNFOCUSED_NODE;
import static io.github.aaron_gh.sandfly.screenreader.analytics.SandFlyAnalytics.GESTURE_LIFT_TO_TYPE;
import static io.github.aaron_gh.sandfly.screenreader.compositor.Compositor.EVENT_INPUT_DESCRIBE_NODE;
import static io.github.aaron_gh.sandfly.utils.Performance.EVENT_ID_UNTRACKED;

import android.content.Context;
import android.graphics.Point;
import android.graphics.Rect;
import android.os.Message;
import android.os.SystemClock;
import android.view.ViewConfiguration;
import androidx.annotation.IntDef;
import androidx.annotation.VisibleForTesting;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.util.regex.Pattern;
import androidx.annotation.Nullable;
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat;
import androidx.core.view.accessibility.AccessibilityWindowInfoCompat;
import io.github.aaron_gh.sandfly.screenreader.ActorState;
import io.github.aaron_gh.sandfly.screenreader.Interpretation;
import io.github.aaron_gh.sandfly.screenreader.Pipeline;
import io.github.aaron_gh.sandfly.screenreader.R;
import io.github.aaron_gh.sandfly.screenreader.analytics.SandFlyAnalytics;
import io.github.aaron_gh.sandfly.screenreader.contextmenu.radial.RadialMenuController;
import io.github.aaron_gh.sandfly.screenreader.directtouch.DirectTouchRegions;
import io.github.aaron_gh.sandfly.screenreader.flags.FeatureFlagReader;
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.action.TouchExplorationAction;
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.record.FocusActionInfo;
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.record.FocusActionRecord;
import io.github.aaron_gh.sandfly.screenreader.gesture.GboardPopupNotes;
import io.github.aaron_gh.sandfly.screenreader.gesture.KeyboardExploration;
import io.github.aaron_gh.sandfly.screenreader.gesture.KeyboardHover;
import io.github.aaron_gh.sandfly.screenreader.scripting.Scripts;
import io.github.aaron_gh.sandfly.utils.AccessibilityNodeInfoUtils;
import io.github.aaron_gh.sandfly.utils.AccessibilityWindowInfoUtils;
import io.github.aaron_gh.sandfly.utils.FeatureSupport;
import io.github.aaron_gh.sandfly.utils.Performance.EventId;
import io.github.aaron_gh.sandfly.utils.Role;
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils;
import io.github.aaron_gh.sandfly.utils.WeakReferenceHandler;
import io.github.aaron_gh.sandfly.libraries.utils.device.ScreenUtils;
import io.github.aaron_gh.sandfly.libraries.utils.log.LogUtils;

/** Event interpreter to handle accessibility focus during touch interaction. */
public class FocusProcessorForTapAndTouchExploration {
  private static final String TAG = "FocusProcessorForTap";

  /** This specifies TalkBack supported type confirmation */
  public static final int DOUBLE_TAP = 0;
  public static final int LIFT_TO_TYPE = 1;
  // When set to this mode, all keys(including the function keys) from the input type window are
  // interpreted as text entry keys.
  public static final int FORCE_LIFT_TO_TYPE_ON_IME = 2;
  // Like FORCE_LIFT_TO_TYPE_ON_IME, but the key that sends or submits, such as Enter, Done, or
  // Send, still needs a double-tap.
  public static final int LIFT_TO_TYPE_EXCEPT_ACTION_KEY = 3;
  // Like FORCE_LIFT_TO_TYPE_ON_IME, and a tap on the keyboard types the key under it without
  // focusing or speaking it first.
  public static final int TAP_TO_TYPE = 4;
  // Like FORCE_LIFT_TO_TYPE_ON_IME, and a touch on the keyboard is no gesture: touch exploration
  // starts as the finger goes down, without the typing focus delay. Split taps still type.
  public static final int KEYBOARD_WITHOUT_GESTURES = 5;
  // The keyboard window is in the touch exploration passthrough region, so the keyboard gets
  // touches as with SandFly off: a tap types, and so does lifting on a key. Keys outside the
  // region lift to type, as with FORCE_LIFT_TO_TYPE_ON_IME.
  public static final int KEYBOARD_DIRECT_TOUCH = 6;

  /**
   * Typing method options: can be DOUBLE_TAP, LIFT_TO_TYPE, FORCE_LIFT_TO_TYPE_ON_IME,
   * LIFT_TO_TYPE_EXCEPT_ACTION_KEY, TAP_TO_TYPE, KEYBOARD_WITHOUT_GESTURES, or
   * KEYBOARD_DIRECT_TOUCH.
   */
  @IntDef({
    DOUBLE_TAP,
    LIFT_TO_TYPE,
    FORCE_LIFT_TO_TYPE_ON_IME,
    LIFT_TO_TYPE_EXCEPT_ACTION_KEY,
    TAP_TO_TYPE,
    KEYBOARD_WITHOUT_GESTURES,
    KEYBOARD_DIRECT_TOUCH
  })
  @Retention(RetentionPolicy.SOURCE)
  public @interface TypingMethod {}

  /**
   * PIN pad typing: how text entry keys outside the keyboard, such as the keys of the lock screen
   * PIN pad, are typed. With PIN_PAD_SAME_AS_KEYBOARD they lift to type unless the typing method is
   * DOUBLE_TAP.
   */
  public static final int PIN_PAD_SAME_AS_KEYBOARD = 0;
  public static final int PIN_PAD_LIFT_TO_TYPE = 1;
  public static final int PIN_PAD_DOUBLE_TAP = 2;

  /** PIN pad typing options. */
  @IntDef({PIN_PAD_SAME_AS_KEYBOARD, PIN_PAD_LIFT_TO_TYPE, PIN_PAD_DOUBLE_TAP})
  @Retention(RetentionPolicy.SOURCE)
  public @interface PinPadTyping {}

  /**
   * The end of the view ID of Gboard's action key, which is Enter, Done, Send, Search, or Go,
   * depending on the text field.
   */
  private static final String GBOARD_ACTION_KEY_ID_SUFFIX = ":id/key_pos_ime_action";

  /** Returns whether {@code typingMethod} lifts to type every key in the keyboard. */
  public static boolean liftsToTypeAnyKey(@TypingMethod int typingMethod) {
    return typingMethod == FORCE_LIFT_TO_TYPE_ON_IME
        || typingMethod == LIFT_TO_TYPE_EXCEPT_ACTION_KEY
        || typingMethod == TAP_TO_TYPE
        || typingMethod == KEYBOARD_WITHOUT_GESTURES
        || typingMethod == KEYBOARD_DIRECT_TOUCH;
  }

  /**
   * Returns whether lifting the finger on {@code key} in the keyboard types it with {@code
   * typingMethod}. The keyboard's action key needs a double-tap with {@link
   * #LIFT_TO_TYPE_EXCEPT_ACTION_KEY}. Returns false if there's no key, such as when the finger
   * lifts where nothing can take focus.
   */
  public static boolean liftsToType(
      @TypingMethod int typingMethod, @Nullable AccessibilityNodeInfoCompat key) {
    if (key == null) {
      return false;
    }
    if (typingMethod == LIFT_TO_TYPE_EXCEPT_ACTION_KEY) {
      String id = key.getViewIdResourceName();
      return id == null || !id.endsWith(GBOARD_ACTION_KEY_ID_SUFFIX);
    }
    return typingMethod == FORCE_LIFT_TO_TYPE_ON_IME
        || typingMethod == TAP_TO_TYPE
        || typingMethod == KEYBOARD_WITHOUT_GESTURES
        || typingMethod == KEYBOARD_DIRECT_TOUCH
        || (typingMethod == LIFT_TO_TYPE && Role.getRole(key) == Role.ROLE_TEXT_ENTRY_KEY);
  }

  /**
   * The class of the keys of keyboards built on Android's open-source keyboard (LatinIME), such as
   * the AOSP and GrapheneOS keyboards, HeliBoard and OpenBoard: {@code <package>.keyboard.Key}, or a
   * class nested in it, such as {@code Key$Spacer}.
   */
  private static final Pattern LATIN_IME_KEY_CLASS =
      Pattern.compile("(?:\\w+\\.)+keyboard\\.Key(?:\\$\\w+)?");

  /**
   * Returns whether {@code className} is the class of a key of a keyboard built on Android's
   * open-source keyboard (LatinIME).
   */
  public static boolean isLatinImeKeyClass(@Nullable CharSequence className) {
    return className != null && LATIN_IME_KEY_CLASS.matcher(className).matches();
  }

  /**
   * Returns whether {@code node} is a key of a keyboard that types the key under touch
   * exploration's hover itself when the hover exits, as the finger lifts. A click from SandFly on
   * lift would type that key a second time.
   *
   * <p>LatinIME typed on hover exit until 2019, when it marked its keys as text entry keys and left
   * lift to type to the screen reader (AOSP LatinIME commit 389e849a4). Keyboards forked from it
   * before then, such as HeliBoard and OpenBoard, still type on hover exit and don't mark their
   * keys. The AOSP keyboard and the keyboards built on it since, such as the GrapheneOS keyboard,
   * mark their keys and type them only on a click.
   */
  @VisibleForTesting
  static boolean typesOnHoverExit(@Nullable AccessibilityNodeInfoCompat node) {
    return node != null && !node.isTextEntryKey() && isLatinImeKeyClass(node.getClassName());
  }

  /** The timeout after which an event is no longer considered a tap. */
  private static final long TAP_TIMEOUT_MS = ViewConfiguration.getJumpTapTimeout();

  // It is copied from  Gboard's code.
  private static final long LIFT_TO_TYPE_LONG_PRESS_DELAY_MS = 3000;

  //////////////////////////////////////////////////////////////////////////////////////////////////
  // Member variables

  private Pipeline.InterpretationReceiver interpretationReceiver;
  private ActorState actorState;
  private long longPressDuration = LIFT_TO_TYPE_LONG_PRESS_DELAY_MS;
  private final PostDelayHandler postDelayHandler;

  /** Presses down the item with accessibility focus for the rest of the touch. */
  public interface KeyHolder {
    /** Returns whether the item with accessibility focus is now held down. */
    boolean holdFocusedItemDown();
  }

  @Nullable private KeyHolder keyHolder;

  // Whether a key touched until the hold delay ends is pressed down instead of long clicked, so
  // that keys such as Delete repeat.
  private boolean holdKeysDown = false;

  //////////////////////////////////////////////////////////////////////////////////////////////////
  // Settings

  private boolean isSingleTapEnabled = false;

  /** Indicates the current input type. */
  @TypingMethod private int typingMethod = LIFT_TO_TYPE;

  /** How keys of a PIN pad outside the keyboard are typed. */
  @PinPadTyping private int pinPadTyping = PIN_PAD_SAME_AS_KEYBOARD;

  //////////////////////////////////////////////////////////////////////////////////////////////////
  // Boolean values representing states in the state machine.

  /**
   * Whether the interaction might lead to refocus action.
   *
   * <p>It's initially set to {@code true}. It's set to {@code false} if:
   *
   * <ul>
   *   <li>{@link SpeechController} is speaking on {@link
   *       TouchExplorationAction#TOUCH_INTERACTION_START} action
   *   <li>When the first non-null focusable node is touched, the node is not accessibility focused.
   * </ul>
   */
  private boolean mayBeRefocusAction = true;

  /**
   * Whether the interaction might lead to single tap(click) action.
   *
   * <p>It's initially set to {@code true}. It's set to {@code false} if:
   *
   * <ul>
   *   <li>The first focusable node being touched is not already accessibilityy focused.
   *   <li>The user touches on more than on focusable node during the interaction.
   * </ul>
   */
  private boolean mayBeSingleTap = true;

  //////////////////////////////////////////////////////////////////////////////////////////////////
  // Important nodes during the touch interaction.

  // Whether the user hovers enter any node during touch exploration.
  private boolean hasHoveredEnterNode = false;

  // The last focusable node being touched.
  @Nullable private AccessibilityNodeInfoCompat lastFocusableNodeBeingTouched;

  /**
   * Whether the interaction might lead to a click action.
   *
   * <p>It's initially set to {@code true}. It's set to {@code false} if the last touched node
   * performs a long click action:
   */
  private boolean mayBeLiftToType = true;
  // Whether a long press on a key of Gboard 18.8 or later, which opens Gboard's popup of
  // alternative characters, happened during this touch. Gboard types the popup's character itself
  // when the hover exits.
  private boolean longPressedGboardKey;
  // The keyboard key long-pressed last during this touch.
  @Nullable private AccessibilityNodeInfoCompat longPressedKey;

  // When Split-tapping triggered, we record & skip the Lift-to-type decision, to avoid the double
  // input phenomenon, until the touch interaction end.
  private boolean isSplitTap = false;

  // Whether the touch interaction ends with a tap on the keyboard with TAP_TO_TYPE, so the key
  // under the finger is typed without being focused.
  private boolean isTapToType = false;

  // The key a tap to type went down on, which it types even if the finger moved onto another key
  // before it lifted.
  @Nullable private AccessibilityNodeInfoCompat tapToTypeKey;

  private long touchInteractionStartTime;
  // When the finger of the touch in progress went down, from the event that started the touch.
  private long touchDownTimeMs;

  // Whether the finger of the touch in progress was last at the edge of the screen, where lifting
  // it, such as by sliding it off the screen, activates nothing.
  private boolean fingerAtScreenEdge = false;
  // When the finger last left the strip at the bottom of the screen. An app item touched from then
  // on means the finger moved back up; a finger that lifted in the strip touches none.
  private long leftScreenEdgeTimeMs = Long.MAX_VALUE;
  // The item the finger touched when it reached the edge. A finger lifting off the screen is
  // reported rolling back onto it, so only another item ends the cancel.
  @Nullable private AccessibilityNodeInfoCompat nodeAtScreenEdge;

  // How long the finger stays on an item before lifting it activates nothing, with Lift to
  // activate, or 0 for never. The setting is Hold to cancel.
  private long holdToCancelMs = 0;
  // Whether the finger stayed on the item it touches for holdToCancelMs.
  private boolean heldToCancel = false;
  // Whether a command ran during the touch in progress, such as a volume key long press while
  // touching the screen, so that lifting its finger activates and types nothing.
  private boolean commandDuringTouch = false;
  // While other fingers make hold gestures, the held finger's touch exploration moves no focus.
  private boolean hoverFocusHeld = false;
  // Plays the feedback of an activation cancelled by holding or by the edge of the screen.
  @Nullable private Runnable liftCancelledFeedback;

  // Whether a tap that lifts before the item under it is focused activates the item. The setting is
  // Tap to activate.
  private boolean tapToActivateEnabled = false;
  // Whether touch exploration of the touch in progress started after its finger lifted: a tap.
  private boolean isTapExploration = false;
  // The item a tap activates when the touch ends, found by that touch exploration.
  @Nullable private AccessibilityNodeInfoCompat tapToActivateNode;
  private final Context context;
  private final SandFlyAnalytics analytics;
  private final boolean splitTapEverywhere;

  //////////////////////////////////////////////////////////////////////////////////////////////////
  // Contstructor methods

  public FocusProcessorForTapAndTouchExploration(Context context, SandFlyAnalytics analytics) {
    this.context = context;
    this.analytics = analytics;
    this.splitTapEverywhere =
        FeatureSupport.supportSplitTapEverywhere() && FeatureFlagReader.splitTapEverywhere(context);
    postDelayHandler = new PostDelayHandler(this, longPressDuration);
  }

  /**
   * Called when the touch interaction in progress is a tap on the keyboard with {@link
   * #TAP_TO_TYPE}, before touch exploration of where the finger lifted starts.
   */
  public void onTapToType() {
    isTapToType = true;
  }

  public boolean isEnableLiftToType() {
    return typingMethod != DOUBLE_TAP;
  }

  public void setInterpretationReceiver(Pipeline.InterpretationReceiver interpretationReceiver) {
    this.interpretationReceiver = interpretationReceiver;
  }

  public void setActorState(ActorState actorState) {
    this.actorState = actorState;
  }

  //////////////////////////////////////////////////////////////////////////////////////////////////
  // Setters and getters for Setting values.

  public void setSingleTapEnabled(boolean enabled) {
    isSingleTapEnabled = enabled;
  }

  public void setKeyHolder(@Nullable KeyHolder keyHolder) {
    this.keyHolder = keyHolder;
  }

  /** Sets whether a key touched until the hold delay ends is pressed down until the finger lifts. */
  public void setHoldKeysDown(boolean holdKeysDown) {
    this.holdKeysDown = holdKeysDown;
  }

  /**
   * Presses {@code key} down for the rest of the touch, if keys are held down and it has
   * accessibility focus, where Android presses. Returns whether it is held down. Keys of Gboard
   * 18.8 and later aren't: Gboard runs its popup of alternative characters from touch
   * exploration's hover, which a key pressed down ends, so their long press opens the popup as
   * touch exploration goes on.
   */
  private boolean holdKeyDown(@Nullable AccessibilityNodeInfoCompat key) {
    if (!holdKeysDown
        || keyHolder == null
        || key == null
        || Scripts.longPressAfterMs(key) > 0
        || !supportsLiftToType(key)
        || KeyboardExploration.usesTouchExploration(context, key.getPackageName())) {
      return false;
    }
    key.refresh();
    return key.isAccessibilityFocused() && keyHolder.holdFocusedItemDown();
  }

  public boolean getSingleTapEnabled() {
    return isSingleTapEnabled;
  }

  public boolean onTouchExplorationAction(
      TouchExplorationAction touchExplorationAction, EventId eventId) {

    return switch (touchExplorationAction.type) {
      case TouchExplorationAction.TOUCH_INTERACTION_START -> handleTouchInteractionStart(eventId);
      case TouchExplorationAction.HOVER_ENTER ->
          handleHoverEnterNode(touchExplorationAction.touchedFocusableNode, eventId);
      case TouchExplorationAction.TOUCH_INTERACTION_END -> handleTouchInteractionEnd(eventId);
      default ->
          // Do nothing.
          false;
    };
  }

  /**
   * Handles the beginning of a new touch interaction event. It cancels the ongoing speech and reset
   * variables.
   *
   * @return {@code true} if successfully performs an accessibility action.
   */
  private boolean handleTouchInteractionStart(EventId eventId) {
    // Reset cached information at the beginning of a new touch interaction cycle.
    reset();
    fingerAtScreenEdge = false;
    leftScreenEdgeTimeMs = Long.MAX_VALUE;
    nodeAtScreenEdge = null;
    isTapExploration = false;

    touchInteractionStartTime = SystemClock.uptimeMillis();
    // From the event: a busy main thread can handle it after placing focus that came after the
    // finger went down.
    touchDownTimeMs =
        (eventId != null && eventId.getEventTimeMs() > 0)
            ? eventId.getEventTimeMs()
            : touchInteractionStartTime;

    interpretationReceiver.input(eventId, null, Interpretation.TouchInteraction.create(true));
    // The circle menu speaks the item under the finger as the touch starts, before this event
    // arrives, so stopping speech here would cut that item off. Focus that a window change placed
    // after the finger went down is spoken after it too; the first item touched decides whether
    // that speech stops.
    if (isSpeaking()
        && !RadialMenuController.getAnyShowing()
        && windowFocusAfterTouchDown(/* node= */ null) == null) {
      // We refocus and re-announce a node if TalkBack is currently speaking.
      mayBeRefocusAction = true;
      interpretationReceiver.input(
          eventId, /* event= */ null, Interpretation.Touch.create(TOUCH_START));
    }
    // Always return false because no accessibility action is performed.
    return false;
  }

  /** Resets the cached information of the current touch interaction. */
  private void reset() {
    lastFocusableNodeBeingTouched = null;

    hasHoveredEnterNode = false;
    tapToTypeKey = null;
    tapToActivateNode = null;

    // Everything is possible at the beginning.
    mayBeRefocusAction = true;
    mayBeSingleTap = true;
    mayBeLiftToType = true;
    longPressedGboardKey = false;
    longPressedKey = null;
    isSplitTap = false;
    heldToCancel = false;
    commandDuringTouch = false;
    hoverFocusHeld = false;
  }

  /**
   * Handles hover enter events.
   *
   * @return {@code true} if successfully performs an accessibility action.
   */
  private boolean handleHoverEnterNode(
      @Nullable AccessibilityNodeInfoCompat touchedFocusableNode, EventId eventId) {
    if (isTapToType && tapToTypeKey != null) {
      return false;
    }
    if (hoverFocusHeld) {
      return false;
    }
    if (fingerAtScreenEdge
        && eventId != null
        && eventId.getEventTimeMs() >= leftScreenEdgeTimeMs
        && touchedFocusableNode != null
        && !touchedFocusableNode.equals(nodeAtScreenEdge)) {
      // The finger has moved back up from the strip at the bottom of the screen to another item.
      // Back on the item it touched at the edge, it may only be rolling as it lifts.
      fingerAtScreenEdge = false;
    }
    if (isRepeatedHover(touchedFocusableNode)) {
      return true;
    }
    postDelayHandler.cancelLongPress();
    postDelayHandler.cancelRefocusTimeout();
    boolean keepsSpeech = keepsWindowFocusSpeech(touchedFocusableNode);
    if (keepsSpeech) {
      // The item's speech plays on, and the item is not focused and spoken again.
      mayBeRefocusAction = false;
    } else if (touchedFocusableNode != null && !touchedFocusableNode.isAccessibilityFocused()) {
      // TalkBack do not enter the focused view with Split-typing & Lift-to-type the same time. When
      // focused moved into a new node, by default, TalkBack assumes the lift-to-type until a
      // split-typing gesture detected.
      isSplitTap = false;
      interpretationReceiver.input(
          eventId, /* event= */ null, Interpretation.Touch.create(TOUCH_ENTERED_UNFOCUSED_NODE));
    } else if (!hasHoveredEnterNode && isSpeaking()) {
      // Speech that started after the finger went down, such as an app's announcement, isn't
      // stopped at the start of the touch, and an item that is already focused is spoken after
      // speech that new speech can't interrupt.
      interpretationReceiver.input(
          eventId, /* event= */ null, Interpretation.Touch.create(TOUCH_START));
    }
    if (tapToActivateEnabled
        && !hasHoveredEnterNode
        && touchedFocusableNode != null
        && isTapExploration
        && !typesOnLift(touchedFocusableNode)) {
      // Touch exploration started after the finger lifted, so the touch was a tap: the item is
      // activated when the touch ends, which follows at once, without being focused first.
      hasHoveredEnterNode = true;
      tapToActivateNode = touchedFocusableNode;
      lastFocusableNodeBeingTouched = touchedFocusableNode;
      return false;
    }
    tapToActivateNode = null;
    boolean result;
    if (isTapToType
        && !hasHoveredEnterNode
        && touchedFocusableNode != null
        && supportsLiftToType(touchedFocusableNode)) {
      // The key is typed when the touch ends, which follows at once.
      hasHoveredEnterNode = true;
      tapToTypeKey = touchedFocusableNode;
      result = false;
    } else if (!hasHoveredEnterNode) {
      hasHoveredEnterNode = true;
      // Handle the first node being touched.
      result = !keepsSpeech && onHoverEnterFirstNode(touchedFocusableNode, eventId);
    } else {
      result = onHoverEnterGeneralNode(touchedFocusableNode, eventId);
    }

    // Reset it when last touched node is changed, except in Gboard's popup, which types its
    // character itself.
    mayBeLiftToType = !longPressedGboardKey;
    lastFocusableNodeBeingTouched = touchedFocusableNode;

    int scriptLongPressMs = Scripts.longPressAfterMs(touchedFocusableNode);
    if (scriptLongPressMs > 0 && AccessibilityNodeInfoUtils.isLongClickable(touchedFocusableNode)) {
      postDelayHandler.longPressAfterTimeout(scriptLongPressMs);
    }
    // Each item the finger moves to can be activated again, and held again to cancel.
    heldToCancel = false;
    postDelayHandler.cancelHoldToCancel();
    if (holdToCancelMs > 0 && touchedFocusableNode != null && scriptLongPressMs <= 0) {
      postDelayHandler.holdToCancelAfter(holdToCancelMs);
    }
    return result;
  }

  /**
   * Whether this touch has already focused {@code node}, though its copy says it has no focus. Apps
   * can send several hovers for one item, and until the app's focus event arrives, the later ones
   * carry such copies. Handling them as a move to an unfocused item would stop the item's speech.
   */
  private boolean isRepeatedHover(@Nullable AccessibilityNodeInfoCompat node) {
    return node != null
        && hasHoveredEnterNode
        && !node.isAccessibilityFocused()
        && node.equals(lastFocusableNodeBeingTouched)
        && hasAccessibilityFocusNow(node);
  }

  /**
   * Whether the first item this touch reaches is the one that a window change focused after the
   * finger went down, such as the icon focused last on the home screen. The item is spoken from
   * that focus, so touching it doesn't stop its speech and say it again. The copy of the item may
   * not show the focus yet, as the app's focus event can come after the hover.
   */
  private boolean keepsWindowFocusSpeech(@Nullable AccessibilityNodeInfoCompat node) {
    return node != null
        && !hasHoveredEnterNode
        && windowFocusAfterTouchDown(node) != null
        && !typesOnLift(node)
        && (node.isAccessibilityFocused() || hasAccessibilityFocusNow(node));
  }

  /**
   * Returns the last focus action if a window change placed it, with speech, after the finger of
   * this touch went down, on {@code node} if not null; otherwise null.
   */
  private @Nullable FocusActionRecord windowFocusAfterTouchDown(
      @Nullable AccessibilityNodeInfoCompat node) {
    @Nullable FocusActionRecord record = lastFocusAction();
    return isWindowFocusAfterTouchDown(record, node, touchDownTimeMs) ? record : null;
  }

  @VisibleForTesting
  static boolean isWindowFocusAfterTouchDown(
      @Nullable FocusActionRecord record,
      @Nullable AccessibilityNodeInfoCompat node,
      long touchDownTimeMs) {
    return record != null
        && record.getExtraInfo().sourceAction == FocusActionInfo.SCREEN_STATE_CHANGE
        && !record.getExtraInfo().forceMuteFeedback
        && record.getActionTime() >= touchDownTimeMs
        && (node == null || node.equals(record.getFocusedNode()));
  }

  @VisibleForTesting
  protected @Nullable FocusActionRecord lastFocusAction() {
    return actorState == null ? null : actorState.getFocusHistory().getLastFocusActionRecord();
  }

  @VisibleForTesting
  protected boolean isSpeaking() {
    return actorState.getSpeechState().isSpeaking();
  }

  /** Reads {@code node} again from the app, and returns whether it has accessibility focus. */
  @VisibleForTesting
  protected boolean hasAccessibilityFocusNow(AccessibilityNodeInfoCompat node) {
    return node.refresh() && node.isAccessibilityFocused();
  }

  /**
   * Handles the first node being touched during touch exploration.
   *
   * @return {@code true} if successfully performs an accessibility action.
   */
  private boolean onHoverEnterFirstNode(
      @Nullable AccessibilityNodeInfoCompat touchedFocusableNode, EventId eventId) {
    if (touchedFocusableNode == null || !touchedFocusableNode.isAccessibilityFocused()) {
      return onHoverEnterGeneralNode(touchedFocusableNode, eventId);
    }

    if (typesOnLift(touchedFocusableNode)) {
      if (touchedFocusableNode.isAccessibilityFocused()) {
        mayBeRefocusAction = false;
        if (AccessibilityNodeInfoUtils.isLongClickable(touchedFocusableNode)) {
          postDelayHandler.longPressAfterTimeout();
        }

        interpretationReceiver.input(
            EVENT_ID_UNTRACKED,
            /* event= */ null,
            new Interpretation.CompositorID(EVENT_INPUT_DESCRIBE_NODE),
            touchedFocusableNode);

      } else {
        mayBeRefocusAction = true;
        if (AccessibilityNodeInfoUtils.isLongClickable(touchedFocusableNode)) {
          postDelayHandler.longPressAfterTimeout();
        }
      }
      return false;
    }

    if (isSingleTapEnabled) {
      // Post delay to refocus on it.
      // If user hovers enter another node before timeout, cancel refocus action.
      // If user lifts finger before timeout, cancel refocus action and click(single-tap) on the
      // node.
      postDelayHandler.refocusAfterTimeout();
    } else {
      return touchFocusedNode(touchedFocusableNode, eventId);
    }
    return false;
  }

  /**
   * @return {@code true} if the user's lift-to-activate setting says that lifting the finger on
   *     {@code node} should activate it.
   */
  private boolean shouldLiftToActivate(@Nullable AccessibilityNodeInfoCompat node) {
    if (node == null) {
      return false;
    }
    if (Scripts.liftsToActivate(node)) {
      return true;
    }
    LiftToActivateMode mode =
        LiftToActivateMode.fromPrefValue(
            SharedPreferencesUtils.getSharedPreferences(context)
                .getString(context.getString(R.string.pref_lift_to_activate_key), null));
    return LiftToActivate.shouldActivate(
        mode, mode == LiftToActivateMode.NAVIGATION_BAR && isNavigationBarButton(node));
  }

  /**
   * Returns whether {@code node} is a button of the system navigation bar: a System UI button with
   * a navigation bar view id, or any node in a system window shaped like a navigation bar, since
   * not every phone draws the bar in System UI.
   */
  private boolean isNavigationBarButton(AccessibilityNodeInfoCompat node) {
    if (LiftToActivate.isNavigationBarButton(node.getPackageName(), node.getViewIdResourceName())) {
      return true;
    }
    AccessibilityWindowInfoCompat window = AccessibilityNodeInfoUtils.getWindow(node);
    if (window == null || window.getType() != AccessibilityWindowInfoCompat.TYPE_SYSTEM) {
      return false;
    }
    Rect bounds = new Rect();
    window.getBoundsInScreen(bounds);
    Point display = ScreenUtils.getRealScreenSize(context);
    return DirectTouchRegions.INSTANCE.isNavigationBar(
        bounds.left, bounds.top, bounds.right, bounds.bottom, display.x, display.y);
  }

  /**
   * Returns whether lifting the finger on {@code node} types it: a key with a typing method other
   * than double-tap, or a PIN pad key as PIN pad typing says.
   */
  private boolean typesOnLift(@Nullable AccessibilityNodeInfoCompat node) {
    if (pinPadTyping != PIN_PAD_SAME_AS_KEYBOARD && isPinPadKey(node)) {
      return pinPadTyping == PIN_PAD_LIFT_TO_TYPE;
    }
    return isEnableLiftToType() && supportsLiftToType(node);
  }

  /**
   * Returns whether {@code node} is a text entry key outside the keyboard, such as a key of the
   * lock screen PIN pad.
   */
  @VisibleForTesting
  static boolean isPinPadKey(@Nullable AccessibilityNodeInfoCompat node) {
    return node != null
        && Role.getRole(node) == Role.ROLE_TEXT_ENTRY_KEY
        && !AccessibilityNodeInfoUtils.isKeyboard(node);
  }

  /** @return {@code true} if the role of node support lift-to-type functionality. */
  private boolean supportsLiftToType(AccessibilityNodeInfoCompat accessibilityNodeInfoCompat) {
    if (pinPadTyping != PIN_PAD_SAME_AS_KEYBOARD && isPinPadKey(accessibilityNodeInfoCompat)) {
      return pinPadTyping == PIN_PAD_LIFT_TO_TYPE;
    }
    if (typingMethod == LIFT_TO_TYPE_EXCEPT_ACTION_KEY
        && !liftsToType(typingMethod, accessibilityNodeInfoCompat)) {
      return false;
    }
    if (Role.getRole(accessibilityNodeInfoCompat) == Role.ROLE_TEXT_ENTRY_KEY) {
      return true;
    } else if (!liftsToTypeAnyKey(typingMethod)) {
      return false;
    }

    AccessibilityWindowInfoCompat window =
        AccessibilityNodeInfoUtils.getWindow(accessibilityNodeInfoCompat);
    return (AccessibilityWindowInfoUtils.getType(window) == TYPE_INPUT_METHOD);
  }

  /** @return {@code true} if successfully performs an accessibility action. */
  private boolean onHoverEnterGeneralNode(
      AccessibilityNodeInfoCompat touchedFocusableNode, EventId eventId) {
    // We'll try to focus on some node, it must not be a single tap action, nor a refocus action.
    mayBeSingleTap = false;
    mayBeRefocusAction = false;
    if (touchedFocusableNode == null) {
      interpretationReceiver.input(
          eventId, /* event= */ null, Interpretation.Touch.create(TOUCH_NOTHING));
      return false;
    } else {
      return touchNewNode(touchedFocusableNode, eventId);
    }
  }

  /**
   * Handles the end of an ongoing touch interaction event. Tries to perform click action in
   * single-tap mode or lift-to-type mode.
   *
   * @return {@code true} if successfully performs an accessibility action.
   */
  private boolean handleTouchInteractionEnd(EventId eventId) {
    // Touch interaction end, clear all the post-delayed actions.
    // TODO: Shall we also cancel empty touch feedback?
    postDelayHandler.cancelRefocusTimeout();
    postDelayHandler.cancelLongPress();
    postDelayHandler.cancelHoldToCancel();

    long currentTime = SystemClock.uptimeMillis();
    if (longPressedGboardKey) {
      GboardPopupNotes.onTouchEnd(lastFocusableNodeBeingTouched);
    }

    boolean result = false;
    boolean liftActivates = liftActivates();
    if (typesOnHoverExit(lastFocusableNodeBeingTouched)) {
      LogUtils.v(TAG, "Not activating: the keyboard types the key as the hover exits");
    } else if (commandDuringTouch) {
      LogUtils.v(TAG, "Not activating: a command ran during the touch");
    } else if (liftActivates && fingerAtScreenEdge) {
      LogUtils.v(TAG, "Not activating: the finger lifted at the edge of the screen");
    } else if (liftActivates && heldToCancel) {
      LogUtils.v(TAG, "Not activating: the finger was held on the item to cancel");
    } else if (tapToActivateNode != null) {
      // Tap to activate.
      result =
          interpretationReceiver.input(
              eventId, /* event= */ null, Interpretation.Touch.create(LIFT, tapToActivateNode));
    } else if (liftActivates) {
      // Perform click action for lift-to-type mode.
      analytics.onGesture(GESTURE_LIFT_TO_TYPE);
      result =
          interpretationReceiver.input(
              eventId,
              /* event= */ null,
              Interpretation.Touch.create(LIFT, lastFocusableNodeBeingTouched));
    } else if (isSingleTapEnabled
        && mayBeSingleTap
        && (currentTime - touchInteractionStartTime < TAP_TIMEOUT_MS)) {
      // Perform click for single-tap mode.
      result =
          interpretationReceiver.input(
              eventId,
              /* event= */ null,
              Interpretation.Touch.create(TAP, lastFocusableNodeBeingTouched));
    }
    // Perform Custom Action menu switching in reading control
    interpretationReceiver.input(eventId, null, Interpretation.TouchInteraction.create(false));

    reset();
    isTapToType = false;
    isTapExploration = false;
    return result;
  }

  /**
   * Holding the finger on an item with Lift to activate makes lifting it activate nothing. Keys
   * that lift to type are left to their own long press.
   */
  private void holdToCancel() {
    AccessibilityNodeInfoCompat node = lastFocusableNodeBeingTouched;
    if (node == null
        || !mayBeLiftToType
        || isSplitTap
        || typesOnLift(node)
        || !shouldLiftToActivate(node)) {
      return;
    }
    heldToCancel = true;
    LogUtils.v(TAG, "Held on the item: lifting activates nothing");
    if (liftCancelledFeedback != null) {
      liftCancelledFeedback.run();
    }
  }

  /**
   * Makes lifting the finger of the touch in progress activate and type nothing, after a command ran
   * during the touch, such as a volume key long press while touching the screen.
   */
  public void dropLiftActivation() {
    commandDuringTouch = true;
    postDelayHandler.cancelLongPress();
    postDelayHandler.cancelHoldToCancel();
  }

  /**
   * Sets whether touch exploration of the touch in progress leaves the accessibility focus where it
   * is, while other fingers make hold gestures.
   */
  public void setHoverFocusHeld(boolean held) {
    hoverFocusHeld = held;
  }

  /**
   * Sets whether the finger of the touch in progress is at the edge of the screen, where lifting it
   * activates nothing.
   */
  public void setFingerAtScreenEdge(boolean atEdge) {
    fingerAtScreenEdge = atEdge;
    leftScreenEdgeTimeMs = Long.MAX_VALUE;
    nodeAtScreenEdge = atEdge ? lastFocusableNodeBeingTouched : null;
  }

  /**
   * Forgets the item the touch in progress touched last, so that lifting the finger now activates
   * nothing, as when it leaves Gboard for a part of the screen with nothing to focus.
   */
  public void forgetTouchedNode() {
    if (longPressedKey != null) {
      GboardPopupNotes.onKeyboardLeft();
    }
    postDelayHandler.cancelLongPress();
    postDelayHandler.cancelRefocusTimeout();
    postDelayHandler.cancelHoldToCancel();
    lastFocusableNodeBeingTouched = null;
  }

  /**
   * Notes that the finger left the strip at the bottom of the screen at {@code timeMs}, by moving
   * back up or by lifting.
   */
  public void onFingerLeftScreenEdge(long timeMs) {
    leftScreenEdgeTimeMs = timeMs;
  }

  /** Sets how long the finger stays on an item for lifting it to activate nothing; 0 for never. */
  public void setHoldToCancelMs(long ms) {
    holdToCancelMs = Math.max(0, ms);
  }

  /** Sets what plays when holding or the edge of the screen cancels an activation. */
  public void setLiftCancelledFeedback(@Nullable Runnable feedback) {
    liftCancelledFeedback = feedback;
  }

  /** Sets whether a tap that lifts before the item under it is focused activates the item. */
  public void setTapToActivateEnabled(boolean enabled) {
    tapToActivateEnabled = enabled;
  }

  /**
   * How long after focus moved a quick tap may still be the first tap of a double tap on the item
   * just focused. Later, with Tap to activate, a quick tap activates the item under it as the
   * finger lifts.
   */
  private static final long DOUBLE_TAP_AFTER_FOCUS_MS = 3000;

  /**
   * Returns whether a quick tap now activates the item under it as the finger lifts, without
   * waiting for a second tap: with Tap to activate, unless focus moved in the last {@link
   * #DOUBLE_TAP_AFTER_FOCUS_MS}.
   */
  public boolean quickTapActivatesAtOnce() {
    if (!tapToActivateEnabled || actorState == null) {
      return false;
    }
    @Nullable FocusActionRecord lastFocus = actorState.getFocusHistory().getLastFocusActionRecord();
    return lastFocus == null
        || SystemClock.uptimeMillis() - lastFocus.getActionTime() > DOUBLE_TAP_AFTER_FOCUS_MS;
  }

  /**
   * Called when touch exploration of the touch in progress starts after its finger lifted, so the
   * touch was a tap, before touch exploration finds the item under it.
   */
  public void onTapExploration() {
    isTapExploration = true;
  }

  /**
   * Returns whether lifting the finger now activates the item it last touched, with Lift to
   * activate, or types the key, with lift to type.
   */
  public boolean liftActivates() {
    return !commandDuringTouch
        && mayBeLiftToType
        && !isSplitTap
        && !typesOnHoverExit(lastFocusableNodeBeingTouched)
        && (typesOnLift(lastFocusableNodeBeingTouched)
            || shouldLiftToActivate(lastFocusableNodeBeingTouched));
  }

  /**
   * If the focused node exists, then 1. When splitTapEverywhere is configured and either it set
   * text entry key or the window type is IME, perform click action. 2. Otherwise, perform click
   * action for all clickable nodes.
   *
   * @return {@code true} if successfully performs click action.
   */
  public boolean performSplitTap(EventId eventId) {
    if (lastFocusableNodeBeingTouched != null) {
      if (splitTapEverywhere
          || (Role.getRole(lastFocusableNodeBeingTouched) == Role.ROLE_TEXT_ENTRY_KEY
              || AccessibilityWindowInfoUtils.getType(
                      AccessibilityNodeInfoUtils.getWindow(lastFocusableNodeBeingTouched))
                  == TYPE_INPUT_METHOD)) {
        // Perform click action for lift-to-type mode.
        interpretationReceiver.input(
            eventId,
            /* event= */ null,
            Interpretation.Touch.create(LIFT, lastFocusableNodeBeingTouched));
        isSplitTap = true;
        return true;
      }
    }
    return false;
  }

  /**
   * Clicks the keyboard key long-pressed during this touch, in place of the item the finger lifts
   * on. Returns false if none was.
   */
  public boolean clickLongPressedKey(EventId eventId) {
    AccessibilityNodeInfoCompat key = longPressedKey;
    if (key == null) {
      return false;
    }
    longPressedKey = null;
    // The end of the touch types nothing more.
    mayBeLiftToType = false;
    interpretationReceiver.input(
        eventId, /* event= */ null, Interpretation.Touch.create(LIFT, key));
    return true;
  }

  private boolean touchFocusedNode(AccessibilityNodeInfoCompat node, @Nullable EventId eventId) {
    return mayBeRefocusAction
        && (node != null)
        && interpretationReceiver.input(
            eventId, /* event= */ null, Interpretation.Touch.create(TOUCH_FOCUSED_NODE, node));
  }

  private boolean touchNewNode(AccessibilityNodeInfoCompat node, EventId eventId) {

    boolean result =
        interpretationReceiver.input(
            eventId, /* event= */ null, Interpretation.Touch.create(TOUCH_UNFOCUSED_NODE, node));

    if (result
        && typesOnLift(node)
        && AccessibilityNodeInfoUtils.isLongClickable(node)) {
      postDelayHandler.longPressAfterTimeout();
    }
    return result;
  }

  /** Delays for detecting long-presses and unique touches */
  private static class PostDelayHandler
      extends WeakReferenceHandler<FocusProcessorForTapAndTouchExploration> {
    private static final int MSG_REFOCUS = 1;
    private static final int MSG_LONG_CLICK_LAST_NODE = 2;
    private static final int MSG_HOLD_TO_CANCEL = 3;

    private long longPressDelayMs;

    private PostDelayHandler(
        FocusProcessorForTapAndTouchExploration parent, long longPressDelayMs) {
      super(parent);
      this.longPressDelayMs = longPressDelayMs;
    }

    @Override
    protected void handleMessage(Message msg, FocusProcessorForTapAndTouchExploration parent) {
      if (parent == null) {
        return;
      }
      switch (msg.what) {
        case MSG_REFOCUS ->
            parent.touchFocusedNode(parent.lastFocusableNodeBeingTouched, /* eventId= */ null);
        case MSG_LONG_CLICK_LAST_NODE -> {
          AccessibilityNodeInfoCompat node = parent.lastFocusableNodeBeingTouched;
          if (parent.holdKeyDown(node)) {
            // The key goes up when the finger lifts, so lifting doesn't type it again.
            parent.mayBeLiftToType = false;
          } else if (parent.supportsLiftToType(node) || Scripts.longPressAfterMs(node) > 0) {
            // A hover sent to Gboard ends first: its exit on Gboard's popup of alternative
            // characters, which the long press opens, would type one.
            KeyboardHover.exitThen(
                () -> {
                  if (node == null || node != parent.lastFocusableNodeBeingTouched) {
                    // The touch ended, or moved to another item, while the hover ended.
                    return;
                  }
                  if (KeyboardExploration.usesTouchExploration(
                      parent.context, node.getPackageName())) {
                    parent.longPressedGboardKey = true;
                    GboardPopupNotes.onLongPress(node);
                  }
                  parent.interpretationReceiver.input(
                      /* eventId= */ null,
                      /* event= */ null,
                      Interpretation.Touch.create(LONG_PRESS, node));
                  parent.longPressedKey = node;
                  parent.mayBeLiftToType = false;
                });
          }
        }
        case MSG_HOLD_TO_CANCEL -> parent.holdToCancel();
        default -> {}
      }
    }

    private void holdToCancelAfter(long delayMs) {
      removeMessages(MSG_HOLD_TO_CANCEL);
      sendEmptyMessageDelayed(MSG_HOLD_TO_CANCEL, delayMs);
    }

    private void cancelHoldToCancel() {
      removeMessages(MSG_HOLD_TO_CANCEL);
    }

    /**
     * Long-presses the key being touched after Touch and hold delay when typing, unless it is Off,
     * 0, when a held key is never long-pressed or held down.
     */
    private void longPressAfterTimeout() {
      if (longPressDelayMs <= 0) {
        return;
      }
      longPressAfterTimeout(longPressDelayMs);
    }

    private void longPressAfterTimeout(long delayMs) {
      removeMessages(MSG_LONG_CLICK_LAST_NODE);
      sendEmptyMessageDelayed(MSG_LONG_CLICK_LAST_NODE, delayMs);
    }

    private void cancelLongPress() {
      removeMessages(MSG_LONG_CLICK_LAST_NODE);
    }

    private void refocusAfterTimeout() {
      removeMessages(MSG_REFOCUS);

      final Message msg = obtainMessage(MSG_REFOCUS);
      sendMessageDelayed(msg, TAP_TIMEOUT_MS);
    }

    private void cancelRefocusTimeout() {
      removeMessages(MSG_REFOCUS);
    }
  }

  public void setTypingMethod(@TypingMethod int type) {
    if (!splitTapEverywhere || typingMethod != type) {
      reset();
      typingMethod = type;
    }
  }

  @TypingMethod
  public int getTypingMethod() {
    return typingMethod;
  }

  /** Sets how keys of a PIN pad outside the keyboard are typed. */
  public void setPinPadTyping(@PinPadTyping int pinPadTyping) {
    this.pinPadTyping = pinPadTyping;
  }

  /** Sets Touch and hold delay when typing; 0 or less is Off, which never long-presses keys. */
  public void setTypingLongPressDurationMs(int duration) {
    longPressDuration = (long) duration;
    if (postDelayHandler != null) {
      postDelayHandler.longPressDelayMs = longPressDuration;
    }
  }
}
