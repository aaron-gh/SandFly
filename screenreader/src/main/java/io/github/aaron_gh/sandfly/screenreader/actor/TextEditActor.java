/*
 * Copyright (C) 2019 The Android Open Source Project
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

package io.github.aaron_gh.sandfly.screenreader.actor;

import static androidx.core.view.accessibility.AccessibilityNodeInfoCompat.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE;
import static androidx.core.view.accessibility.AccessibilityNodeInfoCompat.ACTION_SET_TEXT;
import static androidx.core.view.accessibility.AccessibilityNodeInfoCompat.FOCUS_INPUT;
import static io.github.aaron_gh.sandfly.screenreader.Feedback.FocusDirection.Action.SELECTION_MODE_OFF;
import static io.github.aaron_gh.sandfly.screenreader.compositor.CompositorUtils.joinCharSequences;
import static io.github.aaron_gh.sandfly.utils.output.FeedbackItem.FLAG_COMMAND_FEEDBACK;
import static io.github.aaron_gh.sandfly.utils.output.FeedbackItem.FLAG_FORCE_FEEDBACK_ALL;
import static io.github.aaron_gh.sandfly.utils.output.FeedbackItem.FLAG_NO_HISTORY;
import static io.github.aaron_gh.sandfly.utils.output.SpeechController.QUEUE_MODE_INTERRUPT;
import static io.github.aaron_gh.sandfly.utils.output.SpeechController.QUEUE_MODE_INTERRUPT_AND_UNINTERRUPTIBLE_BY_NEW_SPEECH;
import static java.lang.Math.abs;
import static java.lang.Math.max;

import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.InputMethod;
import android.content.ClipboardManager;
import android.os.Bundle;
import android.text.Spanned;
import android.text.TextUtils;
import android.util.Pair;
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat;
import io.github.aaron_gh.sandfly.screenreader.Feedback;
import io.github.aaron_gh.sandfly.screenreader.soundthemes.EventSounds;
import io.github.aaron_gh.sandfly.screenreader.Pipeline.FeedbackReturner;
import io.github.aaron_gh.sandfly.screenreader.R;
import io.github.aaron_gh.sandfly.screenreader.actor.DirectionNavigationActor.StateReader;
import io.github.aaron_gh.sandfly.screenreader.compositor.CompositorUtils;
import io.github.aaron_gh.sandfly.screenreader.compositor.DeletedText;
import io.github.aaron_gh.sandfly.screenreader.flags.FeatureFlagReader;
import io.github.aaron_gh.sandfly.utils.AccessibilityNodeInfoUtils;
import io.github.aaron_gh.sandfly.utils.ClipboardHistory;
import io.github.aaron_gh.sandfly.utils.AccessibilityNodeInfoUtils.SpellingSuggestion;
import io.github.aaron_gh.sandfly.utils.FeatureSupport;
import io.github.aaron_gh.sandfly.utils.FocusFinder;
import io.github.aaron_gh.sandfly.utils.PerformActionUtils;
import io.github.aaron_gh.sandfly.utils.Performance.EventId;
import io.github.aaron_gh.sandfly.utils.SpannableUtils;
import io.github.aaron_gh.sandfly.utils.input.TextCursorTracker;
import io.github.aaron_gh.sandfly.utils.output.CopySelection;
import io.github.aaron_gh.sandfly.utils.output.EditTextActionHistory;
import io.github.aaron_gh.sandfly.utils.output.FailoverTextToSpeech.SpeechParam;
import io.github.aaron_gh.sandfly.utils.output.SpeechCleanupUtils;
import io.github.aaron_gh.sandfly.utils.output.SpeechController.SpeakOptions;
import io.github.aaron_gh.sandfly.libraries.utils.log.LogUtils;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.checkerframework.checker.nullness.qual.Nullable;

/** Executes text-manipulation actions on editable or non-editable selectable text views. */
public class TextEditActor {

  /////////////////////////////////////////////////////////////////////////////////////////////
  // Constants

  private static final String TAG = "TextEditActor";

  /**
   * It makes sense to interrupt all the previous utterances generated in the talkback context menu.
   * After the cursor action is performed, it's the most important to notify the user what happens
   * to the edit text.
   */
  private static final SpeakOptions SPEAK_OPTIONS =
      SpeakOptions.create()
          .setQueueMode(QUEUE_MODE_INTERRUPT_AND_UNINTERRUPTIBLE_BY_NEW_SPEECH)
          .setFlags(
              FLAG_NO_HISTORY
                  | FLAG_FORCE_FEEDBACK_ALL
                  | FLAG_COMMAND_FEEDBACK);

  /** Inserted text is said as typed text is: the next speech interrupts it. */
  private static final SpeakOptions INSERTED_TEXT_OPTIONS =
      SpeakOptions.create().setQueueMode(QUEUE_MODE_INTERRUPT).setFlags(FLAG_FORCE_FEEDBACK_ALL);

  ////////////////////////////////////////////////////////////////////////////////////////////////
  // Inner class for actor-state reader

  /** Read-only interface for actor-state data. */
  public class State {

    public int getCurrentCursorPosition() {
      return TextEditActor.this.getCurrentCursorPosition();
    }
  }

  public final TextEditActor.State state = new TextEditActor.State();

  /////////////////////////////////////////////////////////////////////////////////////////////
  // Member variables

  private final AccessibilityService service;
  private final EditTextActionHistory editTextActionHistory;
  private final TextCursorTracker textCursorTracker;
  private final ClipboardManager clipboard;
  private final FocusFinder focusFinder;
  private final DirectionNavigationActor.StateReader stateReader;
  private FeedbackReturner pipeline;

  /////////////////////////////////////////////////////////////////////////////////////////////
  // Construction

  public TextEditActor(
      AccessibilityService service,
      EditTextActionHistory editTextActionHistory,
      TextCursorTracker textCursorTracker,
      StateReader stateReader,
      ClipboardManager clipboard,
      FocusFinder focusFinder) {
    this.service = service;
    this.editTextActionHistory = editTextActionHistory;
    this.textCursorTracker = textCursorTracker;
    this.stateReader = stateReader;
    this.clipboard = clipboard;
    this.focusFinder = focusFinder;
  }

  public void setPipeline(FeedbackReturner pipeline) {
    this.pipeline = pipeline;
  }

  /////////////////////////////////////////////////////////////////////////////////////////////
  // Methods

  /** Gets the current position of the text cursor from the tracker. */
  public int getCurrentCursorPosition() {
    return textCursorTracker.getCurrentCursorPosition();
  }

