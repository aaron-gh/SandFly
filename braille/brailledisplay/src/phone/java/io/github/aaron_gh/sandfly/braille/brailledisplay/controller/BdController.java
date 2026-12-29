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

package io.github.aaron_gh.sandfly.braille.brailledisplay.controller;

import static io.github.aaron_gh.sandfly.braille.brltty.BrailleInputEvent.CMD_NAV_PAN_DOWN;
import static io.github.aaron_gh.sandfly.braille.brltty.BrailleInputEvent.CMD_NAV_PAN_UP;

import android.accessibilityservice.AccessibilityService;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import io.github.aaron_gh.sandfly.utils.output.OutputMirror;
import android.database.ContentObserver;
import android.os.Build.VERSION;
import android.os.Build.VERSION_CODES;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.provider.Settings;
import android.text.TextUtils;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import android.view.WindowManager;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;
import android.view.accessibility.AccessibilityWindowInfo;
import android.widget.EditText;
import androidx.annotation.VisibleForTesting;
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat;
import io.github.aaron_gh.sandfly.braille.brailledisplay.BrailleDisplay.BrailleImeProvider;
import io.github.aaron_gh.sandfly.braille.brailledisplay.BrailleDisplayLog;
import io.github.aaron_gh.sandfly.braille.brailledisplay.OverlayDisplay;
import io.github.aaron_gh.sandfly.braille.brailledisplay.R;
import io.github.aaron_gh.sandfly.braille.brailledisplay.analytics.BrailleDisplayAnalytics;
import io.github.aaron_gh.sandfly.braille.brailledisplay.controller.CellsContentManager.Cursor;
import io.github.aaron_gh.sandfly.braille.brailledisplay.controller.CellsContentManager.OnDisplayContentChangeListener;
import io.github.aaron_gh.sandfly.braille.brailledisplay.controller.utils.DisplayKeys;
import io.github.aaron_gh.sandfly.braille.brailledisplay.notes.BrailleNotesActivity;
import io.github.aaron_gh.sandfly.braille.brailledisplay.platform.Controller;
import io.github.aaron_gh.sandfly.braille.brailledisplay.platform.DisplayerInterface;
import io.github.aaron_gh.sandfly.braille.brailledisplay.platform.PersistentStorage;
import io.github.aaron_gh.sandfly.braille.brltty.BrailleDisplayProperties;
import io.github.aaron_gh.sandfly.braille.brltty.BrailleInputEvent;
import io.github.aaron_gh.sandfly.braille.common.BrailleCommonSandFlySpeaker;
import io.github.aaron_gh.sandfly.braille.common.BrailleCommonUtils;
import io.github.aaron_gh.sandfly.braille.common.BrailleImeAction;
import io.github.aaron_gh.sandfly.braille.common.BraillePreferenceUtils;
import io.github.aaron_gh.sandfly.braille.common.BrailleUserPreferences;
import io.github.aaron_gh.sandfly.braille.common.DisplayKeyOverrides;
import io.github.aaron_gh.sandfly.braille.common.FeedbackManager;
import io.github.aaron_gh.sandfly.utils.input.LatchedKeyModifiers;
import io.github.aaron_gh.sandfly.braille.common.SandFlySpeaker.AnnounceType;
import io.github.aaron_gh.sandfly.braille.common.translate.BrailleLanguages.Code;
import io.github.aaron_gh.sandfly.braille.interfaces.BrailleWord;
import io.github.aaron_gh.sandfly.braille.translate.TranslationResult;
import io.github.aaron_gh.sandfly.braille.interfaces.BrailleExplorerKeys;
import io.github.aaron_gh.sandfly.braille.interfaces.BrailleCharacter;
import io.github.aaron_gh.sandfly.braille.interfaces.BrailleDisplayForBrailleIme;
import io.github.aaron_gh.sandfly.braille.interfaces.BrailleDisplayForBrailleIme.ResultForDisplay;
import io.github.aaron_gh.sandfly.braille.interfaces.BrailleImeForBrailleDisplay;
import io.github.aaron_gh.sandfly.braille.interfaces.ScreenReaderActionPerformer.ScreenReaderAction;
import io.github.aaron_gh.sandfly.braille.interfaces.SandFlyForBrailleCommon;
import io.github.aaron_gh.sandfly.braille.interfaces.SandFlyForBrailleDisplay;
import io.github.aaron_gh.sandfly.braille.interfaces.SandFlyForBrailleDisplay.CustomLabelAction;
import io.github.aaron_gh.sandfly.utils.AccessibilityNodeInfoUtils;
import io.github.aaron_gh.sandfly.utils.traversal.TraversalStrategy;
import io.github.aaron_gh.sandfly.utils.traversal.TraversalStrategyUtils;
import io.github.aaron_gh.sandfly.utils.FocusFinder;
import io.github.aaron_gh.sandfly.utils.monitor.CollectionState;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.atomic.AtomicBoolean;

/** Holds the business logic for the braille display feature. */
public class BdController implements Controller {
  /** Value prefix of the screen reader commands that press a key, as in KeyPresses. */
  private static final String PRESS_KEY_PREFIX = "PRESS_KEY:";

  private static final String TAG = "BdController";
  private static final int ANNOUNCE_DELAY_MS =
      200; // Delay, so that it will not be replaced by edit box focus announcement.
  private final Context context;
  private final SandFlyForBrailleDisplay sandFlyForBrailleDisplay;
  private final BrailleImeProvider brailleImeProvider;
  private final FeedbackManager feedbackManager;
  private final OverlayDisplay overlayDisplay;
  private final EventManager eventManager;
  private final DisplayKeyRemapper keyRemapper;
  // While in 'suspended' mode, we ignore any input from the display and we render a static message
  // on the braille display; then when suspended mode gets exited, we return to normal operation.
  private final AtomicBoolean suspended = new AtomicBoolean();
  /** Whether the keys of the display run nothing but Lock or unlock braille display keys. */
  private boolean keysLocked;

  /** Notes and a calculator on the display alone; see {@link BrailleWorkspace}. */
  private BrailleWorkspace brailleWorkspace;

  /** Where the status cell is, from the Status cell setting and the display. */
  private StatusCell.Position statusPosition = StatusCell.Position.OFF;

  /** The text cells last shown, without the status cell. */
  private byte[] lastTextCells = new byte[0];

  private byte lastStatus;

  /** The status cell and the pinned time at the ends of the braille line. */
  private LineEnds lineEnds = new LineEnds(0, StatusCell.Position.OFF, true, 0);

  /** What the last routing key on an end of the line was on: STATUS, PINNED or 0. */
  private int endHit;
  private final BehaviorFocus behaviorFocus = new BehaviorFocus();
  private BehaviorDisplayer behaviorDisplayer = new BehaviorDisplayer();
  private TranslatorManager translatorManager;
  private CellsContentManager cellsContentManager;
  private DisplayLayout layout;
  private final GraphicArea graphicArea;
  private final NodeBrailler pageNodeBrailler;
  // On a page-mode display, the braille line and the rows after it, written together.
  private byte[] lastLine = new byte[0];
  private byte[] lastRows = new byte[0];

  // Split braille: speech or captions on part of the display.

  /** What split braille shows: off, speech or Live Caption, as the setting said at the start. */
  private String splitMode = "off";

  /** Whether split braille has the last row of a multi-line display, rather than part of the line. */
  private boolean splitRow;

  private final SplitRegion splitRegion = new SplitRegion();

  /** How long changes of the captions are gathered before split braille shows them. */
  private static final long SPLIT_CAPTIONS_DELAY_MS = 150;

  private boolean splitCaptionsPending;

  private final Runnable splitCaptionsUpdate =
      () -> {
        splitCaptionsPending = false;
        showSplitCaptions();
      };
  private DisplayerInterface displayer;
  private BehaviorIme behaviorIme;
  private AlertDialog someBrailleCommandUnavailableDialog;
  private boolean destroyed;
  private final Handler mainHandler = new Handler(Looper.getMainLooper());

  /**
   * Text from another device under remote control, shown as SandFly shows a node's text. Set as
   * {@link OutputMirror#getBrailleSink} while a display runs.
   */
  private final kotlin.jvm.functions.Function1<CharSequence, kotlin.Unit> brailleSink =
      text -> {
        if (Looper.myLooper() == Looper.getMainLooper()) {
          showMirroredText(text);
        } else {
          mainHandler.post(() -> showMirroredText(text));
        }
        return kotlin.Unit.INSTANCE;
      };

  public BdController(
      Context context,
      SandFlyForBrailleDisplay sandFlyForBrailleDisplay,
      SandFlyForBrailleCommon sandFlyForBrailleCommon,
      BrailleImeProvider brailleImeProvider) {
    this.context = context;
    this.sandFlyForBrailleDisplay = sandFlyForBrailleDisplay;
    this.brailleImeProvider = brailleImeProvider;
    feedbackManager = new FeedbackManager(sandFlyForBrailleCommon.getFeedBackController());
    translatorManager = new TranslatorManager(context);
    cellsContentManager =
        new CellsContentManager(
            context,
            new ImeStatusProvider(),
            translatorManager,
            new CellsContentManagerDotDisplayer());
    BehaviorNodeText behaviorNodeText = new BehaviorNodeText();
    pageNodeBrailler = new NodeBrailler(context, behaviorNodeText);
    BehaviorScreenReader behaviorScreenReaderAction = new BehaviorScreenReader();
    behaviorIme = new BehaviorIme();
    eventManager =
        new EventManager(
            context,
            cellsContentManager,
            feedbackManager,
            behaviorIme,
            behaviorFocus,
            behaviorScreenReaderAction,
            behaviorNodeText,
            behaviorDisplayer,
            new BehaviorNavigation());
    overlayDisplay = new OverlayDisplay(context, new OverlayDisplayCallback());
    graphicArea =
        new GraphicArea(
            context,
            sandFlyForBrailleDisplay::getAccessibilityService,
            () -> sandFlyForBrailleDisplay.getAccessibilityFocusNode(false));
    keyRemapper = new DisplayKeyRemapper(context);
  }

