/*
 * Copyright (C) 2012 Google Inc.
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

package io.github.aaron_gh.sandfly.braille.brailledisplay.controller;

import static io.github.aaron_gh.sandfly.braille.brltty.BrailleInputEvent.CMD_ACTIVATE_CURRENT;
import static io.github.aaron_gh.sandfly.braille.brltty.BrailleInputEvent.CMD_LONG_PRESS_CURRENT;
import static io.github.aaron_gh.sandfly.braille.brltty.BrailleInputEvent.CMD_NAV_CHARACTER_NEXT;
import static io.github.aaron_gh.sandfly.braille.brltty.BrailleInputEvent.CMD_NAV_CHARACTER_PREVIOUS;
import static io.github.aaron_gh.sandfly.braille.brltty.BrailleInputEvent.CMD_NAV_WORD_NEXT;
import static io.github.aaron_gh.sandfly.braille.brltty.BrailleInputEvent.CMD_NAV_WORD_PREVIOUS;
import static io.github.aaron_gh.sandfly.braille.brltty.BrailleInputEvent.CMD_BRAILLE_FOCUS_TO_FOCUS;
import static io.github.aaron_gh.sandfly.braille.brltty.BrailleInputEvent.CMD_FOCUS_TO_BRAILLE_FOCUS;
import static io.github.aaron_gh.sandfly.braille.brltty.BrailleInputEvent.CMD_OBJECT_FIRST_CHILD;
import static io.github.aaron_gh.sandfly.braille.brltty.BrailleInputEvent.CMD_OBJECT_NEXT;
import static io.github.aaron_gh.sandfly.braille.brltty.BrailleInputEvent.CMD_OBJECT_PARENT;
import static io.github.aaron_gh.sandfly.braille.brltty.BrailleInputEvent.CMD_OBJECT_PREVIOUS;
import static io.github.aaron_gh.sandfly.braille.brltty.BrailleInputEvent.CMD_ARIA_LANDMARK_NEXT;
import static io.github.aaron_gh.sandfly.braille.brltty.BrailleInputEvent.CMD_ARIA_LANDMARK_NEXT_IN_BROWSE;
import static io.github.aaron_gh.sandfly.braille.brltty.BrailleInputEvent.CMD_ARIA_LANDMARK_PREVIOUS;
import static io.github.aaron_gh.sandfly.braille.brltty.BrailleInputEvent.CMD_BRAILLE_DISPLAY_SETTINGS;
import static io.github.aaron_gh.sandfly.braille.brltty.BrailleInputEvent.CMD_BRAILLE_KEY;
import static io.github.aaron_gh.sandfly.braille.brltty.BrailleInputEvent.CMD_BUTTON_NEXT;
import static io.github.aaron_gh.sandfly.braille.brltty.BrailleInputEvent.CMD_BUTTON_NEXT_IN_BROWSE;
import static io.github.aaron_gh.sandfly.braille.brltty.BrailleInputEvent.CMD_BUTTON_PREVIOUS;
import static io.github.aaron_gh.sandfly.braille.brltty.BrailleInputEvent.CMD_CHECKBOX_NEXT;
import static io.github.aaron_gh.sandfly.braille.brltty.BrailleInputEvent.CMD_CHECKBOX_NEXT_IN_BROWSE;
import static io.github.aaron_gh.sandfly.braille.brltty.BrailleInputEvent.CMD_CHECKBOX_PREVIOUS;
import static io.github.aaron_gh.sandfly.braille.brltty.BrailleInputEvent.CMD_COMBO_BOX_NEXT;
import static io.github.aaron_gh.sandfly.braille.brltty.BrailleInputEvent.CMD_COMBO_BOX_NEXT_IN_BROWSE;
import static io.github.aaron_gh.sandfly.braille.brltty.BrailleInputEvent.CMD_COMBO_BOX_PREVIOUS;
import static io.github.aaron_gh.sandfly.braille.brltty.BrailleInputEvent.CMD_CONTROL_NEXT;
import static io.github.aaron_gh.sandfly.braille.brltty.BrailleInputEvent.CMD_CONTROL_NEXT_IN_BROWSE;
import static io.github.aaron_gh.sandfly.braille.brltty.BrailleInputEvent.CMD_CONTROL_PREVIOUS;
import static io.github.aaron_gh.sandfly.braille.brltty.BrailleInputEvent.CMD_EDIT_FIELD_NEXT;
import static io.github.aaron_gh.sandfly.braille.brltty.BrailleInputEvent.CMD_EDIT_FIELD_NEXT_IN_BROWSE;
import static io.github.aaron_gh.sandfly.braille.brltty.BrailleInputEvent.CMD_EDIT_FIELD_PREVIOUS;
import static io.github.aaron_gh.sandfly.braille.brltty.BrailleInputEvent.CMD_GRAPHIC_NEXT;
import static io.github.aaron_gh.sandfly.braille.brltty.BrailleInputEvent.CMD_GRAPHIC_NEXT_IN_BROWSE;
import static io.github.aaron_gh.sandfly.braille.brltty.BrailleInputEvent.CMD_GRAPHIC_PREVIOUS;
import static io.github.aaron_gh.sandfly.braille.brltty.BrailleInputEvent.CMD_HEADING_1_NEXT;
import static io.github.aaron_gh.sandfly.braille.brltty.BrailleInputEvent.CMD_HEADING_1_NEXT_IN_BROWSE;
import static io.github.aaron_gh.sandfly.braille.brltty.BrailleInputEvent.CMD_HEADING_1_PREVIOUS;
import static io.github.aaron_gh.sandfly.braille.brltty.BrailleInputEvent.CMD_HEADING_2_NEXT;
import static io.github.aaron_gh.sandfly.braille.brltty.BrailleInputEvent.CMD_HEADING_2_NEXT_IN_BROWSE;
import static io.github.aaron_gh.sandfly.braille.brltty.BrailleInputEvent.CMD_HEADING_2_PREVIOUS;
import static io.github.aaron_gh.sandfly.braille.brltty.BrailleInputEvent.CMD_HEADING_3_NEXT;
import static io.github.aaron_gh.sandfly.braille.brltty.BrailleInputEvent.CMD_HEADING_3_NEXT_IN_BROWSE;
import static io.github.aaron_gh.sandfly.braille.brltty.BrailleInputEvent.CMD_HEADING_3_PREVIOUS;
import static io.github.aaron_gh.sandfly.braille.brltty.BrailleInputEvent.CMD_HEADING_4_NEXT;
import static io.github.aaron_gh.sandfly.braille.brltty.BrailleInputEvent.CMD_HEADING_4_NEXT_IN_BROWSE;
import static io.github.aaron_gh.sandfly.braille.brltty.BrailleInputEvent.CMD_HEADING_4_PREVIOUS;
import static io.github.aaron_gh.sandfly.braille.brltty.BrailleInputEvent.CMD_HEADING_5_NEXT;
import static io.github.aaron_gh.sandfly.braille.brltty.BrailleInputEvent.CMD_HEADING_5_NEXT_IN_BROWSE;
import static io.github.aaron_gh.sandfly.braille.brltty.BrailleInputEvent.CMD_HEADING_5_PREVIOUS;
import static io.github.aaron_gh.sandfly.braille.brltty.BrailleInputEvent.CMD_HEADING_6_NEXT;
import static io.github.aaron_gh.sandfly.braille.brltty.BrailleInputEvent.CMD_HEADING_6_NEXT_IN_BROWSE;
import static io.github.aaron_gh.sandfly.braille.brltty.BrailleInputEvent.CMD_HEADING_6_PREVIOUS;
import static io.github.aaron_gh.sandfly.braille.brltty.BrailleInputEvent.CMD_HEADING_NEXT;
import static io.github.aaron_gh.sandfly.braille.brltty.BrailleInputEvent.CMD_HEADING_NEXT_IN_BROWSE;
import static io.github.aaron_gh.sandfly.braille.brltty.BrailleInputEvent.CMD_HEADING_PREVIOUS;
import static io.github.aaron_gh.sandfly.braille.brltty.BrailleInputEvent.CMD_HELP;
import static io.github.aaron_gh.sandfly.braille.brltty.BrailleInputEvent.CMD_KEY_ENTER;
import static io.github.aaron_gh.sandfly.braille.brltty.BrailleInputEvent.CMD_LINK_NEXT;
import static io.github.aaron_gh.sandfly.braille.brltty.BrailleInputEvent.CMD_LINK_NEXT_IN_BROWSE;
import static io.github.aaron_gh.sandfly.braille.brltty.BrailleInputEvent.CMD_LINK_PREVIOUS;
import static io.github.aaron_gh.sandfly.braille.brltty.BrailleInputEvent.CMD_LIST_ITEM_NEXT;
import static io.github.aaron_gh.sandfly.braille.brltty.BrailleInputEvent.CMD_LIST_ITEM_NEXT_IN_BROWSE;
import static io.github.aaron_gh.sandfly.braille.brltty.BrailleInputEvent.CMD_LIST_ITEM_PREVIOUS;
import static io.github.aaron_gh.sandfly.braille.brltty.BrailleInputEvent.CMD_LIST_NEXT;
import static io.github.aaron_gh.sandfly.braille.brltty.BrailleInputEvent.CMD_LIST_NEXT_IN_BROWSE;
import static io.github.aaron_gh.sandfly.braille.brltty.BrailleInputEvent.CMD_LIST_PREVIOUS;
import static io.github.aaron_gh.sandfly.braille.brltty.BrailleInputEvent.CMD_NAVIGATE_BY_READING_GRANULARITY_OR_ADJUST_READING_CONTROL_BACKWARD;
import static io.github.aaron_gh.sandfly.braille.brltty.BrailleInputEvent.CMD_NAVIGATE_BY_READING_GRANULARITY_OR_ADJUST_READING_CONTROL_FORWARD;
import static io.github.aaron_gh.sandfly.braille.brltty.BrailleInputEvent.CMD_NAV_BOTTOM;
import static io.github.aaron_gh.sandfly.braille.brltty.BrailleInputEvent.CMD_NAV_BOTTOM_OR_KEY_ACTIVATE;
import static io.github.aaron_gh.sandfly.braille.brltty.BrailleInputEvent.CMD_NAV_ITEM_NEXT;
import static io.github.aaron_gh.sandfly.braille.brltty.BrailleInputEvent.CMD_NAV_ITEM_PREVIOUS;
import static io.github.aaron_gh.sandfly.braille.brltty.BrailleInputEvent.CMD_NAV_LINE_NEXT;
import static io.github.aaron_gh.sandfly.braille.brltty.BrailleInputEvent.CMD_NAV_LINE_PREVIOUS;
import static io.github.aaron_gh.sandfly.braille.brltty.BrailleInputEvent.CMD_NAV_TOP;
import static io.github.aaron_gh.sandfly.braille.brltty.BrailleInputEvent.CMD_NAV_TOP_OR_KEY_ACTIVATE;
import static io.github.aaron_gh.sandfly.braille.brltty.BrailleInputEvent.CMD_NAV_WINDOW_NEXT;
import static io.github.aaron_gh.sandfly.braille.brltty.BrailleInputEvent.CMD_NAV_WINDOW_PREVIOUS;
import static io.github.aaron_gh.sandfly.braille.brltty.BrailleInputEvent.CMD_NEXT_READING_CONTROL;
import static io.github.aaron_gh.sandfly.braille.brltty.BrailleInputEvent.CMD_PREVIOUS_READING_CONTROL;
import static io.github.aaron_gh.sandfly.braille.brltty.BrailleInputEvent.CMD_RADIO_BUTTON_NEXT;
import static io.github.aaron_gh.sandfly.braille.brltty.BrailleInputEvent.CMD_RADIO_BUTTON_NEXT_IN_BROWSE;
import static io.github.aaron_gh.sandfly.braille.brltty.BrailleInputEvent.CMD_RADIO_BUTTON_PREVIOUS;
import static io.github.aaron_gh.sandfly.braille.brltty.BrailleInputEvent.CMD_ROUTE;
import static io.github.aaron_gh.sandfly.braille.brltty.BrailleInputEvent.CMD_SCROLL_BACKWARD;
import static io.github.aaron_gh.sandfly.braille.brltty.BrailleInputEvent.CMD_SCROLL_FORWARD;
import static io.github.aaron_gh.sandfly.braille.brltty.BrailleInputEvent.CMD_STOP_READING;
import static io.github.aaron_gh.sandfly.braille.brltty.BrailleInputEvent.CMD_SWITCH_TO_NEXT_INPUT_LANGUAGE;
import static io.github.aaron_gh.sandfly.braille.brltty.BrailleInputEvent.CMD_SWITCH_TO_NEXT_OUTPUT_LANGUAGE;
import static io.github.aaron_gh.sandfly.braille.brltty.BrailleInputEvent.CMD_TABLE_COL_NEXT;
import static io.github.aaron_gh.sandfly.braille.brltty.BrailleInputEvent.CMD_TABLE_COL_PREVIOUS;
import static io.github.aaron_gh.sandfly.braille.brltty.BrailleInputEvent.CMD_TABLE_NEXT;
import static io.github.aaron_gh.sandfly.braille.brltty.BrailleInputEvent.CMD_TABLE_NEXT_IN_BROWSE;
import static io.github.aaron_gh.sandfly.braille.brltty.BrailleInputEvent.CMD_TABLE_PREVIOUS;
import static io.github.aaron_gh.sandfly.braille.brltty.BrailleInputEvent.CMD_TABLE_ROW_NEXT;
import static io.github.aaron_gh.sandfly.braille.brltty.BrailleInputEvent.CMD_TABLE_ROW_PREVIOUS;
import static io.github.aaron_gh.sandfly.braille.brltty.BrailleInputEvent.CMD_SANDFLY_SETTINGS;
import static io.github.aaron_gh.sandfly.braille.brltty.BrailleInputEvent.CMD_TOGGLE_BROWSE_MODE;
import static io.github.aaron_gh.sandfly.braille.brltty.BrailleInputEvent.CMD_TOGGLE_VOICE_FEEDBACK;
import static io.github.aaron_gh.sandfly.braille.brltty.BrailleInputEvent.CMD_TURN_OFF_BRAILLE_DISPLAY;
import static io.github.aaron_gh.sandfly.braille.brltty.BrailleInputEvent.CMD_UNVISITED_LINK_NEXT;
import static io.github.aaron_gh.sandfly.braille.brltty.BrailleInputEvent.CMD_UNVISITED_LINK_NEXT_IN_BROWSE;
import static io.github.aaron_gh.sandfly.braille.brltty.BrailleInputEvent.CMD_UNVISITED_LINK_PREVIOUS;
import static io.github.aaron_gh.sandfly.braille.brltty.BrailleInputEvent.CMD_VISITED_LINK_NEXT;
import static io.github.aaron_gh.sandfly.braille.brltty.BrailleInputEvent.CMD_VISITED_LINK_NEXT_IN_BROWSE;
import static io.github.aaron_gh.sandfly.braille.brltty.BrailleInputEvent.CMD_VISITED_LINK_PREVIOUS;
import static io.github.aaron_gh.sandfly.braille.common.translate.EditBufferUtils.NO_CURSOR;

import android.annotation.SuppressLint;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import androidx.appcompat.app.AlertDialog;
import android.text.SpannableStringBuilder;
import android.text.TextUtils;
import androidx.annotation.Nullable;
import android.text.style.ClickableSpan;
import android.text.style.URLSpan;
import android.view.WindowManager;
import android.view.accessibility.AccessibilityEvent;
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat;
import io.github.aaron_gh.sandfly.braille.brailledisplay.BrailleDisplayImeUnavailableActivity;
import io.github.aaron_gh.sandfly.braille.brailledisplay.BrailleDisplayLog;
import io.github.aaron_gh.sandfly.braille.brailledisplay.FeatureFlagReader;
import io.github.aaron_gh.sandfly.braille.brailledisplay.R;
import io.github.aaron_gh.sandfly.braille.brailledisplay.analytics.BrailleDisplayAnalytics;
import io.github.aaron_gh.sandfly.braille.brailledisplay.controller.BdController.BehaviorDisplayer;
import io.github.aaron_gh.sandfly.braille.brailledisplay.controller.BdController.BehaviorFocus;
import io.github.aaron_gh.sandfly.braille.brailledisplay.controller.BdController.BehaviorIme;
import io.github.aaron_gh.sandfly.braille.brailledisplay.controller.BdController.BehaviorNodeText;
import io.github.aaron_gh.sandfly.braille.brailledisplay.controller.BdController.BehaviorScreenReader;
import io.github.aaron_gh.sandfly.braille.brailledisplay.controller.CellsContentConsumer.Reason;
import io.github.aaron_gh.sandfly.braille.brailledisplay.platform.PersistentStorage;
import io.github.aaron_gh.sandfly.braille.brailledisplay.settings.BrailleDisplaySettingsActivity;
import io.github.aaron_gh.sandfly.braille.brailledisplay.settings.KeyBindingsActivity;
import io.github.aaron_gh.sandfly.braille.brltty.BrailleInputEvent;
import io.github.aaron_gh.sandfly.braille.common.BrailleCommonSandFlySpeaker;
import io.github.aaron_gh.sandfly.braille.common.BrailleUserPreferences;
import io.github.aaron_gh.sandfly.braille.interfaces.BrailleReview;
import io.github.aaron_gh.sandfly.braille.common.FeedbackManager;
import io.github.aaron_gh.sandfly.braille.common.SandFlySpeaker.AnnounceType;
import io.github.aaron_gh.sandfly.braille.common.translate.BrailleLanguages.Code;
import io.github.aaron_gh.sandfly.braille.interfaces.ScreenReaderActionPerformer.ScreenReaderAction;
import io.github.aaron_gh.sandfly.utils.input.AccessibilityTextInput;
import io.github.aaron_gh.sandfly.utils.AccessibilityEventUtils;
import io.github.aaron_gh.sandfly.utils.AccessibilityNodeInfoRef;
import io.github.aaron_gh.sandfly.utils.AccessibilityNodeInfoUtils;
import io.github.aaron_gh.sandfly.utils.AccessibilityServiceCompatUtils.Constants;
import io.github.aaron_gh.sandfly.utils.PerformActionUtils;
import io.github.aaron_gh.sandfly.utils.Role;
import io.github.aaron_gh.sandfly.utils.material.MaterialComponentUtils;
import io.github.aaron_gh.sandfly.utils.traversal.TraversalStrategy;
import io.github.aaron_gh.sandfly.utils.traversal.TraversalStrategyUtils;
import com.google.errorprone.annotations.CanIgnoreReturnValue;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** An event consumer digests calls not handled by the hosted IME. */
class DefaultConsumer implements EventConsumer {
  private static final String TAG = "DefaultNavigationMode";
  private static final int LOG_LANGUAGE_CHANGE_DELAY_MS =
      10000; // After the lowest TTS speed announcement ends.
  private static final int INPUT = 1;
  private static final int OUTPUT = 2;
  private final Context context;
  private final CellsContentConsumer cellsContentConsumer;
  private final NodeBrailler nodeBrailler;
  private final FeedbackManager feedbackManager;
  private final BehaviorScreenReader behaviorScreenReaderAction;
  private final BehaviorFocus behaviorFocus;
  private final BehaviorDisplayer behaviorDisplayer;
  private final BehaviorIme behaviorIme;
  private final AccessibilityNodeInfoRef lastFocusedNode = new AccessibilityNodeInfoRef();