  /** Executes and announces move cursor to end of edit-text. */
  public boolean cursorToEnd(
      AccessibilityNodeInfoCompat node, boolean stopSelecting, EventId eventId) {
    if (node == null || !AccessibilityNodeInfoUtils.isEditField(node)) {
      return false;
    }

    // Stop selecting.
    if (stopSelecting) {
      pipeline.returnFeedback(eventId, Feedback.focusDirection(SELECTION_MODE_OFF));
    }

    // Move cursor.
    @Nullable CharSequence nodeText = AccessibilityNodeInfoUtils.getText(node);
    boolean result = false;
    if (nodeText != null) {
      result = moveCursor(node, nodeText.length(), eventId);
    }

    CharSequence textSelectedState = "";
    // Append text selected state if available.
    if (stateReader.isSelectionModeActive()) {
      node.refresh();
      CharSequence selectedNodeText =
          CompositorUtils.refineInputText(
              service, AccessibilityNodeInfoUtils.getSelectedNodeText(node));
      textSelectedState =
          TextUtils.isEmpty(selectedNodeText)
              ? ""
              : SpannableUtils.getSpannedFormattedString(
                  service.getString(R.string.template_text_selected), selectedNodeText);
    }

    // Announce cursor movement.
    CharSequence textToSpeak =
        CompositorUtils.joinCharSequences(
            service.getString(R.string.notification_type_end_of_field), textSelectedState);
    pipeline.returnFeedback(eventId, Feedback.speech(textToSpeak, SPEAK_OPTIONS));

    return result;
  }

  /** Executes and announces move cursor to start of edit-text. */
  public boolean cursorToBeginning(
      AccessibilityNodeInfoCompat node, boolean stopSelecting, EventId eventId) {
    if (node == null || !AccessibilityNodeInfoUtils.isEditField(node)) {
      return false;
    }

    // Stop selecting.
    if (stopSelecting) {
      pipeline.returnFeedback(eventId, Feedback.focusDirection(SELECTION_MODE_OFF));
    }

    // Move cursor.
    boolean result = moveCursor(node, 0, eventId);

    CharSequence textSelectedState = "";
    // Append text selected state if available.
    if (stateReader.isSelectionModeActive()) {
      node.refresh();
      CharSequence selectedNodeText =
          CompositorUtils.refineInputText(
              service, AccessibilityNodeInfoUtils.getSelectedNodeText(node));
      textSelectedState =
          TextUtils.isEmpty(selectedNodeText)
              ? ""
              : SpannableUtils.getSpannedFormattedString(
                  service.getString(R.string.template_text_selected), selectedNodeText);
    }

    // Announce cursor movement.
    CharSequence textToSpeak =
        CompositorUtils.joinCharSequences(
            service.getString(R.string.notification_type_beginning_of_field), textSelectedState);
    pipeline.returnFeedback(eventId, Feedback.speech(textToSpeak, SPEAK_OPTIONS));

    return result;
  }

  /** Executes and announces start selecting text in edit-text. */
  public boolean startSelect(AccessibilityNodeInfoCompat node, EventId eventId) {
    // Text the app keeps no selection in is selected for copying, but not passwords.
    if (node == null
        || (!AccessibilityNodeInfoUtils.keepsAppSelection(node) && node.isPassword())) {
      return false;
    }

    // Start selecting.
    pipeline.returnFeedback(eventId, Feedback.selectionModeOn(node));

    // Announce selecting started.
    if (!FeatureFlagReader.enableAlwaysReadSelectionModeStatus(service)) {
      pipeline.returnFeedback(
          eventId,
          Feedback.speech(
              service.getString(R.string.notification_type_selection_mode_on), SPEAK_OPTIONS));
    }

    return true;
  }

  /** Executes and announces end select text in selectable text. Modifies edit history. */
  public boolean endSelect(AccessibilityNodeInfoCompat node, EventId eventId) {
    @Nullable CopySelection copySelection = stateReader.copySelection();
    boolean copying = copySelection != null && copySelection.isActive();
    if (!copying && !AccessibilityNodeInfoUtils.isTextSelectable(node)) {
      return false;
    }

    // The range is a part to copy, which is taken before selection mode is turned off.
    @Nullable CharSequence copied = copying ? copySelection.end() : null;

    // Stop selecting.
    pipeline.returnFeedback(eventId, Feedback.focusDirection(SELECTION_MODE_OFF));

    // Announce selecting stopped.
    if (!FeatureFlagReader.enableAlwaysReadSelectionModeStatus(service)) {
      pipeline.returnFeedback(
          eventId,
          Feedback.speech(
              service.getString(R.string.notification_type_selection_mode_off), SPEAK_OPTIONS));
    }

    @Nullable CharSequence textSelected =
        CompositorUtils.refineInputText(
            service,
            copying
                ? copied
                : AccessibilityNodeInfoUtils.subsequenceSafe(
                    AccessibilityNodeInfoUtils.getText(node),
                    node.getTextSelectionStart(),
                    node.getTextSelectionEnd()));
    CharSequence textToSpeak =
        TextUtils.isEmpty(textSelected)
            ? service.getString(R.string.template_no_text_selected)
            : SpannableUtils.getSpannedFormattedString(
                service.getString(R.string.template_announce_selected_text),
                SpeechCleanupUtils.shortenLongTextFeedback(service, textSelected));
    // Uses another speak options not to interrupt previous speech.
    SpeakOptions speakOptions =
        SpeakOptions.create()
            .setFlags(
                FLAG_FORCE_FEEDBACK_ALL);
    pipeline.returnFeedback(eventId, Feedback.speech(textToSpeak, speakOptions));

    return true;
  }

  /** Executes and announces the first segment / word of the node. */
  public boolean selectSegment(AccessibilityNodeInfoCompat node, EventId eventId) {
    if (!AccessibilityNodeInfoUtils.isTextSelectable(node)) {
      return false;
    }

    CharSequence nodeText = AccessibilityNodeInfoUtils.getText(node);
    String nodeTextInString;
    if (TextUtils.isEmpty(nodeText)) {
      nodeText = "";
      nodeTextInString = "";
    } else {
      nodeTextInString = nodeText.toString();
    }
    int endingIndexOfFirstSegment = getEndingIndexOfFirstSegment(nodeTextInString);
    if (endingIndexOfFirstSegment == -1) {
      return false;
    }

    final Bundle args = new Bundle();
    args.putInt(AccessibilityNodeInfoCompat.ACTION_ARGUMENT_SELECTION_START_INT, /* value= */ 0);
    args.putInt(
        AccessibilityNodeInfoCompat.ACTION_ARGUMENT_SELECTION_END_INT, endingIndexOfFirstSegment);
    if (!PerformActionUtils.performAction(
        node, AccessibilityNodeInfoCompat.ACTION_SET_SELECTION, args, eventId)) {
      return false;
    }

    // Announce selected.
    CharSequence selectedText =
        CompositorUtils.refineInputText(
            service, nodeText.subSequence(0, endingIndexOfFirstSegment));
    CharSequence textToSpeak =
        SpannableUtils.getSpannedFormattedString(
            service.getString(R.string.template_announce_selected_text),
            SpeechCleanupUtils.shortenLongTextFeedback(service, selectedText));
    pipeline.returnFeedback(eventId, Feedback.speech(textToSpeak, SPEAK_OPTIONS));

    return true;
  }