  @Override
  public void onStart(DisplayerInterface displayer) {
    keysLocked = false;
    BrailleDisplayLog.v(TAG, "onStart");
    if (destroyed) {
      BrailleDisplayLog.v(TAG, "Don't call after destroy");
      return;
    }
    feedbackManager.emitFeedback(FeedbackManager.Type.DISPLAY_CONNECTED);
    translatorManager.start();
    sandFlyForBrailleDisplay.switchInputMethodToBrailleKeyboard();
    this.displayer = displayer;
    layout = DisplayLayout.of(displayer.getDeviceProperties());
    BrailleDisplayLog.d(TAG, "properties: " + displayer.getDeviceProperties());
    lastLine = new byte[0];
    lastRows = new byte[0];
    if (layout.lineOnStatusCells) {
      graphicArea.start(displayer, layout);
    }
    startCells();
    eventManager.onActivate();
    OutputMirror.setBrailleSink(brailleSink);
    updateShowSpeech();
    updateDisplayActive(/* active= */ true);
    DisplayKeyCapture.setDisplayActive(true);
    if (isBrailleKeyboardActivated()) {
      getBrailleImeForBrailleDisplay().onBrailleDisplayConnected();
    }
    brailleSharedPrefs().registerOnSharedPreferenceChangeListener(hideScreenKeyboardListener);
    if (!inputMethodObserverRegistered) {
      context
          .getContentResolver()
          .registerContentObserver(
              Settings.Secure.getUriFor(Settings.Secure.DEFAULT_INPUT_METHOD),
              /* notifyForDescendants= */ false,
              inputMethodObserver);
      inputMethodObserverRegistered = true;
    }
    updateScreenKeyboardShowMode();
    BrailleDisplayAnalytics.getInstance(context).startDailyLogging();
  }

  @Override
  public void onAccessibilityEvent(AccessibilityEvent accessibilityEvent) {
    if (!isAvailable()) {
      return;
    }
    if (BrailleDisplayLog.DEBUG) {
      // The log is too long. Separate them into different lines.
      BrailleDisplayLog.v(TAG, "Event: " + accessibilityEvent);
      BrailleDisplayLog.v(TAG, "Node:  " + accessibilityEvent.getSource());
    }
    if (isBrailleWorkspaceOpen()) {
      brailleWorkspace.onAccessibilityEvent(accessibilityEvent);
    }
    if (BrailleUserPreferences.SPLIT_BRAILLE_LIVE_CAPTION.equals(splitMode)
        && accessibilityEvent.getPackageName() != null
        && BrailleWorkspace.LIVE_CAPTION_PACKAGE.contentEquals(accessibilityEvent.getPackageName())
        && !splitCaptionsPending) {
      splitCaptionsPending = true;
      mainHandler.postDelayed(splitCaptionsUpdate, SPLIT_CAPTIONS_DELAY_MS);
    }
    if (isBrailleWorkspaceOpen()
        && accessibilityEvent.getEventType() != AccessibilityEvent.TYPE_NOTIFICATION_STATE_CHANGED
        && accessibilityEvent.getEventType() != AccessibilityEvent.TYPE_ANNOUNCEMENT) {
      // The display shows the braille workspace; the screen reader keeps working on the screen.
      // Device messages still show and are kept.
      return;
    }
    eventManager.onAccessibilityEvent(accessibilityEvent);
  }

  @Override
  public void onBrailleInputEvent(BrailleInputEvent rawInputEvent) {
    BrailleDisplayLog.v(TAG, "onBrailleInputEvent: " + rawInputEvent);
    if (!isAvailable()) {
      return;
    }
    rawInputEvent = toTextCellRouting(rawInputEvent);
    if (rawInputEvent == null) {
      if (endHit == LineEnds.REGION) {
        advanceSplit();
      } else if (endHit == LineEnds.PINNED && brailleWorkspace != null) {
        brailleWorkspace.togglePinned();
      } else {
        speakStatus();
      }
      return;
    }
    rawInputEvent = typeOneDotAtATime(rawInputEvent);
    if (rawInputEvent == null) {
      return;
    }
    handleBrailleInputEvent(rawInputEvent);
    updateStatusCell();
  }

  /**
   * Converts a routing key to its text cell, past the status cell and the pinned time at the ends
   * of the braille line, or returns null for a routing key on those, with {@link #endHit} set.
   */
  private BrailleInputEvent toTextCellRouting(BrailleInputEvent event) {
    if (layout == null
        || BrailleInputEvent.argumentType(event.getCommand())
            != BrailleInputEvent.ARGUMENT_POSITION) {
      return event;
    }
    int routing = event.getArgument();
    if (splitRow
        && routing >= layout.lineCells + (layout.rowsAfterLine - 1) * layout.rowWidth) {
      endHit = LineEnds.REGION;
      return null;
    }
    if (lineEnds.isEmpty()) {
      return event;
    }
    int position =
        layout.pageMode && routing >= layout.lineCells
            ? routing - layout.lineCells + lineEnds.textCells()
            : lineEnds.toTextPosition(routing);
    if (position == LineEnds.STATUS
        || position == LineEnds.PINNED
        || position == LineEnds.REGION) {
      endHit = position;
      return null;
    }
    return position == routing
        ? event
        : new BrailleInputEvent(event.getCommand(), position, event.getEventTime());
  }

  /** The routing position on the whole page of a text position, for the rows of the page. */
  private int pagePosition(int textPosition) {
    return layout.pageMode && textPosition >= lineEnds.textCells()
        ? textPosition - lineEnds.textCells() + layout.lineCells
        : textPosition;
  }

  /**
   * With Type one dot at a time on, adds the dots of a key press to the cell being typed, and
   * returns the cell when Space enters it. Returns null when the press is used up.
   */
  @Nullable
  private BrailleInputEvent typeOneDotAtATime(BrailleInputEvent event) {
    if (!BrailleUserPreferences.readDisplayOneDotAtATime(context)) {
      oneDotAtATime.clear();
      return event;
    }
    switch (oneDotAtATime.onKey(event)) {
      case ADDED -> {
        StringBuilder dots = new StringBuilder();
        for (int dot = 0; dot < 8; dot++) {
          if ((oneDotAtATime.pending() & (1 << dot)) != 0) {
            dots.append(dots.length() == 0 ? "" : " ").append(dot + 1);
          }
        }
        BrailleCommonSandFlySpeaker.getInstance()
            .speak(
                context.getString(R.string.bd_one_dot_at_a_time_dots, dots),
                AnnounceType.INTERRUPT);
        return null;
      }
      case CLEARED -> {
        BrailleCommonSandFlySpeaker.getInstance()
            .speak(context.getString(R.string.bd_one_dot_at_a_time_cleared), AnnounceType.INTERRUPT);
        return null;
      }
      case ENTER -> {
        return oneDotAtATime.take(event.getEventTime());
      }
      default -> {
        return event;
      }
    }
  }

  private final OneDotAtATime oneDotAtATime = new OneDotAtATime();

  /** The dots of the status cell now. */
  private byte statusDots() {
    return StatusCell.dots(
        cellsContentManager.hasTextBefore(),
        cellsContentManager.hasTextAfter(),
        sandFlyForBrailleDisplay.isBrowseMode(),
        BrailleUserPreferences.readContractedMode(context),
        !sandFlyForBrailleDisplay.getVoiceFeedbackEnabled(),
        LatchedKeyModifiers.get() != 0);
  }

  /** Shows the status cell and the pinned time again if they changed. */
  private void updateStatusCell() {
    if (!isDisplayerReady() || layout == null) {
      return;
    }
    if (pinnedCellsChanged()) {
      restartCells();
      return;
    }
    if (lineEnds.isEmpty() && statusPosition != StatusCell.Position.STATUS_CELLS) {
      return;
    }
    showLine(lastTextCells);
  }

  /** Whether the pinned time came, went, moved or needs more cells than it has. */
  private boolean pinnedCellsChanged() {
    int cells = pinnedCells().length;
    boolean left = brailleWorkspace == null || brailleWorkspace.isPinnedLeft();
    return (cells > 0) != (lineEnds.pinCells > 0)
        || cells > lineEnds.pinCells
        || (cells > 0 && left != lineEnds.pinLeft);
  }

  /** The cells of the time pinned to the braille line, such as the timer's, or none. */
  private byte[] pinnedCells() {
    if (brailleWorkspace == null || layout == null || layout.lineOnStatusCells) {
      return new byte[0];
    }
    String time = brailleWorkspace.pinnedText();
    if (time == null) {
      return new byte[0];
    }
    TranslationResult result = translatorManager.getOutputTranslator().translate(time, -1);
    return result == null ? new byte[0] : result.cells().toByteArray();
  }

  /** Writes the text cells of the braille line with the status cell. */
  private void writeLine(byte[] textCells) {
    showLine(textCells);
  }