  /**
   * The SandFly focus while the display shows the cell its collection named, see {@link
   * CollectionCells}; cleared when SandFly focus moves.
   */
  private final AccessibilityNodeInfoRef focusOfCell = new AccessibilityNodeInfoRef();

  /** The cell shown for {@link #focusOfCell}: its node, or else the event's text. */
  private final AccessibilityNodeInfoRef cellNode = new AccessibilityNodeInfoRef();

  @Nullable private CharSequence cellText;

  /** How many levels above a cell its collection is looked for. */
  private static final int MAX_CELL_LEVELS = 3;

  /**
   * The braille focus while it is apart from SandFly focus, as Braille follows allows, or empty
   * while the display shows SandFly focus.
   */
  private final AccessibilityNodeInfoRef brailleFocus = new AccessibilityNodeInfoRef();
  private final Handler loggingHandler;
  private AlertDialog turnOffBdDialog;
  private AlertDialog browseModeDialog;

  public DefaultConsumer(
      Context context,
      CellsContentConsumer cellsContentConsumer,
      FeedbackManager feedbackManager,
      BehaviorNodeText behaviorNodeText,
      BehaviorFocus behaviorFocus,
      BehaviorScreenReader behaviorScreenReaderAction,
      BehaviorDisplayer behaviorDisplayer,
      BehaviorIme behaviorIme) {
    this.context = context;
    this.behaviorScreenReaderAction = behaviorScreenReaderAction;
    this.behaviorFocus = behaviorFocus;
    this.behaviorDisplayer = behaviorDisplayer;
    this.behaviorIme = behaviorIme;
    this.cellsContentConsumer = cellsContentConsumer;
    this.nodeBrailler = new NodeBrailler(context, behaviorNodeText);
    this.feedbackManager = feedbackManager;
    loggingHandler = new LoggingHandler(context);
  }