  /** Executes and announces select-all text in selectable. Modifies edit history. */
  public boolean selectAll(AccessibilityNodeInfoCompat node, EventId eventId) {
    if (!AccessibilityNodeInfoUtils.keepsAppSelection(node)) {
      return selectAllCopying(node, eventId);
    }

    @Nullable CharSequence nodeText = AccessibilityNodeInfoUtils.getText(node);
    if (TextUtils.isEmpty(nodeText)) {
      return false;
    }

    editTextActionHistory.beforeSelectAll();
    boolean result = false;
    // The input connection belongs to the field with input focus, which may be another one.
    if (FeatureSupport.supportInputConnectionByA11yService() && node.isFocused()) {
      result = performSelectText(0, nodeText.length());
      if (result && !stateReader.isSelectionModeActive()) {
        pipeline.returnFeedback(eventId, Feedback.selectionModeOn(node));
      }
    }
    if (!result) {
      // Execute select-all on target node.
      final Bundle args = new Bundle();
      args.putInt(AccessibilityNodeInfoCompat.ACTION_ARGUMENT_SELECTION_START_INT, 0);
      args.putInt(AccessibilityNodeInfoCompat.ACTION_ARGUMENT_SELECTION_END_INT, nodeText.length());
      result =
          PerformActionUtils.performAction(
              node, AccessibilityNodeInfoCompat.ACTION_SET_SELECTION, args, eventId);
      if (!result) {
        return false;
      }
    }
    editTextActionHistory.afterSelectAll();

    // Announce selected.
    CharSequence selectedText =
        CompositorUtils.refineInputText(service, AccessibilityNodeInfoUtils.getText(node));
    CharSequence textToSpeak =
        SpannableUtils.getSpannedFormattedString(
            service.getString(R.string.template_announce_selected_text),
            SpeechCleanupUtils.shortenLongTextFeedback(service, selectedText));
    pipeline.returnFeedback(eventId, Feedback.speech(textToSpeak, SPEAK_OPTIONS));
    return true;
  }

  /** Selects all the text of an item that the app keeps no selection in, to copy it. */
  private boolean selectAllCopying(@Nullable AccessibilityNodeInfoCompat node, EventId eventId) {
    if (node == null) {
      return false;
    }
    // Locks the node, which may not be the one that copying mode started on.
    pipeline.returnFeedback(eventId, Feedback.selectionModeOn(node));
    CharSequence selected = stateReader.selectAllForCopy(node);
    if (TextUtils.isEmpty(selected)) {
      pipeline.returnFeedback(eventId, Feedback.focusDirection(SELECTION_MODE_OFF));
      pipeline.returnFeedback(
          eventId, Feedback.speech(service.getString(R.string.not_selectable), SPEAK_OPTIONS));
      return false;
    }
    pipeline.returnFeedback(
        eventId,
        Feedback.speech(
            SpannableUtils.getSpannedFormattedString(
                service.getString(R.string.template_announce_selected_text),
                SpeechCleanupUtils.shortenLongTextFeedback(
                    service, CompositorUtils.refineInputText(service, selected))),
            SPEAK_OPTIONS));
    return true;
  }

  /** Whether the app has text selected in {@code node}, which Copy copies. */
  private static boolean hasAppSelection(AccessibilityNodeInfoCompat node) {
    return AccessibilityNodeInfoUtils.keepsAppSelection(node)
        && !TextUtils.isEmpty(AccessibilityNodeInfoUtils.getSelectedNodeText(node));
  }

  /** Copies the text selected in copying mode: all the parts, and the range that is open. */
  private boolean copySelected(EventId eventId) {
    CopySelection copySelection = stateReader.copySelection();
    CharSequence selected = copySelection.allText();
    if (!ClipboardHistory.copy(service, selected)) {
      return false;
    }
    EventSounds.playEdit(R.id.text_copied);
    copySelection.clear();
    pipeline.returnFeedback(eventId, Feedback.focusDirection(SELECTION_MODE_OFF));
    pipeline.returnFeedback(
        eventId,
        Feedback.speech(
            SpannableUtils.getSpannedFormattedString(
                service.getString(R.string.template_text_copied),
                SpeechCleanupUtils.shortenLongTextFeedback(
                    service, CompositorUtils.refineInputText(service, selected))),
            SPEAK_OPTIONS));
    return true;
  }

  /**
   * Drops the text selected in copying mode and ends copying mode, or else collapses the app's
   * selection in {@code node} at its end and ends selection mode.
   */
  public boolean clearSelected(@Nullable AccessibilityNodeInfoCompat node, EventId eventId) {
    @Nullable CopySelection copySelection = stateReader.copySelection();
    if (copySelection != null && (copySelection.hasContent() || copySelection.isActive())) {
      copySelection.clear();
      pipeline.returnFeedback(eventId, Feedback.focusDirection(SELECTION_MODE_OFF));
      pipeline.returnFeedback(
          eventId,
          Feedback.speech(
              service.getString(R.string.notification_type_selection_cleared), SPEAK_OPTIONS));
      return true;
    }
    return clearAppSelection(node, stateReader.isSelectionModeActive(), eventId);
  }

  /**
   * Ends selection mode and collapses the selection the app keeps in {@code node} at the end of
   * the selection. Returns false when there is no selection and selection mode is off.
   */
  boolean clearAppSelection(
      @Nullable AccessibilityNodeInfoCompat node, boolean selectionModeActive, EventId eventId) {
    if (node == null || !AccessibilityNodeInfoUtils.keepsAppSelection(node)) {
      return false;
    }
    node.refresh();
    int start = node.getTextSelectionStart();
    int end = node.getTextSelectionEnd();
    boolean hasSelection = start >= 0 && end >= 0 && start != end;
    if (!hasSelection && !selectionModeActive) {
      return false;
    }
    // Selection mode ends first, so the cursor move below does not extend the selection.
    if (selectionModeActive) {
      pipeline.returnFeedback(eventId, Feedback.focusDirection(SELECTION_MODE_OFF));
    }
    boolean result = true;
    if (hasSelection) {
      int cursor = max(start, end);
      if (AccessibilityNodeInfoUtils.isEditField(node)) {
        result = moveCursor(node, cursor, eventId);
      } else {
        Bundle args = new Bundle();
        args.putInt(AccessibilityNodeInfoCompat.ACTION_ARGUMENT_SELECTION_START_INT, cursor);
        args.putInt(AccessibilityNodeInfoCompat.ACTION_ARGUMENT_SELECTION_END_INT, cursor);
        result =
            PerformActionUtils.performAction(
                node, AccessibilityNodeInfoCompat.ACTION_SET_SELECTION, args, eventId);
      }
      if (!result) {
        LogUtils.d(TAG, "clearAppSelection: collapsing the selection failed");
      }
    }
    if (hasSelection && result) {
      pipeline.returnFeedback(
          eventId,
          Feedback.speech(
              service.getString(R.string.notification_type_selection_cleared), SPEAK_OPTIONS));
    } else if (selectionModeActive) {
      pipeline.returnFeedback(
          eventId,
          Feedback.speech(
              service.getString(R.string.notification_type_selection_mode_off), SPEAK_OPTIONS));
    }
    return result;
  }