  /** Writes the braille line: the text cells, with the status cell and pinned time at its ends. */
  private void showLine(byte[] textCells) {
    lastTextCells = textCells;
    lastStatus = statusPosition == StatusCell.Position.OFF ? 0 : statusDots();
    if (statusPosition == StatusCell.Position.STATUS_CELLS) {
      byte[] status = new byte[displayer.getDeviceProperties().getNumStatusCells()];
      status[0] = lastStatus;
      displayer.writeStatusDots(status);
    }
    byte[] line =
        lineEnds.compose(
            textCells,
            lastStatus,
            pinnedCells(),
            splitRegion.cells(lineEnds.regionTextCells()));
    if (layout != null && layout.pageMode) {
      lastLine = line;
      writePage();
    } else {
      displayer.writeBrailleDots(line);
    }
  }

  /** Writes the braille line and the rows after it as one window. */
  private void writePage() {
    int splitCells = splitRow ? layout.rowWidth : 0;
    byte[] page = new byte[layout.lineCells + lastRows.length + splitCells];
    System.arraycopy(lastLine, 0, page, 0, Math.min(lastLine.length, layout.lineCells));
    System.arraycopy(lastRows, 0, page, layout.lineCells, lastRows.length);
    if (splitRow) {
      // The last row of the display, after the rows that the content has.
      byte[] region = splitRegion.cells(layout.rowWidth);
      int start = layout.lineCells + (layout.rowsAfterLine - 1) * layout.rowWidth;
      page = java.util.Arrays.copyOf(page, Math.max(page.length, start + layout.rowWidth));
      System.arraycopy(region, 0, page, start, region.length);
    }
    displayer.writeBrailleDots(page);
  }

  private boolean isSplit() {
    return BrailleUserPreferences.SPLIT_BRAILLE_SPEECH.equals(splitMode)
        || BrailleUserPreferences.SPLIT_BRAILLE_LIVE_CAPTION.equals(splitMode);
  }

  /** The cells of split braille's text. */
  private int splitTextCells() {
    return splitRow ? layout.rowWidth : lineEnds.regionTextCells();
  }

  /** Shows split braille's text again. */
  private void refreshSplit() {
    if (!isDisplayerReady() || layout == null || !isSplit()) {
      return;
    }
    showLine(lastTextCells);
  }

  private void setSplitText(CharSequence text, boolean followEnd) {
    TranslationResult result = translatorManager.getOutputTranslator().translate(text, -1);
    splitRegion.setText(result == null ? new BrailleWord() : result.cells(), followEnd);
    refreshSplit();
  }

  private void showSplitCaptions() {
    if (!BrailleUserPreferences.SPLIT_BRAILLE_LIVE_CAPTION.equals(splitMode)) {
      return;
    }
    CharSequence captions = liveCaptionText();
    setSplitText(captions == null ? "" : captions.toString().trim(), /* followEnd= */ true);
  }

  /** A routing key on split braille shows its next part, or its start after the end. */
  private void advanceSplit() {
    splitRegion.advance(splitTextCells());
    refreshSplit();
  }

  /** Speaks what the dots of the status cell mean. */
  private void speakStatus() {
    List<String> parts = new ArrayList<>();
    for (int description : StatusCell.descriptionsOf(statusDots())) {
      parts.add(context.getString(description));
    }
    String status =
        parts.isEmpty()
            ? context.getString(R.string.bd_status_none)
            : String.join(", ", parts);
    BrailleCommonSandFlySpeaker.getInstance().speak(status, AnnounceType.INTERRUPT);
  }

  private void handleBrailleInputEvent(BrailleInputEvent rawInputEvent) {
    // BRLTTY reports braille keyboard keys as dots; SandFly gives them their commands.
    BrailleInputEvent brailleInputEvent = DisplayKeys.withDefaultCommand(rawInputEvent);
    if (brailleInputEvent.getCommand() == BrailleInputEvent.CMD_KEY_COMBINATION) {
      // Panning keys keep their command, also while keys are captured, as routing keys do.
      BrailleInputEvent keyMapCommand = DisplayKeys.defaultCommandOf(brailleInputEvent);
      if (keyMapCommand != null && DisplayKeys.passesCapture(keyMapCommand.getCommand())) {
        brailleInputEvent = keyMapCommand;
      }
    }
    if (DisplayKeyCapture.offer(brailleInputEvent)) {
      return;
    }
    if (handleKeyLock(brailleInputEvent)) {
      return;
    }
    if (handleBrailleWorkspace(rawInputEvent, brailleInputEvent)) {
      return;
    }
    if (pressLetterWithLatchedModifiers(rawInputEvent)) {
      return;
    }
    if (brailleInputEvent.getCommand() == BrailleInputEvent.CMD_KEY_COMBINATION
        && !keyRemapper.isAssigned(brailleInputEvent)) {
      // Keys that aren't assigned run their default: a screen reader command, or the command of
      // the display's key map.
      String defaultTarget = DisplayKeys.defaultScreenReaderTargetOf(brailleInputEvent);
      if (defaultTarget != null) {
        performAssignedCommand(defaultTarget, brailleInputEvent.getEventTime());
        return;
      }
      BrailleInputEvent keyMapCommand = DisplayKeys.defaultCommandOf(brailleInputEvent);
      if (keyMapCommand == null) {
        return;
      }
      brailleInputEvent = keyMapCommand;
    }
    String target = keyRemapper.targetFor(brailleInputEvent, behaviorIme.acceptInput());
    if (DisplayKeyOverrides.NONE.equals(target)) {
      return;
    }
    sandFlyForBrailleDisplay.performAction(
        ScreenReaderAction.ACCESSIBILITY_FOCUS,
        sandFlyForBrailleDisplay.getAccessibilityFocusNode(false));
    int assignedCommand = target == null ? -1 : DisplayKeyOverrides.commandOf(target);
    if (shouldResumeBrailleDisplay(
        assignedCommand >= 0 ? assignedCommand : brailleInputEvent.getCommand())) {
      BrailleDisplayAnalytics.getInstance(context).logChangeTypingMode(/* toPhysical= */ true);
      suspended.set(false);
      BrailleCommonSandFlySpeaker.getInstance()
          .speak(
              context.getString(R.string.bd_switch_to_braille_hardware_message),
              ANNOUNCE_DELAY_MS,
              AnnounceType.INTERRUPT);
      // The input is treated as resuming braille display.
      getBrailleImeForBrailleDisplay().onBrailleDisplayConnected();
      putAccessibilityFocusOnInputFocus();
    } else if (target == null) {
      if (!handleOverviewInput(brailleInputEvent) && !handleRowInput(brailleInputEvent)) {
        eventManager.onMappedInputEvent(toLineInput(brailleInputEvent));
      }
    } else {
      performAssignedCommand(target, brailleInputEvent.getEventTime());
    }
  }

  /**
   * Runs Lock or unlock braille display keys, and while the keys are locked, drops every other key.
   * Returns whether the key is used up.
   */
  private boolean handleKeyLock(BrailleInputEvent event) {
    boolean lockKey = runsCommand(event, BrailleInputEvent.CMD_TOGGLE_KEY_LOCK);
    if (lockKey) {
      keysLocked = !keysLocked;
      String feedback =
          context.getString(keysLocked ? R.string.bd_keys_locked : R.string.bd_keys_unlocked);
      BrailleCommonSandFlySpeaker.getInstance().speak(feedback, AnnounceType.INTERRUPT);
      displayTimedMessage(feedback);
      return true;
    }
    if (keysLocked) {
      displayTimedMessage(context.getString(R.string.bd_keys_locked));
      return true;
    }
    return false;
  }

  /** Whether the keys of the event run {@code command}, by default or as assigned. */
  private boolean runsCommand(BrailleInputEvent event, int command) {
    BrailleInputEvent effective = effectiveEvent(event);
    return effective != null && effective.getCommand() == command;
  }

  /**
   * The display command that the keys of the event run, by default or as assigned, or null for
   * none or a screen reader command.
   */
  @Nullable
  private BrailleInputEvent effectiveEvent(BrailleInputEvent event) {
    BrailleInputEvent mapped = event;
    if (event.getCommand() == BrailleInputEvent.CMD_KEY_COMBINATION
        && !keyRemapper.isAssigned(event)) {
      mapped = DisplayKeys.defaultCommandOf(event);
      if (mapped == null) {
        return null;
      }
    }
    String target = keyRemapper.targetFor(mapped, behaviorIme.acceptInput());
    if (target == null) {
      return mapped;
    }
    int command = DisplayKeyOverrides.commandOf(target);
    return command >= 0
        ? new BrailleInputEvent(command, mapped.getArgument(), mapped.getEventTime())
        : null;
  }

  private boolean isBrailleWorkspaceOpen() {
    return brailleWorkspace != null && brailleWorkspace.isActive();
  }

  /**
   * Opens braille workspace, or while it is open, gives it every key. Returns whether the keys are
   * used up.
   */
  private boolean handleBrailleWorkspace(BrailleInputEvent raw, BrailleInputEvent event) {
    BrailleInputEvent effective = effectiveEvent(event);
    if (!isBrailleWorkspaceOpen()) {
      if (effective == null || effective.getCommand() != BrailleInputEvent.CMD_BRAILLE_WORKSPACE) {
        return false;
      }
      if (brailleWorkspace == null) {
        brailleWorkspace = new BrailleWorkspace(context, brailleWorkspaceHost);
      }
      cellsContentManager.setBrailleWorkspace(true);
      brailleWorkspace.open();
      return true;
    }
    if (cellsContentManager.isTimedMessageDisplaying()) {
      // The key only dismisses the device message shown over the workspace.
      eventManager.stopAutoScrollOrDismissTimedMessage();
      return true;
    }
    if (eventManager.handleAutoScroll(effective != null ? effective : event)) {
      // Auto scroll reads the workspace too; a key stops it.
      return true;
    }
    brailleWorkspace.onInput(raw, effective != null ? effective : event);
    return true;
  }