  private boolean itemPrevious() {
    if (followsNothing()) {
      return feedbackManager.emitOnFailure(
          moveBrailleFocusByItem(/* forward= */ false), FeedbackManager.Type.NAVIGATE_OUT_OF_BOUNDS);
    }
    return feedbackManager.emitOnFailure(
        behaviorScreenReaderAction.performAction(ScreenReaderAction.PREVIOUS_ITEM),
        FeedbackManager.Type.NAVIGATE_OUT_OF_BOUNDS);
  }

  private boolean itemNext() {
    if (followsNothing()) {
      return feedbackManager.emitOnFailure(
          moveBrailleFocusByItem(/* forward= */ true), FeedbackManager.Type.NAVIGATE_OUT_OF_BOUNDS);
    }
    return feedbackManager.emitOnFailure(
        behaviorScreenReaderAction.performAction(ScreenReaderAction.NEXT_ITEM),
        FeedbackManager.Type.NAVIGATE_OUT_OF_BOUNDS);
  }

  // The review cursor, while the display follows it.

  private final Handler reviewHandler = new Handler(Looper.getMainLooper());

  private final Runnable showReviewLine = this::showReviewLine;

  private boolean followsReview() {
    return BrailleUserPreferences.BRAILLE_FOLLOWS_REVIEW.equals(follows())
        && BrailleReview.source() != null;
  }

  /** Shows the review cursor's line, with the cursor on its character. */
  private void showReviewLine() {
    BrailleReview.Source source = BrailleReview.source();
    if (source == null || !followsReview()) {
      return;
    }
    BrailleReview.Line line = source.line();
    String text = line == null || line.text.isEmpty() ? " " : line.text;
    SpannableStringBuilder shown = new SpannableStringBuilder(text);
    int offset = line == null ? 0 : Math.max(0, Math.min(line.offset, text.length()));
    DisplaySpans.addSelection(shown, offset, offset);
    DisplaySpans.markReviewCursor(shown);
    cellsContentConsumer.setContent(
        new CellsContent(shown).setPanStrategy(CellsContent.PAN_CURSOR),
        Reason.NAVIGATE_TO_NEW_NODE);
  }

  /** Shows the review cursor's line after the review cursor has seen the same event. */
  private void showReviewLineSoon() {
    reviewHandler.removeCallbacks(showReviewLine);
    reviewHandler.post(showReviewLine);
  }

  /**
   * Runs a command on the review cursor while the display follows it. Returns false for commands
   * it doesn't take.
   */
  boolean handleReviewCommand(BrailleInputEvent event) {
    if (!followsReview()) {
      return false;
    }
    BrailleReview.Source source = BrailleReview.source();
    BrailleReview.Action action =
        switch (event.getCommand()) {
          case CMD_NAV_LINE_PREVIOUS, CMD_NAV_ITEM_PREVIOUS -> BrailleReview.Action.PREVIOUS_LINE;
          case CMD_NAV_LINE_NEXT, CMD_NAV_ITEM_NEXT -> BrailleReview.Action.NEXT_LINE;
          case CMD_NAV_WORD_PREVIOUS -> BrailleReview.Action.PREVIOUS_WORD;
          case CMD_NAV_WORD_NEXT -> BrailleReview.Action.NEXT_WORD;
          case CMD_NAV_CHARACTER_PREVIOUS -> BrailleReview.Action.PREVIOUS_CHARACTER;
          case CMD_NAV_CHARACTER_NEXT -> BrailleReview.Action.NEXT_CHARACTER;
          case CMD_NAV_TOP -> BrailleReview.Action.TOP;
          case CMD_NAV_BOTTOM -> BrailleReview.Action.BOTTOM;
          case CMD_KEY_ENTER, CMD_ACTIVATE_CURRENT -> BrailleReview.Action.CLICK;
          case CMD_LONG_PRESS_CURRENT -> BrailleReview.Action.LONG_CLICK;
          default -> null;
        };
    if (action != null) {
      source.perform(action);
      return true;
    }
    if (event.getCommand() == CMD_ROUTE) {
      int index = cellsContentConsumer.getTextIndexInWhole(event.getArgument());
      if (index != NO_CURSOR && index >= 0) {
        source.moveToOffset(index);
      }
      return true;
    }
    return false;
  }

  // The braille focus.

  private String follows() {
    return BrailleUserPreferences.readBrailleFollows(context);
  }

  private boolean followsNothing() {
    return BrailleUserPreferences.BRAILLE_FOLLOWS_NOTHING.equals(follows());
  }

  /**
   * The braille focus while it is apart from SandFly focus and still on the screen, or null while
   * the display shows SandFly focus.
   */
  @Nullable
  AccessibilityNodeInfoCompat brailleFocusNode() {
    if (BrailleUserPreferences.BRAILLE_FOLLOWS_FOCUS.equals(follows())) {
      brailleFocus.clear();
      return null;
    }
    AccessibilityNodeInfoCompat node = brailleFocus.get();
    if (node == null) {
      return null;
    }
    if (!node.refresh() || !node.isVisibleToUser()) {
      brailleFocus.clear();
      return null;
    }
    return node;
  }

  /**
   * Moves to an item that the display shows, such as on a row of a multi-line display: the braille
   * focus while it is apart from SandFly focus, otherwise SandFly focus.
   */
  boolean focusItem(AccessibilityNodeInfoCompat node) {
    if (followsNothing() || brailleFocusNode() != null) {
      return showBrailleFocus(node);
    }
    return behaviorScreenReaderAction.performAction(ScreenReaderAction.ACCESSIBILITY_FOCUS, node);
  }

  /** Moves to the next or previous item, as panning past an item's end or start does. */
  boolean moveItem(boolean forward) {
    BrailleReview.Source source = BrailleReview.source();
    if (followsReview() && source != null) {
      source.perform(forward ? BrailleReview.Action.NEXT_LINE : BrailleReview.Action.PREVIOUS_LINE);
      return true;
    }
    if (followsNothing()) {
      return moveBrailleFocusByItem(forward);
    }
    return behaviorScreenReaderAction.performAction(
        forward ? ScreenReaderAction.NEXT_ITEM : ScreenReaderAction.PREVIOUS_ITEM);
  }

  /** Shows {@code node} as the braille focus, apart from SandFly focus, and speaks it. */
  private boolean showBrailleFocus(AccessibilityNodeInfoCompat node) {
    brailleFocus.reset(node);
    CellsContent content = brailleFocusContent(node);
    cellsContentConsumer.setContent(content, Reason.NAVIGATE_TO_NEW_NODE);
    lastFocusedNode.reset(node);
    CharSequence spoken = AccessibilityNodeInfoUtils.getNodeText(node);
    if (TextUtils.isEmpty(spoken)) {
      spoken = content.getText();
    }
    if (!TextUtils.isEmpty(spoken)) {
      BrailleCommonSandFlySpeaker.getInstance().speak(spoken.toString(), AnnounceType.INTERRUPT);
    }
    return true;
  }

  /**
   * The braille of the braille focus, from the node alone: events of other items, such as content
   * changes elsewhere, don't change it. A container without text shows as a group of its items.
   */
  private CellsContent brailleFocusContent(AccessibilityNodeInfoCompat node) {
    CellsContent content = nodeBrailler.brailleNodeAndEvent(node, /* event= */ null);
    if (TextUtils.isEmpty(content.getText())) {
      content =
          new CellsContent(
              context
                  .getResources()
                  .getQuantityString(
                      R.plurals.bd_object_group, node.getChildCount(), node.getChildCount()));
    }
    content.setFollowingItems(followingItems(node));
    return content;
  }