  /**
   * Executes and announces copy text. If the node is edit-text or has selectable text, it would
   * copy the selected text or it would copy the first non-empty node text within the root node.
   */
  public boolean copy(@Nullable AccessibilityNodeInfoCompat node, EventId eventId) {
    @Nullable CopySelection copySelection = stateReader.copySelection();
    // Text kept from copying mode is copied, unless the user is copying the app's own selection.
    // It is copied when nothing has focus, as it may have been kept in another window or app.
    if (copySelection != null
        && copySelection.hasContent()
        && (node == null
            || copySelection.isActive()
            || !hasAppSelection(node))) {
      return copySelected(eventId);
    }
    if (node == null) {
      pipeline.returnFeedback(
          eventId,
          Feedback.speech(service.getString(R.string.cannot_copy_feedback), SPEAK_OPTIONS));
      return false;
    }

    boolean result = false;
    @Nullable CharSequence copyData = null;
    // TODO: use the existing tree-traversal to collect the node text within the root
    // node
    @Nullable CharSequence nodeText = AccessibilityNodeInfoUtils.getNodeText(node);
    @Nullable CharSequence selectedNodeText = AccessibilityNodeInfoUtils.getSelectedNodeText(node);
    // Perform copy action on target node. If the selection is not set, the primary clip will be
    // the node text.
    if (AccessibilityNodeInfoUtils.isTextSelectable(node) && !TextUtils.isEmpty(selectedNodeText)) {
      copyData = selectedNodeText;
      result =
          PerformActionUtils.performAction(node, AccessibilityNodeInfoCompat.ACTION_COPY, eventId);
    } else {
      copyData = TextUtils.isEmpty(nodeText) ? childrenText(node) : nodeText;
      result = ClipboardHistory.copy(service, copyData);
    }
    turnOffSelectionMode(node, eventId, /* clearSelection= */ true);
    if (result) {
      EventSounds.playEdit(R.id.text_copied);
    }
    CharSequence copiedText = CompositorUtils.refineInputText(service, copyData);
    CharSequence textToSpeak =
        copyData == null
            ? service.getString(R.string.cannot_copy_feedback)
            : SpannableUtils.getSpannedFormattedString(
                service.getString(R.string.template_text_copied), copiedText);
    pipeline.returnFeedback(eventId, Feedback.speech(textToSpeak, SPEAK_OPTIONS));
    return result;
  }

  /**
   * Adds {@code added}, such as the last spoken phrase, to the end of the clipboard's text, on a new
   * line, and says what was added. Returns false when there is no text.
   */
  public boolean appendText(@Nullable CharSequence added, EventId eventId) {
    if (TextUtils.isEmpty(added)) {
      return false;
    }
    ClipboardHistory.append(service, added);
    speakAdded(added, eventId);
    return true;
  }

  private void speakAdded(CharSequence added, EventId eventId) {
    pipeline.returnFeedback(
        eventId,
        Feedback.speech(
            SpannableUtils.getSpannedFormattedString(
                service.getString(R.string.template_text_added_to_clipboard),
                SpeechCleanupUtils.shortenLongTextFeedback(
                    service, CompositorUtils.refineInputText(service, added))),
            SPEAK_OPTIONS));
  }

  /**
   * Adds the text Copy would copy from {@code node} to the end of the clipboard's text, on a new
   * line, and says what was added.
   */
  public boolean appendCopy(@Nullable AccessibilityNodeInfoCompat node, EventId eventId) {
    @Nullable CopySelection copySelection = stateReader.copySelection();
    @Nullable CharSequence added = null;
    boolean fromCopySelection = false;
    if (copySelection != null
        && copySelection.hasContent()
        && (node == null || copySelection.isActive() || !hasAppSelection(node))) {
      added = copySelection.allText();
      fromCopySelection = true;
    } else if (node != null && !node.isPassword()) {
      @Nullable CharSequence selected = AccessibilityNodeInfoUtils.getSelectedNodeText(node);
      added =
          AccessibilityNodeInfoUtils.isTextSelectable(node) && !TextUtils.isEmpty(selected)
              ? selected
              : AccessibilityNodeInfoUtils.getNodeText(node);
      if (TextUtils.isEmpty(added)) {
        added = childrenText(node);
      }
    }
    if (TextUtils.isEmpty(added)) {
      pipeline.returnFeedback(
          eventId,
          Feedback.speech(service.getString(R.string.cannot_copy_feedback), SPEAK_OPTIONS));
      return false;
    }
    ClipboardHistory.append(service, added);
    if (fromCopySelection) {
      copySelection.clear();
      pipeline.returnFeedback(eventId, Feedback.focusDirection(SELECTION_MODE_OFF));
    } else if (node != null) {
      turnOffSelectionMode(node, eventId, /* clearSelection= */ true);
    }
    speakAdded(added, eventId);
    return true;
  }

  // How many items childrenText looks through, so that a whole list isn't walked.
  private static final int MAX_CHILDREN_TEXT_NODES = 50;

  /**
   * The texts of the items inside {@code node}, such as the title and summary of a row that has no
   * text of its own, one per line, or null if there are none.
   */
  static @Nullable CharSequence childrenText(AccessibilityNodeInfoCompat node) {
    List<CharSequence> texts = new ArrayList<>();
    ArrayDeque<AccessibilityNodeInfoCompat> pending = new ArrayDeque<>();
    for (int i = 0; i < node.getChildCount(); i++) {
      AccessibilityNodeInfoCompat child = node.getChild(i);
      if (child != null) {
        pending.add(child);
      }
    }
    int visited = 0;
    while (!pending.isEmpty() && visited++ < MAX_CHILDREN_TEXT_NODES) {
      AccessibilityNodeInfoCompat child = pending.removeFirst();
      if (!child.isVisibleToUser() || child.isPassword()) {
        continue;
      }
      CharSequence text = AccessibilityNodeInfoUtils.getNodeText(child);
      if (!TextUtils.isEmpty(text)) {
        texts.add(text);
        continue;
      }
      // Depth first, so that the texts stay in reading order.
      for (int i = child.getChildCount() - 1; i >= 0; i--) {
        AccessibilityNodeInfoCompat grandchild = child.getChild(i);
        if (grandchild != null) {
          pending.addFirst(grandchild);
        }
      }
    }
    return texts.isEmpty() ? null : TextUtils.join("\n", texts);
  }