  private final BrailleWorkspace.Host brailleWorkspaceHost =
      new BrailleWorkspace.Host() {
        @Override
        public void showText(CharSequence text) {
          cellsContentManager.setContent(
              new CellsContent(text), CellsContentConsumer.Reason.BRAILLE_WORKSPACE);
        }

        @Override
        public void showList(CharSequence item, List<FollowingItem> following) {
          CellsContent content = new CellsContent(item);
          content.setFollowingItems(following);
          cellsContentManager.setContent(content, CellsContentConsumer.Reason.BRAILLE_WORKSPACE);
        }

        @Nullable
        @Override
        public FollowingItem itemOnRow(int routingPosition) {
          if (layout == null || !layout.pageMode) {
            return null;
          }
          return cellsContentManager.getItemOnRow(layout.rowAfterLine(pagePosition(routingPosition)));
        }

        @Override
        public void showEditor(ResultForDisplay result) {
          updateDisplay(result);
        }

        @Nullable
        @Override
        public Cursor map(int routingPosition) {
          try {
            return cellsContentManager.map(routingPosition);
          } catch (ExecutionException e) {
            return null;
          }
        }

        @Override
        public boolean panUp() {
          // A multi-line display moves by its page of rows.
          return cellsContentManager.isPageMode()
              ? cellsContentManager.panUpPage()
              : cellsContentManager.panUp();
        }

        @Override
        public boolean panDown() {
          return cellsContentManager.isPageMode()
              ? cellsContentManager.panDownPage()
              : cellsContentManager.panDown();
        }

        @Override
        public void onPinnedChanged() {
          updateStatusCell();
        }

        @Override
        public void speak(CharSequence text) {
          BrailleCommonSandFlySpeaker.getInstance()
              .speak(text.toString(), AnnounceType.INTERRUPT);
        }

        @Override
        public void commandFailed() {
          feedbackManager.emitFeedback(FeedbackManager.Type.COMMAND_FAILED);
        }

        @Override
        public void alert(String message) {
          BrailleCommonSandFlySpeaker.getInstance().speak(message, AnnounceType.INTERRUPT);
          displayTimedMessage(message);
        }

        @Override
        public BrailleWorkspace.ScreenItems screenItems() {
          return BdController.this.screenItems();
        }

        @Nullable
        @Override
        public CharSequence liveCaptionText() {
          return BdController.this.liveCaptionText();
        }

        @Override
        public CharSequence endThatFits(CharSequence text) {
          return BdController.this.endThatFits(text);
        }

        @Override
        public boolean focusScreenItem(AccessibilityNodeInfoCompat node) {
          return sandFlyForBrailleDisplay.performAction(
              ScreenReaderAction.ACCESSIBILITY_FOCUS, node);
        }

        @Override
        public List<String> deviceMessages() {
          return eventManager.recentDeviceMessages();
        }

        @Override
        public String printOf(int dots) {
          String print =
              translatorManager
                  .getInputTranslator()
                  .translateToPrint(new BrailleWord(new byte[] {(byte) dots}));
          return print == null ? "" : print;
        }

        @Override
        public void onClosed() {
          cellsContentManager.setBrailleWorkspace(false);
          if (isBrailleKeyboardActivated()) {
            // A text field on the screen has the braille keyboard: show it again.
            behaviorIme.triggerUpdateDisplay();
          } else {
            eventManager.onActivate();
          }
        }
      };

  /**
   * While Control, Alt or Shift is on for the next key, presses the letter that the dots of a typed
   * cell write, such as Control+C, instead of typing it. Dot 7 adds Shift.
   */
  private boolean pressLetterWithLatchedModifiers(BrailleInputEvent event) {
    if (LatchedKeyModifiers.get() == 0
        || event.getCommand() != BrailleInputEvent.CMD_BRAILLE_KEY
        || (event.getArgument()
                & (BrailleInputEvent.DOTS_WITH_SPACE | BrailleInputEvent.DOTS_WITH_BACKSPACE))
            != 0) {
      return false;
    }
    String letter = LatchedKeyModifiers.letterOf(event.getArgument() & 0xFF);
    if (letter == null) {
      return false;
    }
    String key = (LatchedKeyModifiers.isCapital(event.getArgument()) ? "SHIFT+" : "") + letter;
    if (!sandFlyForBrailleDisplay.performCommand(PRESS_KEY_PREFIX + key)) {
      feedbackManager.emitFeedback(FeedbackManager.Type.COMMAND_FAILED);
    }
    return true;
  }