  /** Moves the braille focus to the next or previous item on the screen. */
  private boolean moveBrailleFocusByItem(boolean forward) {
    AccessibilityNodeInfoCompat current = getFocusedNode(/* fallbackOnRoot= */ false);
    AccessibilityNodeInfoCompat root =
        current == null ? null : AccessibilityNodeInfoUtils.getRoot(current);
    if (root == null) {
      return false;
    }
    int direction =
        forward ? TraversalStrategy.SEARCH_FOCUS_FORWARD : TraversalStrategy.SEARCH_FOCUS_BACKWARD;
    TraversalStrategy traversal =
        TraversalStrategyUtils.getTraversalStrategy(
            root, behaviorFocus.createFocusFinder(), direction);
    AccessibilityNodeInfoCompat next = PageItems.step(traversal, current, direction);
    return next != null && showBrailleFocus(next);
  }

  /**
   * Moves by object navigation, through the items as the app arranges them: the braille focus
   * while it is apart from SandFly focus, otherwise SandFly focus.
   */
  private boolean moveByObject(int command) {
    AccessibilityNodeInfoCompat current = getFocusedNode(/* fallbackOnRoot= */ true);
    if (current == null) {
      return false;
    }
    AccessibilityNodeInfoRef ref = AccessibilityNodeInfoRef.obtain(current);
    boolean moved =
        switch (command) {
          case CMD_OBJECT_PARENT -> ref.parent();
          case CMD_OBJECT_NEXT -> ref.nextSibling();
          case CMD_OBJECT_PREVIOUS -> ref.previousSibling();
          default -> moveToFirstChild(ref);
        };
    AccessibilityNodeInfoCompat target = ref.get();
    if (!moved || target == null) {
      return false;
    }
    if (BrailleUserPreferences.BRAILLE_FOLLOWS_FOCUS.equals(follows())) {
      return behaviorScreenReaderAction.performAction(
          ScreenReaderAction.ACCESSIBILITY_FOCUS, target);
    }
    return showBrailleFocus(target);
  }

  private static boolean moveToFirstChild(AccessibilityNodeInfoRef ref) {
    AccessibilityNodeInfoCompat node = ref.get();
    if (node == null) {
      return false;
    }
    for (int i = 0; i < node.getChildCount(); i++) {
      AccessibilityNodeInfoCompat child = node.getChild(i);
      if (child != null && AccessibilityNodeInfoUtils.isVisible(child)) {
        ref.reset(child);
        return true;
      }
    }
    return false;
  }