  /** Executes and announces cut text in edit-text. Modifies edit history. */
  public boolean cut(AccessibilityNodeInfoCompat node, EventId eventId) {
    if (node == null || !AccessibilityNodeInfoUtils.isEditField(node)) {
      return false;
    }

    // Saved the selected text before performing the CUT action.
    CharSequence cutData = AccessibilityNodeInfoUtils.getSelectedNodeText(node);

    editTextActionHistory.beforeCut();
    boolean result =
        PerformActionUtils.performAction(node, AccessibilityNodeInfoCompat.ACTION_CUT, eventId);
    turnOffSelectionMode(node, eventId, /* clearSelection= */ false);
    editTextActionHistory.afterCut();
    if (result) {
      EventSounds.playEdit(R.id.text_cut);
    }
    boolean textCleared =
        abs(node.getTextSelectionEnd() - node.getTextSelectionStart())
                - (TextUtils.isEmpty(node.getText()) ? 0 : node.getText().length())
            == 0;
    CharSequence cutText = CompositorUtils.refineInputText(service, cutData);
    CharSequence cutFeedback =
        SpannableUtils.getSpannedFormattedString(
            service.getString(R.string.template_text_cut), cutText);
    CharSequence textToSpeak =
        !TextUtils.isEmpty(cutText)
            ? textCleared
                ? joinCharSequences(cutFeedback, service.getString(R.string.value_text_cleared))
                : cutFeedback
            : service.getString(R.string.cannot_cut_feedback);
    pipeline.returnFeedback(eventId, Feedback.speech(textToSpeak, SPEAK_OPTIONS));
    return result;
  }

  /**
   * Removes all text from edit-text and says "Cleared text"; an empty field or a field that can't be
   * set plays the end sound.
   */
  public boolean clearText(AccessibilityNodeInfoCompat node, EventId eventId) {
    if (node == null || !AccessibilityNodeInfoUtils.isEditField(node)) {
      return false;
    }
    boolean empty =
        node.isShowingHintText() || TextUtils.isEmpty(AccessibilityNodeInfoUtils.getText(node));
    boolean result = false;
    if (!empty) {
      turnOffSelectionMode(node, eventId, /* clearSelection= */ false);
      Bundle arguments = new Bundle();
      arguments.putCharSequence(ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE, "");
      // The app's text change, if it sends one, isn't announced again.
      editTextActionHistory.beforeClearText();
      result = PerformActionUtils.performAction(node, ACTION_SET_TEXT, arguments, eventId);
      editTextActionHistory.afterClearText();
    }
    if (result) {
      EventSounds.playEdit(R.id.text_deleted);
      pipeline.returnFeedback(
          eventId,
          Feedback.speech(service.getString(R.string.value_text_cleared), SPEAK_OPTIONS));
    } else {
      pipeline.returnFeedback(eventId, Feedback.sound(R.raw.complete));
    }
    return result;
  }

  /** Executes and announces delete text in edit-text. Modifies edit history. */
  public boolean delete(AccessibilityNodeInfoCompat node, EventId eventId) {
    if (node == null || !AccessibilityNodeInfoUtils.isEditField(node)) {
      return false;
    }

    @Nullable CharSequence nodeText = AccessibilityNodeInfoUtils.getNodeText(node);
    @Nullable CharSequence selectedText = AccessibilityNodeInfoUtils.getSelectedNodeText(node);
    if (TextUtils.isEmpty(nodeText) || TextUtils.isEmpty(selectedText)) {
      pipeline.returnFeedback(
          eventId,
          Feedback.speech(service.getString(R.string.cannot_delete_feedback), SPEAK_OPTIONS));
      return false;
    }

    // Set updated text.
    Pair<Integer, Integer> selectionIndexes =
        AccessibilityNodeInfoUtils.getSelectionIndexesSafe(node);
    int selectionStart = selectionIndexes.first;
    int selectionEnd = selectionIndexes.second;
    CharSequence textUpdated =
        TextUtils.concat(
            nodeText.subSequence(0, selectionStart),
            nodeText.subSequence(selectionEnd, nodeText.length()));
    Bundle arguments = new Bundle();
    arguments.putCharSequence(ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE, textUpdated.toString());
    // Setting the text places the cursor at the start and then the end of the field, and the
    // cursor move below takes it back; none of these are read as cursor moves. The removed text is
    // said below, so the app's own text change isn't.
    editTextActionHistory.beforeSetText();
    editTextActionHistory.beforeSpokenEdit();
    boolean result = PerformActionUtils.performAction(node, ACTION_SET_TEXT, arguments, eventId);
    // Move cursor to start of deleted text.
    boolean moved = result && moveCursor(node, selectionStart, eventId);
    editTextActionHistory.afterSetText();
    editTextActionHistory.afterSpokenEdit();
    if (!result) {
      return false;
    }
    EventSounds.playEdit(R.id.text_deleted);

    speakDeleted(CompositorUtils.refineInputText(service, selectedText), eventId);
    return moved;
  }

  /**
   * Says {@code deleted}, the text just deleted: at a lower pitch with Use pitch changes on,
   * otherwise as "deleted text".
   */
  private void speakDeleted(CharSequence deleted, EventId eventId) {
    boolean pitchChanges = DeletedText.usesPitchChanges(service);
    SpeakOptions options = SPEAK_OPTIONS;
    if (pitchChanges) {
      Bundle params = new Bundle();
      params.putFloat(SpeechParam.PITCH, DeletedText.PITCH);
      options = SPEAK_OPTIONS.copy().setSpeechParams(params);
    }
    pipeline.returnFeedback(
        eventId, Feedback.speech(DeletedText.text(service, deleted, pitchChanges), options));
  }