  /**
   * Handles a key on a row after the braille line that shows a following item: it moves focus to
   * that item, or long-presses it.
   */
  /** Runs Open braille notes and Turn item overview on or off. Returns whether it ran one. */
  private boolean handleControllerCommand(BrailleInputEvent event) {
    int command = event.getCommand();
    if (command == BrailleInputEvent.CMD_OPEN_BRAILLE_NOTES) {
      try {
        context.startActivity(
            BrailleNotesActivity.intent(context)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP));
      } catch (ActivityNotFoundException e) {
        feedbackManager.emitFeedback(FeedbackManager.Type.COMMAND_FAILED);
      }
      return true;
    }
    if (command == BrailleInputEvent.CMD_TOGGLE_ITEM_OVERVIEW) {
      boolean on = BrailleUserPreferences.toggleItemOverview(context);
      String feedback =
          context.getString(on ? R.string.bd_item_overview_on : R.string.bd_item_overview_off);
      BrailleCommonSandFlySpeaker.getInstance().speak(feedback, AnnounceType.INTERRUPT);
      return true;
    }
    return false;
  }

  /**
   * Handles a command of item overview: turning it on or off, or a routing key on an item after the
   * focused one, which moves focus to that item or long-presses it.
   */
  private boolean handleOverviewInput(BrailleInputEvent event) {
    int command = event.getCommand();
    if (handleControllerCommand(event)) {
      return true;
    }
    if (command != BrailleInputEvent.CMD_ROUTE
        && command != BrailleInputEvent.CMD_LONG_PRESS_ROUTE) {
      return false;
    }
    if (cellsContentManager.isOverviewFocusedCell(event.getArgument())) {
      return false;
    }
    FollowingItem item = cellsContentManager.getOverviewItemAt(event.getArgument());
    if (item == null || item.node() == null) {
      // A blank cell between items.
      return true;
    }
    if (command == BrailleInputEvent.CMD_LONG_PRESS_ROUTE) {
      return sandFlyForBrailleDisplay.performAction(
          ScreenReaderAction.LONG_CLICK_NODE, item.node());
    }
    return sandFlyForBrailleDisplay.performAction(
        ScreenReaderAction.ACCESSIBILITY_FOCUS, item.node());
  }

  private boolean handleRowInput(BrailleInputEvent event) {
    if (layout == null || !layout.pageMode) {
      return false;
    }
    int command = event.getCommand();
    int row;
    if (command == BrailleInputEvent.CMD_ROUTE_LINE) {
      row = event.getArgument() - 1;
    } else if (command == BrailleInputEvent.CMD_ROUTE
        || command == BrailleInputEvent.CMD_LONG_PRESS_ROUTE) {
      row = layout.rowAfterLine(pagePosition(event.getArgument()));
    } else {
      return false;
    }
    if (row < 0) {
      return false;
    }
    FollowingItem item = cellsContentManager.getItemOnRow(row);
    if (item == null || item.node() == null) {
      return false;
    }
    if (command == BrailleInputEvent.CMD_LONG_PRESS_ROUTE) {
      return sandFlyForBrailleDisplay.performAction(
          ScreenReaderAction.LONG_CLICK_NODE, item.node());
    }
    return sandFlyForBrailleDisplay.performAction(
        ScreenReaderAction.ACCESSIBILITY_FOCUS, item.node());
  }

  /** Most time and items read for the braille workspace's list of screen items. */
  private static final long SCREEN_ITEMS_TIME_MS = 500;

  private static final int MAX_SCREEN_ITEMS = 500;

  /** The items of the window with accessibility focus, in reading order, for the workspace. */
  private BrailleWorkspace.ScreenItems screenItems() {
    List<BrailleWorkspace.ScreenItem> items = new ArrayList<>();
    AccessibilityNodeInfoCompat focused = behaviorFocus.getAccessibilityFocusNode(false);
    AccessibilityNodeInfoCompat start =
        focused != null ? focused : behaviorFocus.getAccessibilityFocusNode(true);
    AccessibilityNodeInfoCompat root =
        start == null ? null : AccessibilityNodeInfoUtils.getRoot(start);
    if (root == null) {
      return new BrailleWorkspace.ScreenItems(items, -1);
    }
    TraversalStrategy traversal =
        TraversalStrategyUtils.getTraversalStrategy(
            root, behaviorFocus.createFocusFinder(), TraversalStrategy.SEARCH_FOCUS_FORWARD);
    long deadline = SystemClock.uptimeMillis() + SCREEN_ITEMS_TIME_MS;
    int focusedIndex = -1;
    AccessibilityNodeInfoCompat current = root;
    if (AccessibilityNodeInfoUtils.FILTER_SHOULD_FOCUS.accept(root)) {
      focusedIndex = addScreenItem(items, root, focused, focusedIndex);
    }
    while (items.size() < MAX_SCREEN_ITEMS && SystemClock.uptimeMillis() < deadline) {
      AccessibilityNodeInfoCompat next =
          PageItems.step(traversal, current, TraversalStrategy.SEARCH_FOCUS_FORWARD);
      // Traversal can come back to where it started, as in a list that wraps.
      if (next == null || next.equals(root) || next.equals(current)) {
        break;
      }
      current = next;
      focusedIndex = addScreenItem(items, current, focused, focusedIndex);
    }
    return new BrailleWorkspace.ScreenItems(items, focusedIndex);
  }

  /** Most nodes of Live Caption's window read for its captions. */
  private static final int MAX_CAPTION_NODES = 200;

  /** The text of the captions in Live Caption's window, or null if it has no window. */
  @Nullable
  private CharSequence liveCaptionText() {
    AccessibilityService service = sandFlyForBrailleDisplay.getAccessibilityService();
    if (service == null) {
      return null;
    }
    List<AccessibilityWindowInfo> windows;
    try {
      windows = service.getWindows();
    } catch (RuntimeException e) {
      return null;
    }
    for (AccessibilityWindowInfo window : windows) {
      AccessibilityNodeInfo root = window.getRoot();
      if (root == null
          || root.getPackageName() == null
          || !BrailleWorkspace.LIVE_CAPTION_PACKAGE.contentEquals(root.getPackageName())) {
        continue;
      }
      StringBuilder text = new StringBuilder();
      ArrayDeque<AccessibilityNodeInfo> nodes = new ArrayDeque<>();
      nodes.push(root);
      int read = 0;
      while (!nodes.isEmpty() && read < MAX_CAPTION_NODES) {
        AccessibilityNodeInfo node = nodes.pop();
        read++;
        CharSequence nodeText = node.getText();
        if (!TextUtils.isEmpty(nodeText) && node.isVisibleToUser()) {
          if (text.length() > 0) {
            text.append(' ');
          }
          text.append(nodeText);
        }
        // Children in reverse, so that they come off the stack in order.
        for (int i = node.getChildCount() - 1; i >= 0; i--) {
          AccessibilityNodeInfo child = node.getChild(i);
          if (child != null) {
            nodes.push(child);
          }
        }
      }
      if (text.length() > 0) {
        return text;
      }
    }
    return null;
  }

  /**
   * The end of {@code text}, from the start of a word, whose braille fits the text cells of the
   * display: the braille line and, on a multi-line display, its rows.
   */
  private CharSequence endThatFits(CharSequence text) {
    int cells = lineEnds.textCells();
    if (layout != null && layout.pageMode) {
      // Rows break at words, so some of their cells stay blank.
      cells += layout.rowsAfterLine * layout.rowWidth * 3 / 4;
    }
    TranslationResult result = translatorManager.getOutputTranslator().translate(text, -1);
    if (result == null || result.cells().size() <= cells) {
      return text;
    }
    List<Integer> textToBraille = result.textToBraillePositions();
    int total = result.cells().size();
    for (int i = 1; i < text.length() && i < textToBraille.size(); i++) {
      boolean wordStart =
          Character.isWhitespace(text.charAt(i - 1)) && !Character.isWhitespace(text.charAt(i));
      if (wordStart && total - textToBraille.get(i) <= cells) {
        return text.subSequence(i, text.length());
      }
    }
    // One word longer than the display: its end.
    int start = text.length();
    while (start > 0 && !Character.isWhitespace(text.charAt(start - 1))) {
      start--;
    }
    return text.subSequence(start, text.length());
  }

  /** Adds an item with text, and returns the index of the focused item. */
  private int addScreenItem(
      List<BrailleWorkspace.ScreenItem> items,
      AccessibilityNodeInfoCompat node,
      @Nullable AccessibilityNodeInfoCompat focused,
      int focusedIndex) {
    CharSequence braille = pageNodeBrailler.brailleNode(node).getText();
    if (TextUtils.isEmpty(braille)) {
      return focusedIndex;
    }
    CharSequence spoken = AccessibilityNodeInfoUtils.getNodeText(node);
    if (focusedIndex < 0 && node.equals(focused)) {
      focusedIndex = items.size();
    }
    items.add(
        new BrailleWorkspace.ScreenItem(
            braille.toString(),
            TextUtils.isEmpty(spoken) ? braille.toString() : spoken.toString(),
            node));
    return focusedIndex;
  }

  /** A row selection key routes to the start of its row. */
  private BrailleInputEvent toLineInput(BrailleInputEvent event) {
    if (event.getCommand() != BrailleInputEvent.CMD_ROUTE_LINE || layout == null) {
      return event;
    }
    int row = event.getArgument();
    int position =
        layout.pageMode && row > 0
            ? lineEnds.textCells() + (row - 1) * layout.rowWidth
            : row * lineEnds.textCells();
    return new BrailleInputEvent(BrailleInputEvent.CMD_ROUTE, position, event.getEventTime());
  }

  /** Runs the command that the user assigned to the keys pressed. */
  private void performAssignedCommand(String target, long eventTime) {
    int command = DisplayKeyOverrides.commandOf(target);
    if (command >= 0) {
      BrailleInputEvent event = new BrailleInputEvent(command, /* argument= */ 0, eventTime);
      if (!handleControllerCommand(event)) {
        eventManager.onMappedInputEvent(event);
      }
      return;
    }
    if (eventManager.stopAutoScrollOrDismissTimedMessage()) {
      return;
    }
    String value = DisplayKeyOverrides.screenReaderValueOf(target);
    if (value == null || !sandFlyForBrailleDisplay.performCommand(value)) {
      feedbackManager.emitFeedback(FeedbackManager.Type.COMMAND_FAILED);
    }
  }

  @Override
  public void onStop() {
    BrailleDisplayLog.v(TAG, "onStop");
    if (brailleWorkspace != null) {
      brailleWorkspace.closeQuietly();
      cellsContentManager.setBrailleWorkspace(false);
    }
    if (OutputMirror.getBrailleSink() == brailleSink) {
      OutputMirror.setBrailleSink(null);
    }
    if (OutputMirror.getBrailleSpeechSink() == brailleSpeechSink) {
      OutputMirror.setBrailleSpeechSink(null);
    }
    updateDisplayActive(/* active= */ false);
    mainHandler.removeCallbacksAndMessages(null);
    DisplayKeyCapture.setDisplayActive(false);
    brailleSharedPrefs().unregisterOnSharedPreferenceChangeListener(hideScreenKeyboardListener);
    if (inputMethodObserverRegistered) {
      context.getContentResolver().unregisterContentObserver(inputMethodObserver);
      inputMethodObserverRegistered = false;
    }
    setScreenKeyboardHidden(false);
    if (isDisplayerReady()) {
      feedbackManager.emitFeedback(FeedbackManager.Type.DISPLAY_DISCONNECTED);
      if (isSomeBrailleCommandUnavailableDialogShowing()) {
        someBrailleCommandUnavailableDialog.dismiss();
      }
      eventManager.onDeactivate();
      overlayDisplay.shutdown();
      cellsContentManager.shutdown();
      graphicArea.stop();
      displayer = null;
      sandFlyForBrailleDisplay.setVoiceFeedback(true);
      if (isBrailleKeyboardActivated()) {
        getBrailleImeForBrailleDisplay().onBrailleDisplayDisconnected();
      }
    }
    if (translatorManager != null) {
      translatorManager.shutdown();
    }
    BrailleDisplayAnalytics.getInstance(context).stopDailyLogging();
  }

  // Whether this controller hid the on-screen keyboard, so that it shows it again only then.
  private boolean screenKeyboardHidden;

  private final SharedPreferences.OnSharedPreferenceChangeListener hideScreenKeyboardListener =
      this::onBraillePreferenceChanged;

  private boolean inputMethodObserverRegistered;

  private final ContentObserver inputMethodObserver =
      new ContentObserver(new Handler(Looper.getMainLooper())) {
        @Override
        public void onChange(boolean selfChange) {
          updateScreenKeyboardShowMode();
        }
      };

  /** Starts the braille line and rows of the layout, with the status cell. */
  private void startCells() {
    statusPosition =
        StatusCell.positionFor(
            BrailleUserPreferences.readStatusCell(context),
            layout,
            displayer.getDeviceProperties().getNumStatusCells());
    lastTextCells = new byte[0];
    lastStatus = 0;
    splitMode =
        layout.lineOnStatusCells ? "off" : BrailleUserPreferences.readSplitBraille(context);
    boolean split = isSplit();
    splitRow = split && layout.pageMode && layout.rowsAfterLine >= 1;
    lineEnds =
        new LineEnds(
            layout.lineCells,
            statusPosition == StatusCell.Position.STATUS_CELLS
                ? StatusCell.Position.OFF
                : statusPosition,
            brailleWorkspace == null || brailleWorkspace.isPinnedLeft(),
            pinnedCells().length,
            split && !splitRow ? layout.lineCells / 2 : 0);
    int textCells = lineEnds.textCells();
    overlayDisplay.start(textCells);
    cellsContentManager.start(
        textCells,
        layout.rowsAfterLine - (splitRow ? 1 : 0),
        layout.rowWidth,
        layout.pageMode,
        layout.steadyCursor);
    if (BrailleUserPreferences.SPLIT_BRAILLE_LIVE_CAPTION.equals(splitMode)) {
      showSplitCaptions();
    }
    if (layout.hasGraphicArea()) {
      cellsContentManager.addOnDisplayContentChangeListener(graphicArea::onContentChanged);
    }
  }

  /** Starts the cells again when the Status cell setting changes, and shows the focus. */
  private void restartCells() {
    if (!isDisplayerReady() || layout == null) {
      return;
    }
    overlayDisplay.shutdown();
    cellsContentManager.shutdown();
    startCells();
    if (isBrailleWorkspaceOpen()) {
      brailleWorkspace.showAgain();
    } else {
      eventManager.onActivate();
    }
  }

  private void onBraillePreferenceChanged(SharedPreferences prefs, String key) {
    if (context
        .getString(io.github.aaron_gh.sandfly.braille.common.R.string.pref_bd_status_cell_key)
        .equals(key)) {
      restartCells();
      return;
    }
    if (context
            .getString(io.github.aaron_gh.sandfly.braille.common.R.string.pref_bd_mute_speech_key)
            .equals(key)
        || context
            .getString(io.github.aaron_gh.sandfly.braille.common.R.string.pref_bd_lock_touch_key)
            .equals(key)) {
      if (isDisplayerReady()) {
        updateDisplayActive(/* active= */ true);
      }
      return;
    }
    if (context
        .getString(io.github.aaron_gh.sandfly.braille.common.R.string.pref_bd_split_braille_key)
        .equals(key)) {
      splitRegion.setText(new BrailleWord(), /* followEnd= */ false);
      updateShowSpeech();
      restartCells();
      return;
    }
    if (context
        .getString(io.github.aaron_gh.sandfly.braille.common.R.string.pref_bd_item_overview_key)
        .equals(key)) {
      // The focused item is shown again, with the items after it that item overview needs.
      if (isDisplayerReady()) {
        eventManager.onActivate();
      }
      return;
    }
    if (context
        .getString(io.github.aaron_gh.sandfly.braille.common.R.string.pref_bd_show_speech_key)
        .equals(key)) {
      updateShowSpeech();
    } else if (context.getString(R.string.pref_key_bd_hide_screen_keyboard).equals(key)) {
      updateScreenKeyboardShowMode();
    } else if (context
        .getString(io.github.aaron_gh.sandfly.braille.common.R.string.pref_bd_graphic_area_key)
        .equals(key)) {
      graphicArea.onSettingChanged();
    }
  }

  private SharedPreferences brailleSharedPrefs() {
    return BrailleUserPreferences.getSharedPreferences(
        context, BrailleUserPreferences.BRAILLE_SHARED_PREFS_FILENAME);
  }

  /**
   * Hides the on-screen keyboard while a display is connected, if Hide the on-screen keyboard is
   * on. The braille keyboard stays shown: typing on the display reaches text fields through it,
   * and Android starts no input view while keyboards are hidden.
   */
  private void updateScreenKeyboardShowMode() {
    setScreenKeyboardHidden(
        displayer != null
            && brailleSharedPrefs()
                .getBoolean(context.getString(R.string.pref_key_bd_hide_screen_keyboard), false)
            && !BrailleCommonUtils.isBrailleKeyboardDefault(context));
  }

  private void setScreenKeyboardHidden(boolean hidden) {
    if (hidden == screenKeyboardHidden) {
      return;
    }
    AccessibilityService service = sandFlyForBrailleDisplay.getAccessibilityService();
    if (service == null) {
      return;
    }
    try {
      boolean changed =
          service
              .getSoftKeyboardController()
              .setShowMode(
                  hidden
                      ? AccessibilityService.SHOW_MODE_HIDDEN
                      : AccessibilityService.SHOW_MODE_AUTO);
      if (changed) {
        screenKeyboardHidden = hidden;
      }
    } catch (RuntimeException e) {
      BrailleDisplayLog.w(TAG, "Cannot change the on-screen keyboard show mode: " + e);
    }
  }

  @Override
  public void onDestroy() {
    onStop();
    translatorManager = null;
    destroyed = true;
  }

  @Override
  public void onReadingControlSettingsChanged(CharSequence readingControlDescription) {
    if (isAvailable()) {
      eventManager.onReadingControlSettingsChanged(readingControlDescription.toString());
    }
  }

  @Override
  public void onReadingControlValueChanged() {
    if (isAvailable()) {
      eventManager.onReadingControlValueChanged();
    }
  }

  /** Returns BrailleDisplayForBrailleIme . */
  public BrailleDisplayForBrailleIme getBrailleDisplayForBrailleIme() {
    return brailleDisplayForBrailleIme;
  }

  /** Switches braille display on or off. */
  public void switchBrailleDisplayOnOrOff() {
    boolean isEnable = !PersistentStorage.isConnectionEnabled(context);
    PersistentStorage.setConnectionEnabled(context, isEnable);
    String feedback =
        context.getString(
            isEnable ? R.string.bd_turn_braille_display_on : R.string.bd_turn_braille_display_off);
    BrailleCommonSandFlySpeaker.getInstance().speak(feedback, AnnounceType.INTERRUPT);
  }

  /** Toggles braille contracted mode. */
  public void toggleBrailleContractedMode() {
    boolean newContractedMode = !BrailleUserPreferences.readContractedMode(context);
    BrailleUserPreferences.writeContractedMode(context, newContractedMode);

    Code currentInputCode = BrailleUserPreferences.readCurrentActiveInputCodeAndCorrect(context);
    Code currentOutputCode = BrailleUserPreferences.readCurrentActiveOutputCodeAndCorrect(context);
    if (currentInputCode.isSupportsContracted(context)) {
      BrailleDisplayAnalytics.getInstance(context)
          .logBrailleInputCodeSetting(currentInputCode, newContractedMode);
    }
    if (currentOutputCode.isSupportsContracted(context)) {
      BrailleDisplayAnalytics.getInstance(context)
          .logBrailleOutputCodeSetting(currentOutputCode, newContractedMode);
    }

    String feedback =
        context.getString(
            newContractedMode
                ? R.string.bd_switch_to_contracted
                : R.string.bd_switch_to_uncontracted);
    BrailleCommonSandFlySpeaker.getInstance().speak(feedback, AnnounceType.INTERRUPT);
    displayTimedMessage(feedback);
  }

  /** How long an explored equation stays on the display without another move. */
  private static final int MATH_DURATION_MS = 10 * 60 * 1000;

  /** Shows an explored equation in the Math braille code, or removes it when both are null. */
  public void showMath(@Nullable CharSequence nemeth, @Nullable CharSequence ueb) {
    if (!behaviorDisplayer.isBrailleDisplayConnected()) {
      return;
    }
    boolean useNemeth = BrailleUserPreferences.readMathCodeIsNemeth(context);
    BrailleExplorerKeys.setNemethShown(useNemeth);
    CharSequence cells = useNemeth ? nemeth : ueb;
    if (cells == null) {
      cellsContentManager.dismissTimedMessage();
      return;
    }
    cellsContentManager.setTimedContent(
        TimedMessager.Type.POPUP, new CellsContent(cells), MATH_DURATION_MS);
  }

  protected void displayTimedMessage(String timedMessage) {
    if (behaviorDisplayer.isBrailleDisplayConnected()) {
      cellsContentManager.setTimedContent(
          TimedMessager.Type.POPUP,
          new CellsContent(timedMessage),
          BrailleUserPreferences.getTimedMessageDurationInMillisecond(
              context, timedMessage.length()));
    }
  }

  /** Toggles braille on screen overlay. */
  public void toggleBrailleOnScreenOverlay() {
    boolean newOnScreenOverlayEnabled = !BrailleUserPreferences.readOnScreenOverlayEnabled(context);
    BrailleUserPreferences.writeOnScreenOverlayEnabled(context, newOnScreenOverlayEnabled);

    String feedback =
        context.getString(
            newOnScreenOverlayEnabled
                ? R.string.bd_turn_braille_on_screen_overlay_on
                : R.string.bd_turn_braille_on_screen_overlay_off);
    BrailleCommonSandFlySpeaker.getInstance().speak(feedback, AnnounceType.INTERRUPT);
    displayTimedMessage(feedback);
  }

  private BrailleImeForBrailleDisplay getBrailleImeForBrailleDisplay() {
    return brailleImeProvider.getBrailleImeForBrailleDisplay();
  }

  private void updateDisplay(ResultForDisplay result) {
    AssembledResult assembledResult =
        new AssembledResult.Builder(translatorManager.getInputTranslator(), result)
            .appendHint(true)
            .appendAction(true)
            .build();
    cellsContentManager.setContent(
        assembledResult.textFieldTextClickableByteRange(),
        assembledResult.holdingsClickableByteRange(),
        assembledResult.actionClickableByteRange(),
        assembledResult.textByteSelection(),
        assembledResult.overlayTranslationResult(),
        result.isMultiLine(),
        result.retranslate());
  }

  private void putAccessibilityFocusOnInputFocus() {
    AccessibilityNodeInfoCompat node =
        sandFlyForBrailleDisplay
            .createFocusFinder()
            .findFocusCompat(AccessibilityNodeInfo.FOCUS_INPUT);
    if (node != null) {
      node.performAction(AccessibilityNodeInfo.ACTION_ACCESSIBILITY_FOCUS);
    }
  }

  private boolean isBrailleKeyboardActivated() {
    return getBrailleImeForBrailleDisplay() != null
        && getBrailleImeForBrailleDisplay().isBrailleKeyboardActivated();
  }

  private boolean isSomeBrailleCommandUnavailableDialogShowing() {
    return someBrailleCommandUnavailableDialog != null
        && someBrailleCommandUnavailableDialog.isShowing();
  }

  /** Returns true if a field suitable for modal editing is focused. */
  private boolean isModalFieldFocused() {
    // Only instances of EditText with both input and accessibility focus
    // should be edited modally.
    AccessibilityNodeInfoCompat accessibilityFocused =
        behaviorFocus.getAccessibilityFocusNode(false);
    if (accessibilityFocused == null) {
      return false;
    }
    return (accessibilityFocused != null
        && accessibilityFocused.isFocused()
        && AccessibilityNodeInfoUtils.nodeMatchesClassByType(accessibilityFocused, EditText.class));
  }

  /** Returns whether to resume braille display when keys run {@code command}. */
  private boolean shouldResumeBrailleDisplay(int command) {
    // In case braille display is too small to show BK in use in a row.
    return command != CMD_NAV_PAN_UP
        && command != CMD_NAV_PAN_DOWN
        && isBrailleKeyboardActivated()
        && suspended.get();
  }

  /** Whether any keyboard is onscreen. */
  public boolean isOnscreenKeyboardActive() {
    return sandFlyForBrailleDisplay.isOnscreenKeyboardActive();
  }

  /** Turns speech off and locks touch while the display is connected, as the settings say. */
  private void updateDisplayActive(boolean active) {
    sandFlyForBrailleDisplay.onBrailleDisplayActive(
        active,
        BrailleUserPreferences.readMuteSpeechWithDisplay(context),
        BrailleUserPreferences.readLockTouchWithDisplay(context));
  }

  private final kotlin.jvm.functions.Function1<CharSequence, kotlin.Unit> brailleSpeechSink =
      text -> {
        mainHandler.post(() -> showSpeech(text));
        return kotlin.Unit.INSTANCE;
      };

  /**
   * Shows what SandFly speaks, or the focused item again, as the setting says, and takes speech
   * for split braille.
   */
  private void updateShowSpeech() {
    boolean show = BrailleUserPreferences.readShowSpeech(context);
    cellsContentManager.setShowSpeech(show);
    boolean splitSpeech =
        BrailleUserPreferences.SPLIT_BRAILLE_SPEECH.equals(
            BrailleUserPreferences.readSplitBraille(context));
    OutputMirror.setBrailleSpeechSink(show || splitSpeech ? brailleSpeechSink : null);
  }

  private void showSpeech(CharSequence text) {
    if (destroyed || !isDisplayerReady() || OutputMirror.getBrailleSpeechSink() != brailleSpeechSink) {
      return;
    }
    if (BrailleUserPreferences.SPLIT_BRAILLE_SPEECH.equals(splitMode)) {
      setSplitText(text, /* followEnd= */ false);
    }
    if (BrailleUserPreferences.readShowSpeech(context)) {
      cellsContentManager.setContent(new CellsContent(text), CellsContentConsumer.Reason.SPEECH);
    }
  }

  private void showMirroredText(CharSequence text) {
    // A display that stopped after the text was posted shows nothing.
    if (!destroyed && isDisplayerReady()) {
      cellsContentManager.setContent(
          new CellsContent(text), CellsContentConsumer.Reason.NAVIGATE_TO_NEW_NODE);
    }
  }

  private boolean isDisplayerReady() {
    return displayer != null && displayer.isDisplayReady();
  }

  private boolean isAvailable() {
    if (destroyed) {
      BrailleDisplayLog.v(TAG, "Don't call after destroy");
      return false;
    }
    if (!isDisplayerReady()) {
      BrailleDisplayLog.w(TAG, "Displayer is not ready yet.");
      return false;
    }
    return true;
  }

  private final BrailleDisplayForBrailleIme brailleDisplayForBrailleIme =
      new BrailleDisplayForBrailleIme() {
        @Override
        public void onImeVisibilityChanged(boolean visible) {
          if (visible && BrailleUserPreferences.readShowNavigationCommandUnavailableTip(context)) {
            if (!isSomeBrailleCommandUnavailableDialogShowing()) {
              someBrailleCommandUnavailableDialog =
                  BraillePreferenceUtils.createDontShowAgainDialog(
                      sandFlyForBrailleDisplay.getAccessibilityService(),
                      context.getString(
                          R.string.bd_notify_navigation_commands_unavailable_dialog_title),
                      context.getString(
                          R.string.bd_notify_navigation_commands_unavailable_dialog_message),
                      (context, checked) ->
                          BrailleUserPreferences.writeShowNavigationCommandUnavailableTip(
                              context, !checked));
              someBrailleCommandUnavailableDialog
                  .getWindow()
                  .setType(WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY);
              if (VERSION.SDK_INT >= VERSION_CODES.P) {
                someBrailleCommandUnavailableDialog.show();
              } else {
                // Directly shows dialog will make Chrome hold the invalid InputConnection in
                // Android <= O lead cannot edit on the Chrome editor. post the action is the
                // workaround for fixing the bug without ag/3372490.
                new Handler().post(() -> someBrailleCommandUnavailableDialog.show());
              }
            }
          } else {
            if (isSomeBrailleCommandUnavailableDialogShowing()) {
              someBrailleCommandUnavailableDialog.dismiss();
            }
          }
        }

        @Override
        public void showOnDisplay(ResultForDisplay resultForDisplay) {
          if (!isDisplayerReady() || isBrailleWorkspaceOpen()) {
            return;
          }
          updateDisplay(resultForDisplay);
        }

        @Override
        public boolean isBrailleDisplayConnectedAndNotSuspended() {
          if (suspended.get()) {
            return false;
          }
          return isDisplayerReady();
        }

        @Override
        public void suspendInFavorOfBrailleKeyboard() {
          BrailleDisplayAnalytics.getInstance(context).logChangeTypingMode(/* toPhysical= */ false);
          suspended.set(true);
        }
      };

  private class CellsContentManagerDotDisplayer implements CellsContentManager.DotDisplayer {
    @Override
    public void displayDots(byte[] patterns, CharSequence text, int[] brailleToTextPositions) {
      if (!isDisplayerReady()) {
        return;
      }
      if (layout != null && layout.lineOnStatusCells) {
        displayer.writeStatusDots(patterns);
      } else {
        showLine(patterns);
      }
      overlayDisplay.displayDots(patterns, text, brailleToTextPositions);
    }

    @Override
    public void displayRows(byte[] cells) {
      if (!isDisplayerReady() || layout == null) {
        return;
      }
      if (layout.pageMode) {
        lastRows = cells;
        writePage();
      } else if (layout.lineOnStatusCells) {
        graphicArea.onRows(cells);
      }
    }

  }

  private class ImeStatusProvider implements CellsContentManager.ImeStatusProvider {

    @Override
    public boolean isImeOpen() {
      return isBrailleKeyboardActivated()
          || (brailleWorkspace != null && brailleWorkspace.isEditing());
    }
  }

  private class OverlayDisplayCallback implements OverlayDisplay.Callback {
    @Override
    public void onInputEvent(BrailleInputEvent inputEvent) {
      onBrailleInputEvent(inputEvent);
    }
  }

  /** Behavior for modes: focus. */
  public class BehaviorFocus {
    public AccessibilityNodeInfoCompat getAccessibilityFocusNode(boolean fallbackOnRoot) {
      return sandFlyForBrailleDisplay.getAccessibilityFocusNode(fallbackOnRoot);
    }

    public FocusFinder createFocusFinder() {
      return sandFlyForBrailleDisplay.createFocusFinder();
    }

    /** Can perform braille key events without keyboard open. */
    public boolean handleBrailleKeyWithoutKeyboardOpen(int keyCode) {
      if (getBrailleImeForBrailleDisplay() != null) {
        // To allow BARD Mobile to receive keyboard shortcuts, whenever the user is typing with a
        // braille display.
        // See BARD Mobile keyboard shortcuts:
        // https://nlsbard.loc.gov/apidocs/BARDMobile.userguide.iOS.1.0.html#BrailleShortcutKeys7.3
        return getBrailleImeForBrailleDisplay().handleBrailleKeyForBARDMobile(keyCode);
      }
      return false;
    }

    /** Returns whether browse mode is enabled. */
    public boolean isBrowseMode() {
      return sandFlyForBrailleDisplay.isBrowseMode();
    }

    /** Returns whether browse mode flag is enabled. */
    public boolean isBrowseModeFlagEnabled() {
      return sandFlyForBrailleDisplay.isBrowseModeFlagEnabled();
    }

    /** Launches TalkBack keyboard settings. */
    public void launchSandFlyKeyboardSettings() {
      sandFlyForBrailleDisplay.launchSandFlyKeyboardSettings();
    }

    /** Returns whether table navigation is enabled. */
    public boolean isTableNavigationEnabled() {
      return sandFlyForBrailleDisplay.isTableNavigationEnabled();
    }
  }

  /** Behavior for modes: ime. */
  public class BehaviorIme {

    /** Whether Braille keyboard is open and accessibility focus on the editor. */
    public boolean acceptInput() {
      return BdController.this.isBrailleKeyboardActivated() && isModalFieldFocused();
    }

    /** Returns Whether keyboard is on screen . */
    public boolean isOnscreenKeyboardActive() {
      return BdController.this.isOnscreenKeyboardActive();
    }

    /** Returns on-screen keyboard name. */
    public CharSequence getOnScreenKeyboardName() {
      return sandFlyForBrailleDisplay.getOnScreenKeyboardName();
    }

    /** Switch the input method to braille keyboard. */
    public boolean switchInputMethodToBrailleKeyboard() {
      return !BrailleCommonUtils.isBrailleKeyboardDefault(context)
          && sandFlyForBrailleDisplay.switchInputMethodToBrailleKeyboard();
    }

    /** Whether Braille keyboard is open. */
    public boolean isBrailleKeyboardActivated() {
      return BdController.this.isBrailleKeyboardActivated();
    }

    /** Whether using braille display as the input channel. */
    public boolean isSuspended() {
      return suspended.get();
    }

    public boolean sendBrailleDots(int dots) {
      BrailleDisplayAnalytics.getInstance(context).logTypingBrailleCharacter(/* count= */ 1);
      byte dotsInByte = (byte) (dots & 0xff);
      return getBrailleImeForBrailleDisplay().sendBrailleDots(new BrailleCharacter(dotsInByte));
    }

    public boolean moveCursor(int toIndex) {
      try {
        Cursor cursor = cellsContentManager.map(toIndex);
        if (cursor.type().equals(Cursor.Type.ACTION)) {
          return getBrailleImeForBrailleDisplay().performImeAction(BrailleImeAction.SUBMIT_TEXT);
        } else if (cursor.type().equals(Cursor.Type.HOLDINGS)) {
          return getBrailleImeForBrailleDisplay().moveHoldingsCursor(cursor.position());
        } else {
          return getBrailleImeForBrailleDisplay().moveTextFieldCursor(cursor.position());
        }
      } catch (ExecutionException e) {
        BrailleDisplayLog.w(TAG, "Move cursor failed.", e);
        return false;
      }
    }

    /** Performs IME actions. */
    public boolean performImeAction(BrailleImeAction action) {
      return getBrailleImeForBrailleDisplay().performImeAction(action);
    }

    /** Switches to next input method. */
    public boolean switchToNextInputMethod() {
      if (isSomeBrailleCommandUnavailableDialogShowing()) {
        someBrailleCommandUnavailableDialog.dismiss();
      }
      if (isBrailleKeyboardActivated()) {
        // Don't call the other one because we still need to well-handle holding.
        return getBrailleImeForBrailleDisplay().performImeAction(BrailleImeAction.SWITCH_KEYBOARD);
      } else if (isOnscreenKeyboardActive()) {
        // Don't switch keyboards when closed. It's the system norm.
        return sandFlyForBrailleDisplay.switchToNextInputMethod();
      }
      return false;
    }

    /** Tells BrailleIme to update the result on a braille display. */
    public void triggerUpdateDisplay() {
      getBrailleImeForBrailleDisplay().updateResultForDisplay();
    }

    /** Performs enter key action. */
    public boolean performEnterKeyAction() {
      return getBrailleImeForBrailleDisplay().commitHoldingsAndPerformEnterKeyAction();
    }

    /** Commits holdings. */
    public void commitHoldings() {
      if (isBrailleKeyboardActivated()) {
        getBrailleImeForBrailleDisplay().commitHoldings();
      }
    }
  }

  /** Behavior for modes: node text. */
  public class BehaviorNodeText {

    /** Returns whether a label can be added for this {@param AccessibilityNodeInfoCompat}. */
    public boolean supportsLabel(AccessibilityNodeInfoCompat node) {
      return sandFlyForBrailleDisplay.supportsLabel(node);
    }

    /** Gets a defined custom label for this {@param AccessibilityNodeInfoCompat}. */
    public CharSequence getCustomLabelText(AccessibilityNodeInfoCompat node) {
      return sandFlyForBrailleDisplay.getCustomLabelText(node);
    }

    /** Gets the custom label that replaces the text of the node, or null. */
    public CharSequence getReplacingLabelText(AccessibilityNodeInfoCompat node) {
      return sandFlyForBrailleDisplay.getReplacingLabelText(node);
    }

    /** Returns whether {@param AccessibilityNodeInfoCompat node} needs a label. */
    public boolean needsLabel(AccessibilityNodeInfoCompat node) {
      return sandFlyForBrailleDisplay.needsLabel(node);
    }

    /**
     * Shows custom label dialog for the {@param AccessibilityNodeInfoCompat node} to add or edit a
     * label.
     */
    public boolean showLabelDialog(CustomLabelAction action, AccessibilityNodeInfoCompat node) {
      return sandFlyForBrailleDisplay.showLabelDialog(action, node);
    }

    /** Returns the collection state. */
    public CollectionState getCollectionState() {
      return sandFlyForBrailleDisplay.getCollectionState();
    }
  }

  /** Behavior for modes: screen reader. */
  public class BehaviorScreenReader {
    public boolean performAction(ScreenReaderAction action, Object... args) {
      return sandFlyForBrailleDisplay.performAction(action, args);
    }

    public boolean getVoiceFeedbackEnabled() {
      return sandFlyForBrailleDisplay.getVoiceFeedbackEnabled();
    }

    public AccessibilityService getAccessibilityService() {
      return sandFlyForBrailleDisplay.getAccessibilityService();
    }
  }

  /** Behavior for modes: navigation. */
  public class BehaviorNavigation {
    /** Pans up to previous line. */
    public boolean panUp() {
      return handlePanUp();
    }

    /** Pans down to next line when auto scroll is enabled. */
    public boolean panDownWhenAutoScrollEnabled() {
      return handlePanDown(/* isAutoScrollEnable= */ true);
    }

    /** Pans down to next line when auto scroll is disabled. */
    public boolean panDownWhenAutoScrollDisabled() {
      return handlePanDown(/* isAutoScrollEnable= */ false);
    }

    private boolean handlePanUp() {
      if (cellsContentManager.isPageMode()) {
        if (cellsContentManager.panUpPage()) {
          return true;
        }
        AccessibilityNodeInfoCompat previousPage = previousPageItem();
        if (previousPage != null
            && sandFlyForBrailleDisplay.performAction(
                ScreenReaderAction.ACCESSIBILITY_FOCUS, previousPage)) {
          return true;
        }
        return sandFlyForBrailleDisplay.performAction(ScreenReaderAction.PREVIOUS_ITEM);
      }
      if (cellsContentManager.panUp()) {
        return true;
      }
      return sandFlyForBrailleDisplay.performAction(ScreenReaderAction.PREVIOUS_ITEM);
    }

    /**
     * The earliest item before the focused one whose page still reaches the focused item, so that a
     * page up shows the items just before the current page.
     */
    @Nullable
    private AccessibilityNodeInfoCompat previousPageItem() {
      AccessibilityNodeInfoCompat focused = behaviorFocus.getAccessibilityFocusNode(false);
      if (focused == null) {
        return null;
      }
      AccessibilityNodeInfoCompat root = AccessibilityNodeInfoUtils.getRoot(focused);
      if (root == null) {
        return null;
      }
      TraversalStrategy traversal =
          TraversalStrategyUtils.getTraversalStrategy(
              root, behaviorFocus.createFocusFinder(), TraversalStrategy.SEARCH_FOCUS_BACKWARD);
      int pageRows = cellsContentManager.getRowsAfterLine() + 1;
      int used = 0;
      AccessibilityNodeInfoCompat target = null;
      AccessibilityNodeInfoCompat current = focused;
      for (int i = 0; i < pageRows; i++) {
        current = PageItems.step(traversal, current, TraversalStrategy.SEARCH_FOCUS_BACKWARD);
        if (current == null) {
          break;
        }
        CharSequence text = pageNodeBrailler.brailleNode(current).getText();
        used += cellsContentManager.countRows(text == null ? "" : text, pageRows);
        if (target != null && used > pageRows) {
          break;
        }
        target = current;
        if (used >= pageRows) {
          break;
        }
      }
      return target;
    }

    private boolean handlePanDown(boolean isAutoScrollEnable) {
      if (isBrailleWorkspaceOpen()) {
        // The workspace ends at the end of its text, not at the next item on the screen.
        return brailleWorkspace.panForward();
      }
      if (cellsContentManager.isPageMode()) {
        if (cellsContentManager.panDownPage()) {
          return true;
        }
        AccessibilityNodeInfoCompat nextPage = cellsContentManager.getNextPageItem();
        if (nextPage != null
            && !(isAutoScrollEnable && isOnscreenKeyboardActive())
            && sandFlyForBrailleDisplay.performAction(
                ScreenReaderAction.ACCESSIBILITY_FOCUS, nextPage)) {
          return true;
        }
      } else if (cellsContentManager.panDown()) {
        return true;
      }
      if (isAutoScrollEnable && isOnscreenKeyboardActive()) {
        return false;
      }
      return sandFlyForBrailleDisplay.performAction(ScreenReaderAction.NEXT_ITEM);
    }
  }

  /** Behavior for modes: displayer. */
  public class BehaviorDisplayer {
    public boolean isBrailleDisplayConnected() {
      return getBrailleDisplayForBrailleIme().isBrailleDisplayConnectedAndNotSuspended();
    }

    public BrailleDisplayProperties getDeviceProperties() {
      return displayer.getDeviceProperties();
    }

    public int getMaxDisplayCells() {
      return layout != null
          ? lineEnds.textCells()
          : displayer.getDeviceProperties().getNumTextCells();
    }

    /** Rows that a pan moves past: more than one on a page-mode display. */
    public int getPageRows() {
      return layout != null && layout.pageMode ? layout.rowsAfterLine + 1 : 1;
    }

    public int getCurrentShowContentLength() {
      return cellsContentManager.getCurrentShowContentLength();
    }

    public void addOnDisplayContentChangeListener(OnDisplayContentChangeListener listener) {
      cellsContentManager.addOnDisplayContentChangeListener(listener);
    }

    public void removeOnDisplayContentChangeListener(OnDisplayContentChangeListener listener) {
      cellsContentManager.removeOnDisplayContentChangeListener(listener);
    }

    public void toggleBrailleContractedMode() {
      BdController.this.toggleBrailleContractedMode();
    }

    public void displayTimedMessage(String timedMessage) {
      BdController.this.displayTimedMessage(timedMessage);
    }

    public void toggleBrailleOnScreenOverlay() {
      BdController.this.toggleBrailleOnScreenOverlay();
    }
  }

  @VisibleForTesting
  void testing_setBehaviorIme(BehaviorIme behaviorIme) {
    this.behaviorIme = behaviorIme;
  }

  @VisibleForTesting
  void testing_setBehaviorDisplayer(BehaviorDisplayer behaviorDisplayer) {
    this.behaviorDisplayer = behaviorDisplayer;
  }

  @VisibleForTesting
  CellsContentManager testing_getCellsContentManager() {
    return cellsContentManager;
  }

  @VisibleForTesting
  void testing_setCellsContentManager(CellsContentManager cellsContentManager) {
    this.cellsContentManager = cellsContentManager;
  }
}