  @CanIgnoreReturnValue
  @Override
  public boolean onMappedInputEvent(BrailleInputEvent event) {
    BrailleDisplayLog.v(TAG, "onMappedInputEvent: " + event.getCommand());
    // Switch to the braille display keyboard when typing on the braille display and braille
    // keyboard is not default anytime.
    // From Android 13, typing goes into the field through SandFly's own input connection.
    if (isTriggerImeSwitchCommands(event) && !AccessibilityTextInput.isSupported()) {
      trySwitchIme();
    }
    boolean success = false;
    if (FeatureFlagReader.useBrowseMode(context) || !isBrowseModeCommand(event.getCommand())) {
      switch (event.getCommand()) {
        case CMD_BRAILLE_KEY ->
            success = behaviorFocus.handleBrailleKeyWithoutKeyboardOpen(event.getArgument());
        case CMD_NAV_ITEM_PREVIOUS -> success = itemPrevious();
        case CMD_NAV_ITEM_NEXT -> success = itemNext();
        case CMD_OBJECT_PARENT, CMD_OBJECT_NEXT, CMD_OBJECT_PREVIOUS, CMD_OBJECT_FIRST_CHILD ->
            success =
                feedbackManager.emitOnFailure(
                    moveByObject(event.getCommand()), FeedbackManager.Type.NAVIGATE_OUT_OF_BOUNDS);
        case CMD_FOCUS_TO_BRAILLE_FOCUS -> {
          AccessibilityNodeInfoCompat node = brailleFocusNode();
          success =
              node != null
                  && behaviorScreenReaderAction.performAction(
                      ScreenReaderAction.ACCESSIBILITY_FOCUS, node);
        }
        case CMD_BRAILLE_FOCUS_TO_FOCUS -> {
          brailleFocus.clear();
          AccessibilityNodeInfoCompat focused =
              behaviorFocus.getAccessibilityFocusNode(/* fallbackOnRoot= */ false);
          if (focused != null && !BrailleUserPreferences.BRAILLE_FOLLOWS_FOCUS.equals(follows())) {
            brailleFocus.reset(focused);
          }
          success = brailleFocusedNodeAndEvent(Reason.NAVIGATE_TO_NEW_NODE, /* event= */ null);
        }
        case CMD_NAV_LINE_PREVIOUS ->
            success =
                behaviorScreenReaderAction.performAction(ScreenReaderAction.FOCUS_PREVIOUS_LINE);
        case CMD_NAV_LINE_NEXT ->
            success = behaviorScreenReaderAction.performAction(ScreenReaderAction.FOCUS_NEXT_LINE);
        case CMD_TABLE_ROW_NEXT ->
            success = behaviorScreenReaderAction.performAction(ScreenReaderAction.TABLE_NEXT_ROW);
        case CMD_TABLE_ROW_PREVIOUS ->
            success =
                behaviorScreenReaderAction.performAction(ScreenReaderAction.TABLE_PREVIOUS_ROW);
        case CMD_TABLE_COL_NEXT ->
            success = behaviorScreenReaderAction.performAction(ScreenReaderAction.TABLE_NEXT_COL);
        case CMD_TABLE_COL_PREVIOUS ->
            success =
                behaviorScreenReaderAction.performAction(ScreenReaderAction.TABLE_PREVIOUS_COL);
        case CMD_NAV_TOP_OR_KEY_ACTIVATE,
            CMD_NAV_BOTTOM_OR_KEY_ACTIVATE,
            CMD_KEY_ENTER,
            CMD_ACTIVATE_CURRENT -> {
          AccessibilityNodeInfoCompat node = brailleFocusNode();
          success =
              node != null
                  ? behaviorScreenReaderAction.performAction(ScreenReaderAction.CLICK_NODE, node)
                  : behaviorScreenReaderAction.performAction(ScreenReaderAction.CLICK_CURRENT);
        }
        case CMD_ROUTE -> {
          Optional<ClickableSpan[]> clickableSpans =
              cellsContentConsumer.getClickableSpans(event.getArgument());
          if (clickableSpans.isPresent() && clickableSpans.get().length > 0) {
            success = activateClickableSpan(context, clickableSpans.get()[0]);
          }
          if (!success) {
            AccessibilityNodeInfoCompat node =
                cellsContentConsumer.getAccessibilityNode(event.getArgument());
            success = behaviorScreenReaderAction.performAction(ScreenReaderAction.CLICK_NODE, node);
            int index = cellsContentConsumer.getTextIndexInWhole(event.getArgument());
            if (AccessibilityNodeInfoUtils.isTextSelectable(node) && index != NO_CURSOR) {
              // TODO: handle selectable text too.
              final Bundle args = new Bundle();
              args.putInt(AccessibilityNodeInfoCompat.ACTION_ARGUMENT_SELECTION_START_INT, index);
              args.putInt(AccessibilityNodeInfoCompat.ACTION_ARGUMENT_SELECTION_END_INT, index);
              success =
                  PerformActionUtils.performAction(
                      node,
                      AccessibilityNodeInfoCompat.ACTION_SET_SELECTION,
                      args,
                      /* eventId= */ null);
            }
          }
        }
        case CMD_NEXT_READING_CONTROL ->
            success =
                behaviorScreenReaderAction.performAction(ScreenReaderAction.NEXT_READING_CONTROL);
        case CMD_PREVIOUS_READING_CONTROL ->
            success =
                behaviorScreenReaderAction.performAction(
                    ScreenReaderAction.PREVIOUS_READING_CONTROL);
        case CMD_NAVIGATE_BY_READING_GRANULARITY_OR_ADJUST_READING_CONTROL_FORWARD ->
            success =
                behaviorScreenReaderAction.performAction(
                    ScreenReaderAction
                        .NAVIGATE_BY_READING_GRANULARITY_OR_ADJUST_READING_CONTROL_FORWARD);
        case CMD_NAVIGATE_BY_READING_GRANULARITY_OR_ADJUST_READING_CONTROL_BACKWARD ->
            success =
                behaviorScreenReaderAction.performAction(
                    ScreenReaderAction
                        .NAVIGATE_BY_READING_GRANULARITY_OR_ADJUST_READING_CONTROL_BACKWARD);
        case CMD_SCROLL_FORWARD ->
            success = behaviorScreenReaderAction.performAction(ScreenReaderAction.SCROLL_FORWARD);
        case CMD_SCROLL_BACKWARD ->
            success = behaviorScreenReaderAction.performAction(ScreenReaderAction.SCROLL_BACKWARD);
        case CMD_NAV_TOP ->
            success = behaviorScreenReaderAction.performAction(ScreenReaderAction.NAVIGATE_TO_TOP);
        case CMD_NAV_BOTTOM ->
            success =
                behaviorScreenReaderAction.performAction(ScreenReaderAction.NAVIGATE_TO_BOTTOM);
        case CMD_NAV_WINDOW_NEXT ->
            success = behaviorScreenReaderAction.performAction(ScreenReaderAction.NEXT_WINDOW);
        case CMD_NAV_WINDOW_PREVIOUS ->
            success = behaviorScreenReaderAction.performAction(ScreenReaderAction.PREVIOUS_WINDOW);
        case CMD_SWITCH_TO_NEXT_OUTPUT_LANGUAGE -> {
          if (BrailleUserPreferences.readAvailablePreferredOutputCodes(context).size() > 1) {
            Code nextCode = BrailleUserPreferences.getNextOutputCode(context);
            String userFacingName = nextCode.getUserFacingName(context);
            BrailleUserPreferences.writeCurrentActiveOutputCode(context, nextCode);
            displayTimedMessage(userFacingName);
            // Delay logging because user might go through a long list of languages before reaching
            // his desired language.
            loggingHandler.removeMessages(OUTPUT);
            loggingHandler.sendMessageDelayed(
                loggingHandler.obtainMessage(OUTPUT), LOG_LANGUAGE_CHANGE_DELAY_MS);
            BrailleUserPreferences.writeSwitchContactedCount(context);
            BrailleCommonSandFlySpeaker.getInstance()
                .speak(
                    getSwitchLanguageAnnounceText(
                        context.getString(
                            R.string.bd_switch_reading_language_announcement, userFacingName)),
                    AnnounceType.INTERRUPT);
            success = true;
          }
        }
        case CMD_SWITCH_TO_NEXT_INPUT_LANGUAGE -> {
          if (BrailleUserPreferences.readAvailablePreferredCodes(context).size() > 1) {
            Code nextCode = BrailleUserPreferences.getNextInputCode(context);
            String userFacingName = nextCode.getUserFacingName(context);
            BrailleUserPreferences.writeCurrentActiveInputCode(context, nextCode);
            displayTimedMessage(userFacingName);
            // Delay logging because user might go through a long list of languages before reaching
            // his desired language.
            loggingHandler.removeMessages(INPUT);
            loggingHandler.sendMessageDelayed(
                loggingHandler.obtainMessage(INPUT), LOG_LANGUAGE_CHANGE_DELAY_MS);
            BrailleUserPreferences.writeSwitchContactedCount(context);
            BrailleCommonSandFlySpeaker.getInstance()
                .speak(
                    getSwitchLanguageAnnounceText(
                        context.getString(
                            R.string.bd_switch_typing_language_announcement, userFacingName)),
                    AnnounceType.INTERRUPT);
            success = true;
          }
        }
        case CMD_HELP -> success = startHelpActivity();
        case CMD_BRAILLE_DISPLAY_SETTINGS -> success = startBrailleDisplayActivity();
        case CMD_TURN_OFF_BRAILLE_DISPLAY -> {
          showTurnOffBdDialog();
          success = true;
        }
        case CMD_TOGGLE_VOICE_FEEDBACK -> {
          success =
              behaviorScreenReaderAction.performAction(ScreenReaderAction.TOGGLE_VOICE_FEEDBACK);
          displayTimedMessage(
              context.getString(
                  behaviorScreenReaderAction.getVoiceFeedbackEnabled()
                      ? R.string.bd_voice_feedback_unmute
                      : R.string.bd_voice_feedback_mute));
        }
        case CMD_SANDFLY_SETTINGS -> success = startSandFlySettingsActivity();
        case CMD_STOP_READING ->
            success = behaviorScreenReaderAction.performAction(ScreenReaderAction.STOP_READING);
        case CMD_TOGGLE_BROWSE_MODE -> {
          success = behaviorScreenReaderAction.performAction(ScreenReaderAction.WEB_BROWSE_MODE);
          if (success) {
            String message =
                context.getString(
                    isBrowseMode() ? R.string.bd_browse_mode_on : R.string.bd_browse_mode_off);
            displayTimedMessage(message);
          } else if (behaviorFocus.isBrowseModeFlagEnabled()) {
            showEnhancedKeymapDialog();
          }
        }
        case CMD_ARIA_LANDMARK_NEXT ->
            success =
                behaviorScreenReaderAction.performAction(ScreenReaderAction.WEB_NEXT_LANDMARK);
        case CMD_ARIA_LANDMARK_NEXT_IN_BROWSE -> {
          if (isBrowseMode()) {
            success =
                behaviorScreenReaderAction.performAction(ScreenReaderAction.WEB_NEXT_LANDMARK);
          }
        }
        case CMD_ARIA_LANDMARK_PREVIOUS ->
            success =
                behaviorScreenReaderAction.performAction(ScreenReaderAction.WEB_PREVIOUS_LANDMARK);
        case CMD_GRAPHIC_NEXT ->
            success = behaviorScreenReaderAction.performAction(ScreenReaderAction.WEB_NEXT_GRAPHIC);
        case CMD_GRAPHIC_NEXT_IN_BROWSE -> {
          if (isBrowseMode()) {
            success = behaviorScreenReaderAction.performAction(ScreenReaderAction.WEB_NEXT_GRAPHIC);
          }
        }
        case CMD_GRAPHIC_PREVIOUS ->
            success =
                behaviorScreenReaderAction.performAction(ScreenReaderAction.WEB_PREVIOUS_GRAPHIC);
        case CMD_LIST_NEXT ->
            success = behaviorScreenReaderAction.performAction(ScreenReaderAction.WEB_NEXT_LIST);
        case CMD_LIST_NEXT_IN_BROWSE -> {
          if (isBrowseMode()) {
            success = behaviorScreenReaderAction.performAction(ScreenReaderAction.WEB_NEXT_LIST);
          }
        }
        case CMD_LIST_PREVIOUS ->
            success =
                behaviorScreenReaderAction.performAction(ScreenReaderAction.WEB_PREVIOUS_LIST);
        case CMD_LIST_ITEM_NEXT ->
            success =
                behaviorScreenReaderAction.performAction(ScreenReaderAction.WEB_NEXT_LIST_ITEM);
        case CMD_LIST_ITEM_NEXT_IN_BROWSE -> {
          if (isBrowseMode()) {
            success =
                behaviorScreenReaderAction.performAction(ScreenReaderAction.WEB_NEXT_LIST_ITEM);
          }
        }
        case CMD_LIST_ITEM_PREVIOUS ->
            success =
                behaviorScreenReaderAction.performAction(ScreenReaderAction.WEB_PREVIOUS_LIST_ITEM);
        case CMD_TABLE_NEXT ->
            success = behaviorScreenReaderAction.performAction(ScreenReaderAction.WEB_NEXT_TABLE);
        case CMD_TABLE_NEXT_IN_BROWSE -> {
          if (isBrowseMode()) {
            success = behaviorScreenReaderAction.performAction(ScreenReaderAction.WEB_NEXT_TABLE);
          }
        }
        case CMD_TABLE_PREVIOUS ->
            success =
                behaviorScreenReaderAction.performAction(ScreenReaderAction.WEB_PREVIOUS_TABLE);
        case CMD_HEADING_NEXT ->
            success = behaviorScreenReaderAction.performAction(ScreenReaderAction.NEXT_HEADING);
        case CMD_HEADING_NEXT_IN_BROWSE -> {
          if (isBrowseMode()) {
            success = behaviorScreenReaderAction.performAction(ScreenReaderAction.NEXT_HEADING);
          }
        }
        case CMD_HEADING_PREVIOUS ->
            success = behaviorScreenReaderAction.performAction(ScreenReaderAction.PREVIOUS_HEADING);
        case CMD_HEADING_1_NEXT ->
            success =
                behaviorScreenReaderAction.performAction(ScreenReaderAction.WEB_NEXT_HEADING_1);
        case CMD_HEADING_1_NEXT_IN_BROWSE -> {
          if (isBrowseMode()) {
            success =
                behaviorScreenReaderAction.performAction(ScreenReaderAction.WEB_NEXT_HEADING_1);
          }
        }
        case CMD_HEADING_1_PREVIOUS ->
            success =
                behaviorScreenReaderAction.performAction(ScreenReaderAction.WEB_PREVIOUS_HEADING_1);
        case CMD_HEADING_2_NEXT ->
            success =
                behaviorScreenReaderAction.performAction(ScreenReaderAction.WEB_NEXT_HEADING_2);
        case CMD_HEADING_2_NEXT_IN_BROWSE -> {
          if (isBrowseMode()) {
            success =
                behaviorScreenReaderAction.performAction(ScreenReaderAction.WEB_NEXT_HEADING_2);
          }
        }
        case CMD_HEADING_2_PREVIOUS ->
            success =
                behaviorScreenReaderAction.performAction(ScreenReaderAction.WEB_PREVIOUS_HEADING_2);
        case CMD_HEADING_3_NEXT ->
            success =
                behaviorScreenReaderAction.performAction(ScreenReaderAction.WEB_NEXT_HEADING_3);
        case CMD_HEADING_3_NEXT_IN_BROWSE -> {
          if (isBrowseMode()) {
            success =
                behaviorScreenReaderAction.performAction(ScreenReaderAction.WEB_NEXT_HEADING_3);
          }
        }
        case CMD_HEADING_3_PREVIOUS ->
            success =
                behaviorScreenReaderAction.performAction(ScreenReaderAction.WEB_PREVIOUS_HEADING_3);
        case CMD_HEADING_4_NEXT ->
            success =
                behaviorScreenReaderAction.performAction(ScreenReaderAction.WEB_NEXT_HEADING_4);
        case CMD_HEADING_4_NEXT_IN_BROWSE -> {
          if (isBrowseMode()) {
            success =
                behaviorScreenReaderAction.performAction(ScreenReaderAction.WEB_NEXT_HEADING_4);
          }
        }
        case CMD_HEADING_4_PREVIOUS ->
            success =
                behaviorScreenReaderAction.performAction(ScreenReaderAction.WEB_PREVIOUS_HEADING_4);
        case CMD_HEADING_5_NEXT ->
            success =
                behaviorScreenReaderAction.performAction(ScreenReaderAction.WEB_NEXT_HEADING_5);
        case CMD_HEADING_5_NEXT_IN_BROWSE -> {
          if (isBrowseMode()) {
            success =
                behaviorScreenReaderAction.performAction(ScreenReaderAction.WEB_NEXT_HEADING_5);
          }
        }
        case CMD_HEADING_5_PREVIOUS ->
            success =
                behaviorScreenReaderAction.performAction(ScreenReaderAction.WEB_PREVIOUS_HEADING_5);
        case CMD_HEADING_6_NEXT ->
            success =
                behaviorScreenReaderAction.performAction(ScreenReaderAction.WEB_NEXT_HEADING_6);
        case CMD_HEADING_6_NEXT_IN_BROWSE -> {
          if (isBrowseMode()) {
            success =
                behaviorScreenReaderAction.performAction(ScreenReaderAction.WEB_NEXT_HEADING_6);
          }
        }
        case CMD_HEADING_6_PREVIOUS ->
            success =
                behaviorScreenReaderAction.performAction(ScreenReaderAction.WEB_PREVIOUS_HEADING_6);
        case CMD_CONTROL_NEXT ->
            success = behaviorScreenReaderAction.performAction(ScreenReaderAction.NEXT_CONTROL);
        case CMD_CONTROL_NEXT_IN_BROWSE -> {
          if (isBrowseMode()) {
            success = behaviorScreenReaderAction.performAction(ScreenReaderAction.NEXT_CONTROL);
          }
        }
        case CMD_CONTROL_PREVIOUS ->
            success = behaviorScreenReaderAction.performAction(ScreenReaderAction.PREVIOUS_CONTROL);
        case CMD_BUTTON_NEXT ->
            success = behaviorScreenReaderAction.performAction(ScreenReaderAction.WEB_NEXT_BUTTON);
        case CMD_BUTTON_NEXT_IN_BROWSE -> {
          if (isBrowseMode()) {
            success = behaviorScreenReaderAction.performAction(ScreenReaderAction.WEB_NEXT_BUTTON);
          }
        }
        case CMD_BUTTON_PREVIOUS ->
            success =
                behaviorScreenReaderAction.performAction(ScreenReaderAction.WEB_PREVIOUS_BUTTON);
        case CMD_CHECKBOX_NEXT ->
            success =
                behaviorScreenReaderAction.performAction(ScreenReaderAction.WEB_NEXT_CHECKBOX);
        case CMD_CHECKBOX_NEXT_IN_BROWSE -> {
          if (isBrowseMode()) {
            success =
                behaviorScreenReaderAction.performAction(ScreenReaderAction.WEB_NEXT_CHECKBOX);
          }
        }
        case CMD_CHECKBOX_PREVIOUS ->
            success =
                behaviorScreenReaderAction.performAction(ScreenReaderAction.WEB_PREVIOUS_CHECKBOX);
        case CMD_RADIO_BUTTON_NEXT ->
            success =
                behaviorScreenReaderAction.performAction(ScreenReaderAction.WEB_NEXT_RADIO_BUTTON);
        case CMD_RADIO_BUTTON_NEXT_IN_BROWSE -> {
          if (isBrowseMode()) {
            success =
                behaviorScreenReaderAction.performAction(ScreenReaderAction.WEB_NEXT_RADIO_BUTTON);
          }
        }
        case CMD_RADIO_BUTTON_PREVIOUS ->
            success =
                behaviorScreenReaderAction.performAction(
                    ScreenReaderAction.WEB_PREVIOUS_RADIO_BUTTON);
        case CMD_COMBO_BOX_NEXT ->
            success =
                behaviorScreenReaderAction.performAction(ScreenReaderAction.WEB_NEXT_COMBOBOX);
        case CMD_COMBO_BOX_NEXT_IN_BROWSE -> {
          if (isBrowseMode()) {
            success =
                behaviorScreenReaderAction.performAction(ScreenReaderAction.WEB_NEXT_COMBOBOX);
          }
        }
        case CMD_COMBO_BOX_PREVIOUS ->
            success =
                behaviorScreenReaderAction.performAction(ScreenReaderAction.WEB_PREVIOUS_COMBOBOX);
        case CMD_EDIT_FIELD_NEXT ->
            success =
                behaviorScreenReaderAction.performAction(ScreenReaderAction.WEB_NEXT_EDITFIELD);
        case CMD_EDIT_FIELD_NEXT_IN_BROWSE -> {
          if (isBrowseMode()) {
            success =
                behaviorScreenReaderAction.performAction(ScreenReaderAction.WEB_NEXT_EDITFIELD);
          }
        }
        case CMD_EDIT_FIELD_PREVIOUS ->
            success =
                behaviorScreenReaderAction.performAction(ScreenReaderAction.WEB_PREVIOUS_EDITFIELD);
        case CMD_LINK_NEXT ->
            success = behaviorScreenReaderAction.performAction(ScreenReaderAction.NEXT_LINK);
        case CMD_LINK_NEXT_IN_BROWSE -> {
          if (isBrowseMode()) {
            success = behaviorScreenReaderAction.performAction(ScreenReaderAction.NEXT_LINK);
          }
        }
        case CMD_LINK_PREVIOUS ->
            success = behaviorScreenReaderAction.performAction(ScreenReaderAction.PREVIOUS_LINK);
        case CMD_VISITED_LINK_NEXT ->
            success =
                behaviorScreenReaderAction.performAction(ScreenReaderAction.WEB_NEXT_VISITED_LINK);
        case CMD_VISITED_LINK_NEXT_IN_BROWSE -> {
          if (isBrowseMode()) {
            success =
                behaviorScreenReaderAction.performAction(ScreenReaderAction.WEB_NEXT_VISITED_LINK);
          }
        }
        case CMD_VISITED_LINK_PREVIOUS ->
            success =
                behaviorScreenReaderAction.performAction(
                    ScreenReaderAction.WEB_PREVIOUS_VISITED_LINK);
        case CMD_UNVISITED_LINK_NEXT ->
            success =
                behaviorScreenReaderAction.performAction(
                    ScreenReaderAction.WEB_NEXT_UNVISITED_LINK);
        case CMD_UNVISITED_LINK_NEXT_IN_BROWSE -> {
          if (isBrowseMode()) {
            success =
                behaviorScreenReaderAction.performAction(
                    ScreenReaderAction.WEB_NEXT_UNVISITED_LINK);
          }
        }
        case CMD_UNVISITED_LINK_PREVIOUS ->
            success =
                behaviorScreenReaderAction.performAction(
                    ScreenReaderAction.WEB_PREVIOUS_UNVISITED_LINK);
        default -> {
          return false;
        }
      }
    }
    if (!success) {
      feedbackManager.emitFeedback(FeedbackManager.Type.COMMAND_FAILED);
    }
    // Always return true because we own these actions.
    return true;
  }