  /**
   * Moves the cursor of edit-text to {@code cursorIndex}, without the move being read as a cursor
   * move, and says {@code passed}, the text the cursor passed over. Not in password fields.
   */
  public boolean moveCursorOverText(
      @Nullable AccessibilityNodeInfoCompat node,
      int cursorIndex,
      @Nullable CharSequence passed,
      EventId eventId) {
    if (node == null || !AccessibilityNodeInfoUtils.isEditField(node) || node.isPassword()) {
      return false;
    }
    editTextActionHistory.beforeSetText();
    boolean moved = moveCursor(node, cursorIndex, eventId);
    editTextActionHistory.afterSetText();
    if (!moved) {
      return false;
    }
    CharSequence spoken = CompositorUtils.refineInputText(service, passed);
    if (!TextUtils.isEmpty(spoken)) {
      pipeline.returnFeedback(
          eventId,
          Feedback.speech(
              SpeechCleanupUtils.shortenLongTextFeedback(service, spoken), SPEAK_OPTIONS));
    }
    return true;
  }

  /**
   * Selects {@code start} to {@code end} in edit-text, without the selection change being read,
   * and says the selected text. Not in password fields.
   */
  /**
   * Sets the selection of {@code node} from {@code start} to {@code end}, keeping {@code start} as
   * the anchor, and says nothing. A field's own moves extend from the end that is not the anchor,
   * so which end of the selection is the anchor is where its next move goes.
   */
  public boolean setSelection(
      @Nullable AccessibilityNodeInfoCompat node, int start, int end, EventId eventId) {
    if (node == null || node.isPassword()) {
      return false;
    }
    if (setSelectionThroughInputConnection(start, end)) {
      return true;
    }
    return setSelectionQuietly(node, start, end, eventId);
  }

  /**
   * Sets the selection through the input connection, which keeps which end of it is the anchor. It
   * is only there from Android 13, where an accessibility service has one.
   */
  private boolean setSelectionThroughInputConnection(int start, int end) {
    if (!FeatureSupport.supportInputConnectionByA11yService()) {
      return false;
    }
    InputMethod inputMethod = service.getInputMethod();
    if (inputMethod == null) {
      return false;
    }
    InputMethod.AccessibilityInputConnection inputConnection =
        inputMethod.getCurrentInputConnection();
    if (inputConnection == null) {
      return false;
    }
    inputConnection.setSelection(start, end);
    return true;
  }

  public boolean selectRange(
      @Nullable AccessibilityNodeInfoCompat node, int start, int end, EventId eventId) {
    @Nullable CharSequence range = rangeText(node, start, end);
    if (range == null || !setSelectionQuietly(node, start, end, eventId)) {
      return false;
    }
    pipeline.returnFeedback(
        eventId,
        Feedback.speech(
            SpannableUtils.getSpannedFormattedString(
                service.getString(R.string.template_announce_selected_text),
                SpeechCleanupUtils.shortenLongTextFeedback(
                    service, CompositorUtils.refineInputText(service, range))),
            SPEAK_OPTIONS));
    return true;
  }

  /**
   * Copies {@code start} to {@code end} of edit-text, leaving the cursor and selection as they
   * are, and says the copied text, as Copy does. Not in password fields.
   */
  public boolean copyRange(
      @Nullable AccessibilityNodeInfoCompat node, int start, int end, EventId eventId) {
    @Nullable CharSequence range = rangeText(node, start, end);
    if (range == null || !ClipboardHistory.copy(service, range.toString())) {
      return false;
    }
    EventSounds.playEdit(R.id.text_copied);
    pipeline.returnFeedback(
        eventId,
        Feedback.speech(
            SpannableUtils.getSpannedFormattedString(
                service.getString(R.string.template_text_copied),
                SpeechCleanupUtils.shortenLongTextFeedback(
                    service, CompositorUtils.refineInputText(service, range))),
            SPEAK_OPTIONS));
    return true;
  }

  /**
   * Selects {@code start} to {@code end} of edit-text without the selection change being read, and
   * cuts it as Cut does. Not in password fields.
   */
  public boolean cutRange(
      @Nullable AccessibilityNodeInfoCompat node, int start, int end, EventId eventId) {
    if (rangeText(node, start, end) == null || !setSelectionQuietly(node, start, end, eventId)) {
      return false;
    }
    node.refresh();
    return cut(node, eventId);
  }

  /**
   * Deletes {@code start} to {@code end} of edit-text, puts the cursor where it was, and says the
   * deleted text, as Delete does. The range is taken out of the text as it is, rather than selected
   * first, since an app can report the new selection after the node is read again. Not in password
   * fields.
   */
  public boolean deleteRange(
      @Nullable AccessibilityNodeInfoCompat node, int start, int end, EventId eventId) {
    @Nullable CharSequence range = rangeText(node, start, end);
    @Nullable CharSequence text = node == null ? null : AccessibilityNodeInfoUtils.getText(node);
    if (range == null || text == null) {
      return false;
    }
    Bundle arguments = new Bundle();
    arguments.putCharSequence(
        ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE,
        TextUtils.concat(text.subSequence(0, start), text.subSequence(end, text.length()))
            .toString());
    editTextActionHistory.beforeSetText();
    editTextActionHistory.beforeSpokenEdit();
    boolean result = PerformActionUtils.performAction(node, ACTION_SET_TEXT, arguments, eventId);
    // The text is deleted even when the app doesn't take the cursor move.
    if (result && !moveCursor(node, start, eventId)) {
      LogUtils.d(TAG, "deleteRange: moving the cursor to %d failed", start);
    }
    editTextActionHistory.afterSetText();
    editTextActionHistory.afterSpokenEdit();
    if (!result) {
      return false;
    }
    EventSounds.playEdit(R.id.text_deleted);
    speakDeleted(
        SpeechCleanupUtils.shortenLongTextFeedback(
            service, CompositorUtils.refineInputText(service, range)),
        eventId);
    return true;
  }

  /**
   * Makes {@code text} the whole text of edit-text and places the cursor at {@code cursorIndex},
   * without reading either change. Not in password fields.
   */
  public boolean setText(
      @Nullable AccessibilityNodeInfoCompat node,
      @Nullable CharSequence text,
      int cursorIndex,
      EventId eventId) {
    if (text == null || !AccessibilityNodeInfoUtils.isEditField(node) || node.isPassword()) {
      return false;
    }
    turnOffSelectionMode(node, eventId, /* clearSelection= */ false);
    Bundle arguments = new Bundle();
    arguments.putCharSequence(ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE, text.toString());
    editTextActionHistory.beforeSetText();
    editTextActionHistory.beforeSpokenEdit();
    boolean result = PerformActionUtils.performAction(node, ACTION_SET_TEXT, arguments, eventId);
    // The text is set even when the app doesn't take the cursor move.
    if (result && node.refresh() && !moveCursor(node, cursorIndex, eventId)) {
      LogUtils.d(TAG, "setText: moving the cursor to %d failed", cursorIndex);
    }
    editTextActionHistory.afterSetText();
    editTextActionHistory.afterSpokenEdit();
    return result;
  }

  /**
   * The text from {@code start} to {@code end} of edit-text, or null when the range isn't in its
   * text, is empty, or the field is a password field.
   */
  private static @Nullable CharSequence rangeText(
      @Nullable AccessibilityNodeInfoCompat node, int start, int end) {
    if (node == null || !AccessibilityNodeInfoUtils.isEditField(node) || node.isPassword()) {
      return null;
    }
    @Nullable CharSequence text = AccessibilityNodeInfoUtils.getText(node);
    if (text == null || start < 0 || end > text.length() || start >= end) {
      return null;
    }
    return text.subSequence(start, end);
  }

  /**
   * Sets the selection of {@code node} to {@code start} to {@code end}. The selection change is
   * part of the action, as setting text is, so it isn't read.
   */
  private boolean setSelectionQuietly(
      AccessibilityNodeInfoCompat node, int start, int end, EventId eventId) {
    Bundle args = new Bundle();
    args.putInt(AccessibilityNodeInfoCompat.ACTION_ARGUMENT_SELECTION_START_INT, start);
    args.putInt(AccessibilityNodeInfoCompat.ACTION_ARGUMENT_SELECTION_END_INT, end);
    editTextActionHistory.beforeSetText();
    boolean result =
        PerformActionUtils.performAction(
            node, AccessibilityNodeInfoCompat.ACTION_SET_SELECTION, args, eventId);
    editTextActionHistory.afterSetText();
    if (!result) {
      LogUtils.d(TAG, "setSelectionQuietly: setting the selection failed");
    }
    return result;
  }

  /** Executes and announces paste text in edit-text. Modifies edit history. */
  public boolean paste(AccessibilityNodeInfoCompat node, EventId eventId) {
    if (node == null || !AccessibilityNodeInfoUtils.isEditField(node)) {
      return false;
    }

    AccessibilityNodeInfoCompat a11yFocusedNode = focusFinder.findAccessibilityFocus();
    // When input focus and a11y focus is not on the same editable node, move the input focus to
    // a11y focused node to let paste can perform correctly.
    if (a11yFocusedNode != null && a11yFocusedNode.isEditable() && node != a11yFocusedNode) {
      a11yFocusedNode.performAction(FOCUS_INPUT);
      node = a11yFocusedNode;
    } else if (!node.isFocused()) {
      // An edit box that has only accessibility focus can't read the clipboard, so Paste fails.
      node.performAction(FOCUS_INPUT);
    }
    node.refresh();
    editTextActionHistory.beforePaste();
    boolean result =
        PerformActionUtils.performAction(node, AccessibilityNodeInfoCompat.ACTION_PASTE, eventId);
    turnOffSelectionMode(node, eventId, /* clearSelection= */ true);
    editTextActionHistory.afterPaste();
    if (result) {
      EventSounds.playEdit(R.id.text_pasted);
    }

    if (!result) {
      pipeline.returnFeedback(
          eventId,
          Feedback.speech(service.getString(R.string.cannot_paste_feedback), SPEAK_OPTIONS));
    }

    return result;
  }

  /**
   * Inserts text in edit-text, and says the inserted text with {@code speak}. Modifies edit
   * history.
   */
  public boolean insert(
      AccessibilityNodeInfoCompat node,
      CharSequence textToInsert,
      boolean speak,
      EventId eventId) {
    if (node == null || !AccessibilityNodeInfoUtils.isEditField(node)) {
      return false;
    }

    // Find current selected text or cursor position.
    Pair<Integer, Integer> selectionIndexes =
        AccessibilityNodeInfoUtils.getSelectionIndexesSafe(node);
    int selectionStart = selectionIndexes.first;
    int selectionEnd = selectionIndexes.second;
    @Nullable CharSequence currentText = AccessibilityNodeInfoUtils.getText(node);
    CharSequence hintText = node.getHintText();
    // There is a low probability that the content of the input field is totally the same with the
    // hint text. In that case the current input field will be overridden by the inserted text.
    // Some apps expose the placeholder as text without hintText, and Telegram also omits the
    // showing-hint flag. Empty EditTexts don't offer text selection. Their placeholders must not
    // become part of the value passed to ACTION_SET_TEXT.
    if (node.isShowingHintText()
        || AccessibilityNodeInfoUtils.isEmptyEditTextRegardlessOfHint(node)
        || TextUtils.equals(currentText, hintText)) {
      currentText = null;
    }

    LogUtils.v(TAG, "insert() currentText=\"%s\"", (currentText == null ? "null" : currentText));
    if (currentText == null) {
      currentText = "";
    }
    selectionStart = Math.min(selectionStart, currentText.length());
    selectionEnd = Math.min(selectionEnd, currentText.length());

    // Set updated text.
    CharSequence textUpdated =
        TextUtils.concat(
            currentText.subSequence(0, selectionStart),
            textToInsert,
            currentText.subSequence(selectionEnd, currentText.length()));
    Bundle arguments = new Bundle();
    arguments.putCharSequence(ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE, textUpdated.toString());
    // Setting the text places the cursor at the start and then the end of the field, and the
    // cursor move below takes it to the end of the inserted text. None of these are read as cursor
    // moves, which would read the whole text of the field.
    boolean spoken = speak && !node.isPassword();
    editTextActionHistory.beforeSetText();
    if (spoken) {
      editTextActionHistory.beforeSpokenEdit();
    }
    boolean result = PerformActionUtils.performAction(node, ACTION_SET_TEXT, arguments, eventId);
    // Setting text can change the actions offered by an empty field. Refresh before moving the
    // cursor, but don't report that typing failed when only this cursor move failed.
    if (result && node.refresh()) {
      moveCursor(node, selectionStart + textToInsert.length(), eventId);
    }
    editTextActionHistory.afterSetText();
    if (spoken) {
      // The app's own text change, if it sends one, isn't said as well.
      editTextActionHistory.afterSpokenEdit();
    }
    if (!result) {
      return false;
    }
    if (spoken) {
      CharSequence insertedText = CompositorUtils.refineInputText(service, textToInsert);
      if (!TextUtils.isEmpty(insertedText)) {
        pipeline.returnFeedback(eventId, Feedback.speech(insertedText, INSERTED_TEXT_OPTIONS));
      }
    }
    return true;
  }