  @Override
  public void onActivate() {
    BrailleReview.setListener(this::showReviewLineSoon);
    if (followsReview()) {
      showReviewLine();
      return;
    }
    lastFocusedNode.clear();
    // Braille the focused node, or if that fails, braille
    // the first focusable node.
    if (!brailleFocusedNodeAndEvent(Reason.START_UP, /* event= */ null)) {
      brailleFirstFocusableNode(Reason.START_UP, /* event= */ null);
    }
  }

  /**
   * Activates without forgetting the last focused node, so the pan position stays when that node
   * is still focused. Used after a consumer that only showed timed content.
   */
  public void onActivateKeepingPosition() {
    if (!brailleFocusedNodeAndEvent(Reason.WINDOW_CHANGED, /* event= */ null)) {
      brailleFirstFocusableNode(Reason.WINDOW_CHANGED, /* event= */ null);
    }
  }

  @Override
  public void onDeactivate() {
    BrailleReview.setListener(null);
    reviewHandler.removeCallbacks(showReviewLine);
    if (turnOffBdDialog != null) {
      turnOffBdDialog.dismiss();
    }
    if (browseModeDialog != null) {
      browseModeDialog.dismiss();
    }
  }

  @Override
  @SuppressLint("SwitchIntDef") // pre-existing logic
  public void onAccessibilityEvent(AccessibilityEvent event) {
    BrailleDisplayLog.v(TAG, "onAccessibilityEvent");
    if (followsReview()) {
      // The review cursor starts again at SandFly focus when it moves, and reads a new window.
      switch (event.getEventType()) {
        case AccessibilityEvent.TYPE_VIEW_ACCESSIBILITY_FOCUSED,
            AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED,
            AccessibilityEvent.TYPE_WINDOWS_CHANGED ->
            showReviewLineSoon();
        default -> {}
      }
      return;
    }
    switch (event.getEventType()) {
      case AccessibilityEvent.TYPE_VIEW_ACCESSIBILITY_FOCUSED -> {
        clearCell();
        String follows = follows();
        if (BrailleUserPreferences.BRAILLE_FOLLOWS_NOTHING.equals(follows)) {
          if (brailleFocusNode() != null) {
            // The braille focus moves only by braille commands.
            return;
          }
          // The braille focus starts where SandFly focus is.
          AccessibilityNodeInfoCompat focused =
              behaviorFocus.getAccessibilityFocusNode(/* fallbackOnRoot= */ false);
          if (focused != null) {
            brailleFocus.reset(focused);
          }
        } else {
          // Object navigation starts again from SandFly focus when it moves.
          brailleFocus.clear();
        }
        brailleFocusedNodeAndEvent(Reason.NAVIGATE_TO_NEW_NODE, event);
      }
      case AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED -> {
        // Update content state changes that only related to the focused node.
        brailleFocusedEventTimedMessage(event);
        // Update content changes that only related to the focused node.
        brailleFocusedNodeAndEvent(Reason.WINDOW_CHANGED, event);
      }
      case AccessibilityEvent.TYPE_WINDOWS_CHANGED,
          AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED -> {
        if (!brailleFocusedNodeAndEvent(Reason.WINDOW_CHANGED, event)) {
          // Since focus is typically not set in a newly opened
          // window, so braille the window as-if the first focusable
          // node had focus.  We don't update the focus because that
          // will make other services (e.g. talkback) reflect this
          // change, which is not desired.
          brailleFirstFocusableNode(Reason.WINDOW_CHANGED, event);
        }
      }
      default -> {}
    }
  }