  /**
   * Corrects the misspelling word by the suggestion.
   *
   * @param node Typo correction for the node.
   * @param suggestion The misspelled word will be replaced with the suggestion.
   * @param spellingSuggestion The wrap of {@link android.text.style.SuggestionSpan} for the
   *     misspelled word.
   * @param eventId Event ID for performance monitoring.
   * @return If the misspelled is replaced with the suggestion.
   */
  public boolean correctTypo(
      AccessibilityNodeInfoCompat node,
      CharSequence suggestion,
      SpellingSuggestion spellingSuggestion,
      EventId eventId) {
    if (node == null
        || !AccessibilityNodeInfoUtils.isEditField(node)
        || TextUtils.isEmpty(suggestion)
        || spellingSuggestion == null) {
      return false;
    }

    @Nullable CharSequence currentText = AccessibilityNodeInfoUtils.getText(node);
    if (TextUtils.isEmpty(currentText) || !(currentText instanceof Spanned)) {
      return false;
    }

    // Finds the position of the misspelling word.
    int start = spellingSuggestion.start();
    int end = spellingSuggestion.end();
    if (start == -1 || end == -1) {
      LogUtils.d(TAG, "The suggestionSpan is not in the currentText.");
      return false;
    }

    // Replaces text.
    CharSequence textReplaced =
        start == 0
            ? TextUtils.concat(suggestion, currentText.subSequence(end, currentText.length()))
            : TextUtils.concat(
                currentText.subSequence(0, start),
                suggestion,
                currentText.subSequence(end, currentText.length()));
    Bundle arguments = new Bundle();
    // Key ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE expects String.
    arguments.putCharSequence(ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE, textReplaced.toString());
    editTextActionHistory.beforeSetText();
    boolean result = PerformActionUtils.performAction(node, ACTION_SET_TEXT, arguments, eventId);
    // Moves the cursor to the end of the replaced text. The move is part of setting the text, so it
    // isn't read as a cursor move.
    boolean moved = moveCursor(node, start + suggestion.length(), eventId);
    editTextActionHistory.afterSetText();
    if (result) {
      pipeline.returnFeedback(
          eventId,
          Feedback.speech(service.getString(R.string.text_replaced_feedback), SPEAK_OPTIONS));
    }
    return moved;
  }

  /**
   * Moves the cursor in {@link android.widget.EditText}.
   *
   * @param node where the cursor is moved
   * @param cursorIndex the new position of the cursor
   * @param eventId event ID to perform editing actions
   * @return {@code true} if the cursor move is successful.
   */
  public boolean moveCursor(AccessibilityNodeInfoCompat node, int cursorIndex, EventId eventId) {
    if (node == null || !AccessibilityNodeInfoUtils.isEditField(node)) {
      return false;
    }

    final Bundle args = new Bundle();
    boolean result = false;
    textCursorTracker.forceSetCursorPosition(cursorIndex, cursorIndex);
    @Nullable CharSequence nodeText = AccessibilityNodeInfoUtils.getText(node);
    if (AccessibilityNodeInfoUtils.supportsAction(
        node, AccessibilityNodeInfoCompat.ACTION_SET_SELECTION)) {
      int cursor = node.getTextSelectionStart();
      if (FeatureSupport.supportInputConnectionByA11yService()
          && stateReader.isSelectionModeActive()
          && node.isFocused()
          && cursorIndex != cursor) {
        result = performSelectText(cursor, cursorIndex);
      }
      if (!result) {
        // Perform node-action to move cursor.
        args.putInt(AccessibilityNodeInfoCompat.ACTION_ARGUMENT_SELECTION_START_INT, cursorIndex);
        args.putInt(AccessibilityNodeInfoCompat.ACTION_ARGUMENT_SELECTION_END_INT, cursorIndex);
        result =
            PerformActionUtils.performAction(
                node, AccessibilityNodeInfoCompat.ACTION_SET_SELECTION, args, eventId);
      }
    } else if (cursorIndex == 0) {
      // Fall-back to move cursor to start of text.
      args.putInt(
          AccessibilityNodeInfoCompat.ACTION_ARGUMENT_MOVEMENT_GRANULARITY_INT,
          AccessibilityNodeInfoCompat.MOVEMENT_GRANULARITY_PAGE);
      result =
          PerformActionUtils.performAction(
              node,
              AccessibilityNodeInfoCompat.ACTION_PREVIOUS_AT_MOVEMENT_GRANULARITY,
              args,
              eventId);
    } else if ((nodeText != null) && (cursorIndex == nodeText.length())) {
      // Fall-back to move cursor to end of text.
      args.putInt(
          AccessibilityNodeInfoCompat.ACTION_ARGUMENT_MOVEMENT_GRANULARITY_INT,
          AccessibilityNodeInfoCompat.MOVEMENT_GRANULARITY_PAGE);
      result =
          PerformActionUtils.performAction(
              node, AccessibilityNodeInfoCompat.ACTION_NEXT_AT_MOVEMENT_GRANULARITY, args, eventId);
    }
    return result;
  }

  private boolean performSelectText(int start, int end) {
    if (!FeatureSupport.supportInputConnectionByA11yService()) {
      return false;
    }
    InputMethod inputMethod = service.getInputMethod();
    if (inputMethod == null) {
      return false;
    }
    InputMethod.AccessibilityInputConnection inputConnection =
        inputMethod.getCurrentInputConnection();
    if (inputConnection == null) {
      return false;
    }
    inputConnection.setSelection(start, end);
    return true;
  }

  private void turnOffSelectionMode(
      AccessibilityNodeInfoCompat node, EventId eventId, boolean clearSelection) {
    if (!FeatureFlagReader.supportTurnOffSelectionModeAfterPerformedEditAction(service)) {
      return;
    }
    if (!stateReader.isSelectionModeActive()) {
      LogUtils.d(TAG, "turnOffSelectionMode: Selection mode not enabled.");
      return;
    }
    pipeline.returnFeedback(eventId, Feedback.focusDirection(SELECTION_MODE_OFF));
    if (clearSelection) {
      boolean result =
          moveCursor(node, max(node.getTextSelectionStart(), node.getTextSelectionEnd()), eventId);
      if (!result) {
        LogUtils.d(TAG, "turnOffSelectionMode: moveCursor failed");
      }
    }
  }

  /** Gets the ending index of the first segment / word of the text. */
  private int getEndingIndexOfFirstSegment(String text) {
    if (TextUtils.isEmpty(text)) {
      return -1;
    }

    char firstChar = text.charAt(0);

    String regex;
    if (Character.isLetterOrDigit(firstChar)) {
      // Matches one or more alphanumeric characters or underscores.
      regex = "[\\w]+";
    } else if (Character.isWhitespace(firstChar)) {
      // Matches one or more whitespace characters.
      regex = "\\s+";
    } else {
      // Matches one or more characters that are NOT alphanumeric or whitespace.
      regex = "[^\\w\\s]+";
    }

    Pattern pattern = Pattern.compile(regex);
    Matcher matcher = pattern.matcher(text);

    if (matcher.find()) {
      return matcher.end();
    }

    return -1;
  }
}