  private boolean isBrowseModeCommand(int command) {
    return switch (command) {
      case CMD_TOGGLE_BROWSE_MODE,
          CMD_ARIA_LANDMARK_NEXT,
          CMD_ARIA_LANDMARK_NEXT_IN_BROWSE,
          CMD_ARIA_LANDMARK_PREVIOUS,
          CMD_BUTTON_NEXT,
          CMD_BUTTON_NEXT_IN_BROWSE,
          CMD_BUTTON_PREVIOUS,
          CMD_CHECKBOX_NEXT,
          CMD_CHECKBOX_NEXT_IN_BROWSE,
          CMD_CHECKBOX_PREVIOUS,
          CMD_COMBO_BOX_NEXT,
          CMD_COMBO_BOX_NEXT_IN_BROWSE,
          CMD_COMBO_BOX_PREVIOUS,
          CMD_CONTROL_NEXT,
          CMD_CONTROL_NEXT_IN_BROWSE,
          CMD_CONTROL_PREVIOUS,
          CMD_EDIT_FIELD_NEXT,
          CMD_EDIT_FIELD_NEXT_IN_BROWSE,
          CMD_EDIT_FIELD_PREVIOUS,
          CMD_GRAPHIC_NEXT,
          CMD_GRAPHIC_NEXT_IN_BROWSE,
          CMD_GRAPHIC_PREVIOUS,
          CMD_HEADING_1_NEXT,
          CMD_HEADING_1_NEXT_IN_BROWSE,
          CMD_HEADING_1_PREVIOUS,
          CMD_HEADING_2_NEXT,
          CMD_HEADING_2_NEXT_IN_BROWSE,
          CMD_HEADING_2_PREVIOUS,
          CMD_HEADING_3_NEXT,
          CMD_HEADING_3_NEXT_IN_BROWSE,
          CMD_HEADING_3_PREVIOUS,
          CMD_HEADING_4_NEXT,
          CMD_HEADING_4_NEXT_IN_BROWSE,
          CMD_HEADING_4_PREVIOUS,
          CMD_HEADING_5_NEXT,
          CMD_HEADING_5_NEXT_IN_BROWSE,
          CMD_HEADING_5_PREVIOUS,
          CMD_HEADING_6_NEXT,
          CMD_HEADING_6_NEXT_IN_BROWSE,
          CMD_HEADING_6_PREVIOUS,
          CMD_HEADING_NEXT_IN_BROWSE,
          CMD_LINK_NEXT_IN_BROWSE,
          CMD_LIST_NEXT,
          CMD_LIST_NEXT_IN_BROWSE,
          CMD_LIST_PREVIOUS,
          CMD_LIST_ITEM_NEXT,
          CMD_LIST_ITEM_NEXT_IN_BROWSE,
          CMD_LIST_ITEM_PREVIOUS,
          CMD_RADIO_BUTTON_NEXT,
          CMD_RADIO_BUTTON_NEXT_IN_BROWSE,
          CMD_RADIO_BUTTON_PREVIOUS,
          CMD_TABLE_COL_NEXT,
          CMD_TABLE_COL_PREVIOUS,
          CMD_TABLE_NEXT,
          CMD_TABLE_NEXT_IN_BROWSE,
          CMD_TABLE_PREVIOUS,
          CMD_VISITED_LINK_NEXT,
          CMD_VISITED_LINK_NEXT_IN_BROWSE,
          CMD_VISITED_LINK_PREVIOUS,
          CMD_UNVISITED_LINK_NEXT,
          CMD_UNVISITED_LINK_NEXT_IN_BROWSE,
          CMD_UNVISITED_LINK_PREVIOUS ->
          true;
      default -> false;
    };
  }

  private boolean activateClickableSpan(Context context, ClickableSpan clickableSpan) {
    if (clickableSpan instanceof URLSpan) {
      final Intent intent =
          new Intent(Intent.ACTION_VIEW, Uri.parse(((URLSpan) clickableSpan).getURL()));
      intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
      try {
        context.startActivity(intent);
      } catch (ActivityNotFoundException exception) {
        BrailleDisplayLog.e(TAG, "Failed to start activity", exception);
        return false;
      }
    }
    try {
      clickableSpan.onClick(null);
    } catch (RuntimeException exception) {
      BrailleDisplayLog.e(TAG, "Failed to invoke ClickableSpan", exception);
      return false;
    }
    return true;
  }

  private AccessibilityNodeInfoCompat getFocusedNode(boolean fallbackOnRoot) {
    AccessibilityNodeInfoCompat node = brailleFocusNode();
    return node != null ? node : behaviorFocus.getAccessibilityFocusNode(fallbackOnRoot);
  }

  /**
   * Formats some braille content from an {@link AccessibilityEvent}.
   *
   * @param event The event from which to format an utterance.
   * @return The formatted utterance.
   */
  private CellsContent formatEventToBraille(AccessibilityEvent event) {
    AccessibilityNodeInfoCompat eventNode = AccessibilityEventUtils.sourceCompat(event);
    if (eventNode != null) {
      CellsContent ret = nodeBrailler.brailleEvent(event);
      ret.setPanStrategy(CellsContent.PAN_CURSOR);
      lastFocusedNode.reset(eventNode);
      if (!TextUtils.isEmpty(ret.getText())) {
        return ret;
      }
    }
    // Fall back on putting the event text on the display.
    // TODO: This can interfere with what's on the display and should be
    // done in a more disciplined manner.
    BrailleDisplayLog.v(TAG, "No node on event, falling back on event text");
    lastFocusedNode.clear();
    return new CellsContent(AccessibilityEventUtils.getEventTextOrDescription(event));
  }

  @CanIgnoreReturnValue
  private boolean brailleFocusedNodeAndEvent(Reason reason, AccessibilityEvent event) {
    AccessibilityNodeInfoCompat apart = brailleFocusNode();
    AccessibilityNodeInfoCompat focused = getFocusedNode(/* fallbackOnRoot= */ false);
    if (focused != null) {
      CellsContent content;
      @Nullable CellsContent cell = null;
      if (apart == null && focused.equals(focusOfCell.get())) {
        cell = cellContent();
      }
      if (apart != null) {
        content = brailleFocusContent(apart);
      } else if (cell != null) {
        // The cell the collection named stays shown until SandFly focus moves.
        content = cell;
      } else {
        content = nodeBrailler.brailleNodeAndEvent(focused, event);
        content.setFollowingItems(followingItems(focused));
      }
      if (focused.equals(lastFocusedNode.get())
          && (content.getPanStrategy() == CellsContent.PAN_RESET)) {
        content.setPanStrategy(CellsContent.PAN_KEEP);
      }
      cellsContentConsumer.setContent(content, reason);
      lastFocusedNode.reset(focused);
      return true;
    }
    return false;
  }

  /**
   * The content for the cell that {@code event} names, when it is from a grid, table or list with
   * input focus, or an item in one, while SandFly focus is on the collection or in it; see {@link
   * CollectionCells}. Null for other events, and while the display shows the braille focus apart
   * from SandFly focus or the review cursor.
   */
  @Nullable
  CellsContent collectionCellContent(AccessibilityEvent event) {
    if ((event.getEventType() & CollectionCells.EVENT_MASK) == 0
        || followsReview()
        || brailleFocusNode() != null) {
      return null;
    }
    AccessibilityNodeInfoCompat source = AccessibilityEventUtils.sourceCompat(event);
    if (source == null) {
      return null;
    }
    boolean fromCollection = isCollection(source);
    if (!fromCollection && source.getCollectionItemInfo() == null) {
      // Not a cell, such as a progress bar reporting its value.
      return null;
    }
    AccessibilityNodeInfoCompat collection = fromCollection ? source : collectionOf(source);
    if (collection == null) {
      return null;
    }
    AccessibilityNodeInfoCompat focused =
        behaviorFocus.getAccessibilityFocusNode(/* fallbackOnRoot= */ false);
    boolean focusInCollection =
        focused != null
            && (focused.equals(collection)
                || AccessibilityNodeInfoUtils.hasAncestor(focused, collection));
    CollectionCells.Shown shown =
        CollectionCells.shown(
            event.getEventType(),
            fromCollection,
            collection.isFocused() || source.isFocused(),
            focusInCollection,
            focused != null && focused.equals(source));
    switch (shown) {
      case EVENT_TEXT -> {
        CharSequence text = AccessibilityEventUtils.getEventTextOrDescription(event);
        if (TextUtils.isEmpty(text)) {
          return null;
        }
        focusOfCell.reset(focused);
        cellNode.clear();
        cellText = text;
      }
      case CELL -> {
        focusOfCell.reset(focused);
        cellNode.reset(source);
        cellText = null;
      }
      default -> {
        return null;
      }
    }
    CellsContent content = cellContent();
    if (content == null) {
      clearCell();
    }
    return content;
  }

  /** Shows {@code content} from {@link #collectionCellContent} in place of the focused item. */
  void showCollectionCell(CellsContent content) {
    cellsContentConsumer.setContent(content, Reason.NAVIGATE_TO_NEW_NODE);
  }

  /** The content of the cell shown for {@link #focusOfCell}, or null if there is none. */
  @Nullable
  private CellsContent cellContent() {
    AccessibilityNodeInfoCompat node = cellNode.get();
    CellsContent content;
    if (node != null) {
      if (!node.refresh() || !node.isVisibleToUser()) {
        return null;
      }
      content = nodeBrailler.brailleNode(node);
    } else if (!TextUtils.isEmpty(cellText)) {
      content = new CellsContent(cellText);
    } else {
      return null;
    }
    return TextUtils.isEmpty(content.getText()) ? null : content;
  }

  private void clearCell() {
    focusOfCell.clear();
    cellNode.clear();
    cellText = null;
  }

  private static boolean isCollection(AccessibilityNodeInfoCompat node) {
    if (node.getCollectionInfo() != null) {
      return true;
    }
    int role = Role.getRole(node);
    return role == Role.ROLE_GRID || role == Role.ROLE_LIST || role == Role.ROLE_STAGGERED_GRID;
  }

  /** The collection {@code node} is a cell of, a few levels up at most, or null. */
  @Nullable
  private static AccessibilityNodeInfoCompat collectionOf(AccessibilityNodeInfoCompat node) {
    AccessibilityNodeInfoCompat parent = node.getParent();
    for (int level = 0; parent != null && level < MAX_CELL_LEVELS; level++) {
      if (isCollection(parent)) {
        return parent;
      }
      parent = parent.getParent();
    }
    return null;
  }

  private void brailleFirstFocusableNode(Reason reason, AccessibilityEvent event) {
    AccessibilityNodeInfoCompat root = getFocusedNode(/* fallbackOnRoot= */ true);
    if (root != null) {
      AccessibilityNodeInfoCompat toBraille;
      if (AccessibilityNodeInfoUtils.shouldFocusNode(root)) {
        toBraille = root;
      } else {
        TraversalStrategy traversalStrategy =
            TraversalStrategyUtils.getTraversalStrategy(
                root, behaviorFocus.createFocusFinder(), TraversalStrategy.SEARCH_FOCUS_FORWARD);
        toBraille = traversalStrategy.findFocus(root, TraversalStrategy.SEARCH_FOCUS_FORWARD);
        if (toBraille == null) {
          // Fall back on root as a last resort.
          toBraille = root;
        }
      }
      CellsContent content = nodeBrailler.brailleNodeAndEvent(toBraille, event);
      content.setFollowingItems(followingItems(toBraille));
      if (AccessibilityNodeInfoRef.isNull(lastFocusedNode)
          && (content.getPanStrategy() == CellsContent.PAN_RESET)) {
        content.setPanStrategy(CellsContent.PAN_KEEP);
      }
      lastFocusedNode.clear();
      cellsContentConsumer.setContent(content, reason);
    }
  }

  /**
   * The items after {@code node} on the screen, one more than a multi-line display has rows for
   * after the braille line, so that a page down knows where to go.
   */
  private List<FollowingItem> followingItems(AccessibilityNodeInfoCompat node) {
    List<FollowingItem> items = new ArrayList<>();
    int count =
        Math.max(
            cellsContentConsumer.getRowsAfterLine(), cellsContentConsumer.getOverviewItemCount());
    if (count <= 0) {
      return items;
    }
    AccessibilityNodeInfoCompat root = AccessibilityNodeInfoUtils.getRoot(node);
    if (root == null) {
      return items;
    }
    TraversalStrategy traversal =
        TraversalStrategyUtils.getTraversalStrategy(
            root, behaviorFocus.createFocusFinder(), TraversalStrategy.SEARCH_FOCUS_FORWARD);
    AccessibilityNodeInfoCompat current = node;
    while (items.size() <= count) {
      current = PageItems.step(traversal, current, TraversalStrategy.SEARCH_FOCUS_FORWARD);
      if (current == null) {
        break;
      }
      CharSequence text = nodeBrailler.brailleNode(current).getText();
      if (text != null && text.length() > 0) {
        items.add(new FollowingItem(text, current));
      }
    }
    return items;
  }

  private void brailleFocusedEventTimedMessage(AccessibilityEvent event) {
    AccessibilityNodeInfoCompat node = AccessibilityNodeInfoUtils.toCompat(event.getSource());
    if (node != null && node.equals(lastFocusedNode.get())) {
      // Don't use formatEventToBraille() here: it clears lastFocusedNode when the event has no
      // text, which makes the next content update reset the pan position of the focused node.
      CharSequence text = nodeBrailler.brailleEvent(event).getText();
      if (TextUtils.isEmpty(text)) {
        // The event's own text, as formatEventToBraille() falls back on.
        text = AccessibilityEventUtils.getEventTextOrDescription(event);
      }
      if (!TextUtils.isEmpty(text)) {
        displayTimedMessage(text.toString());
      }
    }
  }

  private boolean isBrowseMode() {
    return behaviorFocus.isBrowseMode();
  }

  private boolean startHelpActivity() {
    Intent intent = new Intent(context, KeyBindingsActivity.class);
    intent.addFlags(
        Intent.FLAG_ACTIVITY_NEW_TASK
            | Intent.FLAG_ACTIVITY_CLEAR_TOP
            | Intent.FLAG_ACTIVITY_SINGLE_TOP);
    intent.putExtra(KeyBindingsActivity.PROPERTY_KEY, behaviorDisplayer.getDeviceProperties());
    context.startActivity(intent);
    return true;
  }

  private boolean startSandFlySettingsActivity() {
    Intent intent = new Intent();
    intent.setComponent(Constants.SETTINGS_ACTIVITY);
    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
    context.startActivity(intent);
    return true;
  }

  private boolean startBrailleDisplayActivity() {
    Intent intent = new Intent(context, BrailleDisplaySettingsActivity.class);
    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
    context.startActivity(intent);
    return true;
  }

  private String getSwitchLanguageAnnounceText(String text) {
    StringBuilder sb = new StringBuilder(text);
    if (BrailleUserPreferences.readAnnounceSwitchContracted(context)) {
      sb.append("\n");
      sb.append(context.getString(R.string.bd_switch_contracted_mode_announcement));
    }
    return sb.toString();
  }

  private void displayTimedMessage(String timedMessage) {
    if (!behaviorDisplayer.isBrailleDisplayConnected()) {
      return;
    }
    cellsContentConsumer.setTimedContent(
        TimedMessager.Type.POPUP,
        new CellsContent(timedMessage),
        BrailleUserPreferences.getTimedMessageDurationInMillisecond(
            context, timedMessage.length()));
  }

  private void trySwitchIme() {
    if (!behaviorIme.switchInputMethodToBrailleKeyboard()) {
      showSwitchInputMethodDialog();
    }
  }

  private boolean isTriggerImeSwitchCommands(BrailleInputEvent event) {
    return event.getCommand() == BrailleInputEvent.CMD_BRAILLE_KEY
        || event.getCommand() == BrailleInputEvent.CMD_KEY_DEL;
  }

  private void showSwitchInputMethodDialog() {
    BrailleDisplayImeUnavailableActivity.initialize(
        () ->
            MaterialComponentUtils.alertDialogBuilder(
                behaviorScreenReaderAction.getAccessibilityService()));
    if (BrailleDisplayImeUnavailableActivity.necessaryToStart(context)) {
      Intent intent = new Intent(context, BrailleDisplayImeUnavailableActivity.class);
      intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
      context.startActivity(intent);
    }
  }

  private void showTurnOffBdDialog() {
    if (turnOffBdDialog == null) {
      turnOffBdDialog =
          MaterialComponentUtils.alertDialogBuilder(
                  behaviorScreenReaderAction.getAccessibilityService())
              .setTitle(R.string.bd_turn_off_bd_confirm_dialog_title)
              .setMessage(R.string.bd_turn_off_bd_confirm_dialog_message)
              .setPositiveButton(
                  R.string.bd_turn_off_bd_confirm_dialog_positive_button,
                  (dialog1, which) -> PersistentStorage.setConnectionEnabled(context, false))
              .setNegativeButton(android.R.string.cancel, null)
              .create();
      turnOffBdDialog.getWindow().setType(WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY);
    }
    if (!turnOffBdDialog.isShowing()) {
      turnOffBdDialog.show();
    }
  }

  private void showEnhancedKeymapDialog() {
    if (browseModeDialog != null && browseModeDialog.isShowing()) {
      return;
    }
    browseModeDialog =
        MaterialComponentUtils.alertDialogBuilder(context)
            .setTitle(R.string.bd_enhanced_keymap_dialog_title)
            .setMessage(R.string.bd_enhanced_keymap_dialog_message)
            .setPositiveButton(
                R.string.bd_enhanced_keymap_dialog_positive_button,
                (dialog, which) -> behaviorFocus.launchSandFlyKeyboardSettings())
            .setNegativeButton(R.string.bd_bt_cancel_button, null)
            .create();
    browseModeDialog.getWindow().setType(WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY);
    browseModeDialog.show();
  }

  private static class LoggingHandler extends Handler {
    private final Context context;

    private LoggingHandler(Context context) {
      super();
      this.context = context;
    }

    @Override
    public void handleMessage(Message msg) {
      if (msg.what == INPUT) {
        BrailleDisplayAnalytics.getInstance(context)
            .logBrailleInputCodeSetting(
                BrailleUserPreferences.readCurrentActiveInputCodeAndCorrect(context),
                BrailleUserPreferences.readContractedMode(context));
      } else if (msg.what == OUTPUT) {
        BrailleDisplayAnalytics.getInstance(context)
            .logBrailleOutputCodeSetting(
                BrailleUserPreferences.readCurrentActiveOutputCodeAndCorrect(context),
                BrailleUserPreferences.readContractedMode(context));
      }
    }
  }
}
