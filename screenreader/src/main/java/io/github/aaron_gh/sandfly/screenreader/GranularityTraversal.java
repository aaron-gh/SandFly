/*
 * Copyright (C) 2018 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package io.github.aaron_gh.sandfly.screenreader;

import static io.github.aaron_gh.sandfly.screenreader.Feedback.EditText.Action.MOVE_CURSOR;

import android.content.Context;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.view.accessibility.AccessibilityNodeInfo;
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat;
import io.github.aaron_gh.sandfly.screenreader.Pipeline.SyntheticEvent;
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.LocalTraversalOrder;
import io.github.aaron_gh.sandfly.screenreader.eventprocessor.ProcessorPhoneticLetters;
import io.github.aaron_gh.sandfly.screenreader.granularediting.SentenceSegmentIterator;
import io.github.aaron_gh.sandfly.utils.AccessibilityNodeInfoUtils;
import io.github.aaron_gh.sandfly.utils.FeatureSupport;
import io.github.aaron_gh.sandfly.utils.PackageManagerUtils;
import io.github.aaron_gh.sandfly.utils.Performance.EventId;
import io.github.aaron_gh.sandfly.utils.Role;
import io.github.aaron_gh.sandfly.utils.WebInterfaceUtils;
import io.github.aaron_gh.sandfly.utils.input.CharacterSegments;
import io.github.aaron_gh.sandfly.utils.input.CursorGranularity;
import io.github.aaron_gh.sandfly.utils.input.GranularityIterator;
import io.github.aaron_gh.sandfly.utils.input.GranularityIterator.TextSegmentIterator;
import io.github.aaron_gh.sandfly.utils.input.TextEventInterpreter;
import io.github.aaron_gh.sandfly.screenreader.R;
import io.github.aaron_gh.sandfly.screenreader.compositor.CompositorUtils;
import io.github.aaron_gh.sandfly.utils.SpannableUtils;
import io.github.aaron_gh.sandfly.utils.output.CopySelection;
import io.github.aaron_gh.sandfly.utils.output.EmojiSpeech;
import io.github.aaron_gh.sandfly.libraries.utils.log.LogUtils;
import java.text.BreakIterator;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import org.checkerframework.checker.nullness.qual.Nullable;

/**
 * Performs granularity traversal within Talkback. Supports character, word, line and paragraph
 * granularity, and sentences through {@link #traverseAtSentenceGranularity}.
 */
public final class GranularityTraversal {
  /**
   * Granularities supported within talkback if the conditions in {@link
   * GranularityTraversal#shouldHandleGranularityTraversalInSandFly(AccessibilityNodeInfoCompat)}
   * are satisfied. The text has no layout here, so a line is the text between two line breaks.
   */
  static final int SANDFLY_SUPPORTED_GRANULARITIES =
      AccessibilityNodeInfo.MOVEMENT_GRANULARITY_CHARACTER
          | AccessibilityNodeInfo.MOVEMENT_GRANULARITY_WORD
          | AccessibilityNodeInfo.MOVEMENT_GRANULARITY_LINE
          | AccessibilityNodeInfo.MOVEMENT_GRANULARITY_PARAGRAPH;

  private static final int ACCESSIBILITY_CURSOR_POSITION_UNDEFINED = -1;
  private static final String TAG = "GranularityTraversal";

  private final ProcessorPhoneticLetters processorPhoneticLetters;
  private Optional<Pipeline.FeedbackReturner> pipelineReturner = Optional.empty();
  private Optional<Pipeline.EventReceiver> pipelineReceiver = Optional.empty();
  private GranularityIterator.LineIteratorMode lineIteratorMode =
      GranularityIterator.LineIteratorMode.EXCLUDE_NEWLINE;

  /**
   * Manages the cursor position for each node while traversing with granularity within Talkback.
   */
  private final Map<AccessibilityNodeInfoCompat, Integer> cache = new ConcurrentHashMap<>();

  /**
   * Web text whose start or end was moved to, which is moved through here from then on: browsers
   * don't move their position to it. Dropped with the cursor cache.
   */
  private final Set<AccessibilityNodeInfoCompat> webTexts = new HashSet<>();

  /**
   * Web text whose character moves were asked for here, and whose cursor the web view then put
   * somewhere else, which is left to it from then on: the worst case is the move it made before.
   */
  private final Set<AccessibilityNodeInfoCompat> textsLeftToTheApp = new HashSet<>();

  /** The cursor last asked for in a web text, until the next move shows whether it was taken. */
  private final Map<AccessibilityNodeInfoCompat, int[]> cursorsAskedInAppText =
      new ConcurrentHashMap<>();

  /**
   * The end of the selection that stays put while copying mode moves through a text, kept until the
   * selection is collapsed or copying mode ends.
   */
  private final Map<AccessibilityNodeInfoCompat, Integer> selectionAnchors =
      new ConcurrentHashMap<>();

  /** Where SandFly's own selection in text the app will not select goes from, per node. */
  private final Map<AccessibilityNodeInfoCompat, Integer> ownCursors = new ConcurrentHashMap<>();

  /** The sentences of the item last moved through by sentence. Dropped with the cursor cache. */
  @Nullable private SentenceSegmentIterator sentences;

  private final CopySelection copySelection;

  /** How long a copying mode change waits for the app to say it before it is said here. */
  private static final int SELECTION_ANNOUNCEMENT_DELAY_MS = 200;

  /** A change made here in copying mode, said unless the app's own event says it first. */
  @Nullable private SelectionAnnouncement pendingSelectionAnnouncement;

  /** Where a copying mode change is said, for tests; null says it through the pipeline. */
  @Nullable private ChangeSink changeSink;

  /**
   * Why the last character move was left to the app, for the move note; null when it was made here.
   */
  @Nullable private String characterMoveDeclined;

  private final Handler mainHandler = new Handler(Looper.getMainLooper());
  private final Context context;

  GranularityTraversal(
      ProcessorPhoneticLetters processorPhoneticLetters,
      CopySelection copySelection,
      Context context) {
    this.processorPhoneticLetters = processorPhoneticLetters;
    this.copySelection = copySelection;
    this.context = context;
  }

  public void setPipelineFeedbackReturner(Pipeline.FeedbackReturner pipeline) {
    processorPhoneticLetters.setPipeline(pipeline);
    pipelineReturner = Optional.of(pipeline);
  }

  /** Where copying mode changes are said, so a test hears them without a pipeline. */
  interface ChangeSink {
    void say(CharSequence selected, CharSequence deselected);
  }

  /** Sets where copying mode changes are said, for tests. */
  void setChangeSink(@Nullable ChangeSink changeSink) {
    this.changeSink = changeSink;
  }

  public void setPipelineEventReceiver(Pipeline.EventReceiver pipeline) {
    pipelineReceiver = Optional.of(pipeline);
  }

  public void setLineIteratorMode(GranularityIterator.LineIteratorMode mode) {
    this.lineIteratorMode = mode;
  }

  /**
   * Regulates the storage in the cache. Call it regularly to avoid overpopulating the cache.
   * GranularityManager#clear() calls this to make sure the cache gets cleared regularly.
   */
  void clearAllCursors() {
    cache.clear();
    webTexts.clear();
    textsLeftToTheApp.clear();
    cursorsAskedInAppText.clear();
    selectionAnchors.clear();
    ownCursors.clear();
    sentences = null;
  }

  /** Told that copying mode ended: the next selection starts afresh rather than growing. */
  void clearSelectionAnchors() {
    selectionAnchors.clear();
  }

  /**
   * Whether a word move over {@code node} is made by SandFly's own traversal even though the app
   * moves through the text. The app's word rule stops at a word that ends in a character that is
   * neither a letter nor a digit, so a text it moves through would never be read past the first
   * such word: on the static text of a news page that is the first word, and then nothing, in
   * reading and in copying mode alike.
   *
   * <p>A text whose words the app reaches is left to the app. Edit text and selectable text are
   * moved through by the word takeover instead, which is not this.
   */
  boolean handlesWordTheAppCannotMove(
      AccessibilityNodeInfoCompat node, CursorGranularity granularity) {
    if (granularity != CursorGranularity.WORD || shouldHandleGranularityTraversalInSandFly(node)) {
      return false;
    }
    boolean editing = Role.getRole(node) == Role.ROLE_EDIT_TEXT && node.isFocused();
    if (editing || AccessibilityNodeInfoUtils.isNonEditableSelectableText(node)) {
      return false;
    }
    // The node's own text, which is what the app's word rule is applied to, rather than the text
    // read out for it, which a node the app moves through need not give.
    CharSequence text = AccessibilityNodeInfoUtils.getText(node);
    return !TextUtils.isEmpty(text) && hasWordTheAppCannotReach(text);
  }

  /**
   * Returns {@code true} if talkback should handle granularity traversal.
   *
   * <p>Following cases are handled within Talkback:
   *
   * <ul>
   *   <li>Views with content description.
   *   <li>Views with text that have no content description and no movement granularities.
   *   <li>Text in Jetpack Compose, whose lines Compose can give as one line.
   *   <li>Edit texts with no input focus.
   *   <li>Edit texts with input focus and a non-active keyboard.
   *   <li>Web elements that are not editable and have no movement granularities, such as an element
   *       named with aria-label: Chrome puts that name in the content description, leaves the text
   *       empty and gives the element no movement granularities.
   * </ul>
   *
   * <p>Cases not handled by Talkback and rely on framework:
   *
   * <ul>
   *   <li>Views with no content description whose text has movement granularities.
   *   <li>Edit texts which have input focus with an active keyboard.
   *   <li>Web elements with movement granularities, and editable web elements.
   *   <li>Views with selectable text that have input focus.
   * </ul>
   */
  static boolean shouldHandleGranularityTraversalInSandFly(AccessibilityNodeInfoCompat node) {

    if (WebInterfaceUtils.isWebContainer(node)) {
      // The browser moves through the web text it gives movement granularities to. Chrome marks
      // web text selectable, so the selectable text check below does not apply to web content.
      if (node.getMovementGranularities() != 0 || node.isEditable()) {
        LogUtils.v(TAG, "Granularity traversal not handled by Talkback since its a webview");
        return false;
      }
    } else if (node.isFocused()
        && (Role.getRole(node) == Role.ROLE_EDIT_TEXT
            || AccessibilityNodeInfoUtils.isNonEditableSelectableText(node))) {
      // Edit texts and selectable texts that have input focus are handled by the framework. It
      // would give other selectable text input focus, which reads all of it.
      LogUtils.v(TAG, "Granularity traversal not handled by Talkback as node is focused");
      return false;
    }

    if (TextUtils.isEmpty(getIterableTextForAccessibility(node))) {
      LogUtils.v(
          TAG,
          "Granularity traversal not handled by Talkback as iterable text is null or empty string");
      return false;
    }
    LogUtils.d(TAG, "Granularity traversal handled by Talkback");
    return true;
  }

  /**
   * Handles granularity traversal by Talkback.
   *
   * @param node at which granularity traversal is to be performed.
   * @param granularity the user preferred granularity.
   * @param forward {@code true} if move has to be in the forward direction or else {@code false}.
   * @param eventId ID of the event used for performance monitoring.
   * @return {@code true} if traversal was successful or else {@code false}.
   */
  public boolean traverseAtGranularity(
      AccessibilityNodeInfoCompat node, int granularity, boolean forward, EventId eventId) {

    CharSequence text =
        webTexts.contains(node)
            ? AccessibilityNodeInfoUtils.getText(node)
            : getIterableTextForAccessibility(node);
    if (TextUtils.isEmpty(text)) {
      // A text the app moves through need not give the text it would read out, and a move here goes
      // over the node's own text. The node is then walked from that text for the moves after it.
      text = AccessibilityNodeInfoUtils.getText(node);
      if (!TextUtils.isEmpty(text)) {
        webTexts.add(node);
      }
    }
    LogUtils.d(TAG, "Text to be traversed: " + text);
    if (text == null || text.length() == 0) {
      return false;
    }
    TextSegmentIterator iterator = getIteratorForGranularity(node, text, granularity);
    if (iterator == null) {
      LogUtils.v(TAG, "Iterator for granularity traversal is null.");
      return false;
    }
    int current = getCursorPosition(node);
    if (current == ACCESSIBILITY_CURSOR_POSITION_UNDEFINED) {
      current = forward ? 0 : text.length();
    }
    final int[] range = forward ? iterator.following(current) : iterator.preceding(current);
    if (range == null) {
      return false;
    }

    int segmentStart = range[0];
    int segmentEnd = range[1];
    LogUtils.v(TAG, "Text traversal segmentStart: " + segmentStart);
    LogUtils.v(TAG, "Text traversal segmentEnd: " + segmentEnd);

    setAccessibilityCursor(node, segmentEnd, segmentStart, text.length(), forward);

    sendViewTextTraversedAtGranularityEvent(
        segmentStart, segmentEnd, forward, text, granularity, node, eventId);
    return true;
  }

  /**
   * Returns {@code true} if TalkBack should handle line granularity traversal.
   *
   * <p>Only line granularity traversal at {@link android.widget.EditText} is handled by TalkBack.
   *
   * @param forward {@code true} if move has to be in the forward direction.
   */
  public static boolean shouldHandleLineGranularityTraversalInSandFly(
      AccessibilityNodeInfoCompat node, boolean forward) {
    // WebViews and non-EditText are handled by the framework.
    if (WebInterfaceUtils.isWebContainer(node) || Role.getRole(node) != Role.ROLE_EDIT_TEXT) {
      LogUtils.v(
          TAG,
          "Line granularity traversal not handled by Talkback since it is a WebView or not an"
              + " EditText");
      return false;
    }

    if (TextUtils.isEmpty(getIterableTextForAccessibility(node))) {
      LogUtils.v(
          TAG,
          "Line granularity traversal not handled by Talkback as iterable text is null or empty"
              + " string");
      return false;
    }

    int current = forward ? node.getTextSelectionEnd() : node.getTextSelectionStart();
    if (current == ACCESSIBILITY_CURSOR_POSITION_UNDEFINED) {
      LogUtils.v(TAG, "Line granularity traversal not handled by Talkback since no cursor");
      return false;
    }

    LogUtils.d(TAG, "Line granularity traversal handled by Talkback");
    return true;
  }

  /**
   * Handles line granularity traversal by Talkback.
   *
   * @param node at which line granularity traversal is to be performed.
   * @param forward {@code true} if move has to be in the forward direction.
   * @param eventId ID of the event used for performance monitoring.
   * @return {@code true} if traversal was successful.
   */
  public boolean traverseAtLineGranularity(
      AccessibilityNodeInfoCompat node, boolean forward, EventId eventId) {
    if (!node.refresh()) {
      return false;
    }

    CharSequence text = getIterableTextForAccessibility(node);
    LogUtils.d(TAG, "Text to be traversed: " + text);
    if (TextUtils.isEmpty(text)) {
      return false;
    }
    int current;
    if (FeatureSupport.supportInputConnectionByA11yService()) {
      current = node.getTextSelectionEnd();
    } else {
      current = forward ? node.getTextSelectionEnd() : node.getTextSelectionStart();
    }

    TextSegmentIterator iterator =
        GranularityIterator.getLineIterator(lineIteratorMode, node, text);
    int[] range = forward ? iterator.following(current) : iterator.preceding(current);
    if (range == null) {
      return false;
    }

    int segmentStart = range[0];
    int segmentEnd = range[1];
    LogUtils.v(TAG, "Text traversal segmentStart: " + segmentStart);
    LogUtils.v(TAG, "Text traversal segmentEnd: " + segmentEnd);

    pipelineReturner.ifPresent(
        feedbackReturner ->
            feedbackReturner.returnFeedback(
                Feedback.create(
                    eventId,
                    Feedback.part()
                        .setEdit(
                            Feedback.edit(node, MOVE_CURSOR)
                                .setCursorIndex(forward ? segmentEnd : segmentStart)
                                .build())
                        .build())));
    sendViewTextTraversedAtGranularityEvent(
        segmentStart, segmentEnd, forward, text, CursorGranularity.LINE.value, node, eventId);
    return true;
  }

  /** Returns whether {@code node} is a focused editor whose caret the cursor action can't move. */
  private static boolean isFocusedEditorOtherThanEditText(AccessibilityNodeInfoCompat node) {
    return node.isEditable() && node.isFocused() && Role.getRole(node) != Role.ROLE_EDIT_TEXT;
  }

  /** Returns whether {@code node} can be moved through by sentence. */
  static boolean supportsSentenceTraversal(AccessibilityNodeInfoCompat node) {
    return !isFocusedEditorOtherThanEditText(node) && !TextUtils.isEmpty(getTraversedText(node));
  }

  /**
   * Keeps {@code position} as the sentence position of {@code node}, whose text has changed, or the
   * end of the text if the text is now shorter.
   */
  void restoreSentencePosition(AccessibilityNodeInfoCompat node, int position) {
    CharSequence text = getTraversedText(node);
    setCursorPosition(node, Math.min(position, text == null ? 0 : text.length()));
  }

  /**
   * Moves over the next or previous sentence of {@code node}. Android has no sentence movement
   * granularity, so the text is split here when the item is first moved through by sentence. In a
   * focused edit text the position is the field's cursor, moved as {@link
   * #traverseAtLineGranularity} moves it. In any other text the position is kept in the cursor
   * cache and is lost when focus moves.
   *
   * @return {@code true} if there was a sentence to move over.
   */
  boolean traverseAtSentenceGranularity(
      AccessibilityNodeInfoCompat node, boolean forward, EventId eventId) {
    if (isFocusedEditorOtherThanEditText(node)) {
      return false;
    }
    boolean editing = Role.getRole(node) == Role.ROLE_EDIT_TEXT && node.isFocused();
    if (editing && (!node.refresh() || node.isShowingHintText())) {
      return false;
    }
    CharSequence text = getTraversedText(node);
    if (TextUtils.isEmpty(text)) {
      return false;
    }
    if (sentences == null || !sentences.getText().contentEquals(text)) {
      sentences = new SentenceSegmentIterator(text.toString());
    }
    int current =
        editing
            ? (forward ? node.getTextSelectionEnd() : node.getTextSelectionStart())
            : getCursorPosition(node);
    if (current < 0) {
      current = forward ? 0 : text.length();
    }
    int[] range = forward ? sentences.following(current) : sentences.preceding(current);
    if (range == null) {
      return false;
    }
    if (editing) {
      int cursor = forward ? range[1] : range[0];
      pipelineReturner.ifPresent(
          feedbackReturner ->
              feedbackReturner.returnFeedback(
                  Feedback.create(
                      eventId,
                      Feedback.part()
                          .setEdit(Feedback.edit(node, MOVE_CURSOR).setCursorIndex(cursor).build())
                          .build())));
      // The app answers a cursor move in a field with a selection event of its own. It is the echo
      // of this move, and must not cancel the letter said for it.
      if (processorPhoneticLetters != null) {
        processorPhoneticLetters.expectOwnCursorEcho(node);
      }
    } else {
      setAccessibilityCursor(node, range[1], range[0], text.length(), forward);
    }
    sendViewTextTraversedAtGranularityEvent(
        range[0], range[1], forward, text, CursorGranularity.SENTENCE.value, node, eventId);
    return true;
  }

  /**
   * Moves the cursor of text the framework moves through, a focused edit text or selectable text,
   * over the next or previous word when that word is an emoji, and Backtalk names emoji. The
   * framework's words skip emoji, which left them unheard; in an edit text, the next delete would
   * remove one. Other words, and other granularities, are left to the framework, so its cursor
   * stays the only one.
   *
   * @return {@code true} if the cursor moved over an emoji.
   */
  public boolean traverseEmojiWordInFrameworkText(
      AccessibilityNodeInfoCompat node, boolean forward, EventId eventId) {
    // Checked first, so that moving by word costs nothing more unless Backtalk names emoji.
    if (!EmojiSpeech.stopsOnEmojiWords()) {
      return false;
    }
    boolean editing = Role.getRole(node) == Role.ROLE_EDIT_TEXT && node.isFocused();
    if (!(editing || AccessibilityNodeInfoUtils.isNonEditableSelectableText(node))
        || !node.refresh()) {
      return false;
    }
    CharSequence text = getIterableTextForAccessibility(node);
    if (!EmojiSpeech.hasEmojiWords(text)) {
      return false;
    }
    int current = forward ? node.getTextSelectionEnd() : node.getTextSelectionStart();
    if (current < 0) {
      // No cursor yet: the framework starts from the end the move goes away from.
      current = forward ? 0 : text.length();
    }
    if (current > text.length()) {
      return false;
    }
    TextSegmentIterator iterator =
        GranularityIterator.getIteratorForGranularity(text, CursorGranularity.WORD.value);
    int[] range = forward ? iterator.following(current) : iterator.preceding(current);
    if (range == null || EmojiSpeech.emojiWordEnd(text, range[0]) != range[1]) {
      return false;
    }
    int cursor = forward ? range[1] : range[0];
    if (editing) {
      pipelineReturner.ifPresent(
          feedbackReturner ->
              feedbackReturner.returnFeedback(
                  Feedback.create(
                      eventId,
                      Feedback.part()
                          .setEdit(Feedback.edit(node, MOVE_CURSOR).setCursorIndex(cursor).build())
                          .build())));
    } else {
      // Selectable text keeps its traversal cursor as its selection, as the framework does.
      Bundle args = new Bundle();
      args.putInt(AccessibilityNodeInfoCompat.ACTION_ARGUMENT_SELECTION_START_INT, cursor);
      args.putInt(AccessibilityNodeInfoCompat.ACTION_ARGUMENT_SELECTION_END_INT, cursor);
      pipelineReturner.ifPresent(
          feedbackReturner ->
              feedbackReturner.returnFeedback(
                  eventId,
                  Feedback.nodeAction(
                      node, AccessibilityNodeInfoCompat.ACTION_SET_SELECTION, args)));
    }
    sendViewTextTraversedAtGranularityEvent(
        range[0], range[1], forward, text, CursorGranularity.WORD.value, node, eventId);
    return true;
  }

  /**
   * Moves the cursor of text the framework moves through, a focused edit text or selectable text,
   * over the next or the previous word when the framework's own word rule goes over a different
   * text from SandFly's: in Malayalam and the other Indic scripts a word ends in a vowel sign, a
   * virama or an anusvara, and the framework takes a word only when a letter or a digit is the
   * character before its end. Going back it goes past such a word, and going forward its move can
   * leave the cursor where it was, so a word is never reached again. Every other move is left to
   * the framework, so its cursor stays the only one.
   *
   * <p>In copying mode the selection is extended over the word rather than a cursor moved, and the
   * move is made here too, for the same reason.
   *
   * @return the range the cursor moved over, or null if it was left to the framework.
   */
  public int @Nullable [] traverseWordInFrameworkText(
      AccessibilityNodeInfoCompat node, boolean forward, boolean selectionMode, EventId eventId) {
    boolean editing = Role.getRole(node) == Role.ROLE_EDIT_TEXT && node.isFocused();
    boolean appText =
        !editing
            && !node.isEditable()
            && (WebInterfaceUtils.isWebContainer(node) || appMovesThroughText(node));
    if (selectionMode && appText && refusesRangeInItsText(node)) {
      // The app does not take a range set in its own text, so the selection is kept here.
      return moveOwnSelection(node, forward, CursorGranularity.WORD.value);
    }
    if (!(editing || AccessibilityNodeInfoUtils.isNonEditableSelectableText(node))
        || node.isPassword()
        || node.isShowingHintText()) {
      return null;
    }
    // The text is read before the refresh, which is a call into the app: a text the app moves over
    // correctly costs no more than this, and most texts are its own. A node the last move left
    // stale reports no text, and is refreshed rather than given up on.
    CharSequence text = getIterableTextForAccessibility(node);
    if (!TextUtils.isEmpty(text)
        && !takesOverWordMove(
            text, movingEnd(node, text, forward, selectionMode), forward, selectionMode)) {
      return null;
    }
    if (!node.refresh()) {
      return null;
    }
    text = getIterableTextForAccessibility(node);
    if (TextUtils.isEmpty(text)) {
      return null;
    }
    int current = movingEnd(node, text, forward, selectionMode);
    if (current > text.length()) {
      return null;
    }
    int[] range =
        selectionMode
            ? sandFlyWord(text, current, forward)
            : wordInFrameworkText(text, current, forward);
    if (range == null) {
      return null;
    }
    int cursor = forward ? range[1] : range[0];
    moveCursorInFrameworkText(
        node,
        editing,
        selectionMode,
        cursor,
        range,
        text,
        CursorGranularity.WORD.value,
        forward,
        eventId);
    return range;
  }

  /**
   * The position the next move starts from. Outside copying mode it is the end of the selection the
   * app moves. In copying mode the anchor stays put and the other end of the selection moves, so
   * that going back shrinks the selection by one stop rather than starting a new one.
   */
  private int movingEnd(
      AccessibilityNodeInfoCompat node, CharSequence text, boolean forward, boolean selectionMode) {
    int start = node.getTextSelectionStart();
    int end = node.getTextSelectionEnd();
    if (start < 0 || end < 0) {
      // No cursor yet: the framework starts from the end the move goes away from.
      return forward ? 0 : text.length();
    }
    if (!selectionMode) {
      return forward ? end : start;
    }
    Integer anchor = selectionAnchors.get(node);
    if (anchor != null) {
      if (start == anchor) {
        return end;
      }
      if (end == anchor) {
        return start;
      }
    }
    return start == end ? start : end;
  }

  /**
   * The end of the selection that stays put while copying mode moves through {@code node}. It is
   * the start of the selection, which is where a selection made here begins, kept for as long as
   * the selection lasts.
   */
  private int selectionAnchor(
      AccessibilityNodeInfoCompat node, CharSequence text, boolean forward) {
    Integer kept = selectionAnchors.get(node);
    if (kept != null) {
      return kept;
    }
    int start = node.getTextSelectionStart();
    return start < 0 ? (forward ? 0 : text.length()) : start;
  }

  /**
   * Whether the word move from {@code current} is made here rather than by the app. Outside copying
   * mode it is made here only where the app's own move goes over a different text. In copying mode
   * the app's move is a selection extension that an app may ignore, leaving the selection where it
   * was and the second word never reached, so every word move over text with a word the app cannot
   * reach is made here.
   */
  private boolean takesOverWordMove(
      CharSequence text, int current, boolean forward, boolean selectionMode) {
    if (selectionMode) {
      return hasWordTheAppCannotReach(text);
    }
    return wordInFrameworkText(text, current, forward) != null;
  }

  /** The word to move over from {@code current} in {@code text}, whoever moves it. */
  int[] sandFlyWord(CharSequence text, int current, boolean forward) {
    TextSegmentIterator iterator =
        GranularityIterator.getIteratorForGranularity(text, CursorGranularity.WORD.value);
    return forward ? iterator.following(current) : iterator.preceding(current);
  }

  /**
   * Whether {@code text} has a word the app's own word rule cannot move over: a word that ends in a
   * character that is neither a letter nor a digit, as Malayalam and the other Indic scripts write
   * their words. The app takes a word only when a letter or a digit is the character before its
   * end. A text with no such word, such as English, has none of them.
   */
  static boolean hasWordTheAppCannotReach(CharSequence text) {
    String string = text.toString();
    BreakIterator words = BreakIterator.getWordInstance(Locale.getDefault());
    words.setText(string);
    for (int start = words.first(), end = words.next();
        end != BreakIterator.DONE;
        start = end, end = words.next()) {
      if (!hasLetterOrDigit(string, start, end)) {
        continue;
      }
      if (!Character.isLetterOrDigit(Character.codePointBefore(string, end))) {
        return true;
      }
    }
    return false;
  }

  /** Whether the segment from {@code start} to {@code end} has a letter or a digit in it. */
  private static boolean hasLetterOrDigit(CharSequence text, int start, int end) {
    for (int i = Math.max(start, 0); i < end && i < text.length(); ) {
      int codePoint = Character.codePointAt(text, i);
      if (Character.isLetterOrDigit(codePoint)) {
        return true;
      }
      i += Character.charCount(codePoint);
    }
    return false;
  }

  /**
   * The word to move over from {@code current} in {@code text}, or null when the framework's own
   * move goes over the same word, which is the only case where the move is left to it.
   */
  int[] wordInFrameworkText(CharSequence text, int current, boolean forward) {
    int[] range = sandFlyWord(text, current, forward);
    if (range == null) {
      return null;
    }
    int[] appRange =
        FrameworkTextSegments.move(
            text.toString(),
            AccessibilityNodeInfoCompat.MOVEMENT_GRANULARITY_WORD,
            forward,
            current,
            Locale.getDefault());
    if (appRange != null && appRange[0] == range[0] && appRange[1] == range[1]) {
      return null;
    }
    return range;
  }

  /**
   * Moves the cursor of text the framework moves through, a focused edit text or selectable text,
   * over one character when the app's own character goes over a different text: a letter of a
   * Brahmic script and the marks after it are a character each here, where the app stops on the
   * whole cluster. Every other move is left to the app, so its cursor stays the only one.
   *
   * <p>In copying mode the selection is extended over the character rather than a cursor moved.
   *
   * @return the range the cursor moved over, or null if it was left to the framework.
   */
  public int @Nullable [] traverseCharacterInFrameworkText(
      AccessibilityNodeInfoCompat node, boolean forward, boolean selectionMode, EventId eventId) {
    characterMoveDeclined = null;
    boolean editing = Role.getRole(node) == Role.ROLE_EDIT_TEXT && node.isFocused();
    boolean appText =
        !editing
            && !node.isEditable()
            && (WebInterfaceUtils.isWebContainer(node) || appMovesThroughText(node));
    if (!(editing || appText || AccessibilityNodeInfoUtils.isNonEditableSelectableText(node))
        || node.isPassword()
        || node.isShowingHintText()) {
      characterMoveDeclined = "not a text SandFly moves through";
      return null;
    }
    if (selectionMode && appText && refusesRangeInItsText(node)) {
      // The app does not take a range set in its own text, so the selection is kept here, as a
      // screen reader that selects in a page keeps it, and the copy comes from it.
      return moveOwnSelection(node, forward, CursorGranularity.CHARACTER.value);
    }
    // The node is read again before it is asked anything: an app that took the cursor set at the
    // last move shows it only in a node read after that move, and the text is the text the move is
    // made over.
    if (!node.refresh()) {
      characterMoveDeclined = "the text could not be read again";
      return null;
    }
    // A text the app moves through gives that text as its own text, not as its description.
    CharSequence text =
        appText
            ? AccessibilityNodeInfoUtils.getText(node)
            : getIterableTextForAccessibility(node);
    if (appText && !takesOverAppCharacterMove(node, selectionMode)) {
      characterMoveDeclined = "the app's own text moves itself";
      return null;
    }
    if (!TextUtils.isEmpty(text)
        && !takesOverCharacterMove(
            text, movingEnd(node, text, forward, selectionMode), forward, selectionMode)) {
      characterMoveDeclined = "the app's own character goes over the same text";
      return null;
    }
    if (TextUtils.isEmpty(text)) {
      return null;
    }
    int current = movingEnd(node, text, forward, selectionMode);
    if (current > text.length()) {
      characterMoveDeclined = "the position " + current + " is past the text of " + text.length();
      return null;
    }
    int[] range =
        selectionMode || hasCharacterTheAppCannotReach(text)
            ? sandFlyCharacter(text, current, forward)
            : characterInFrameworkText(text, current, forward);
    if (range == null) {
      characterMoveDeclined = "there is no character at " + current;
      return null;
    }
    int cursor = forward ? range[1] : range[0];
    if (appText) {
      cursorsAskedInAppText.put(node, new int[] {range[0], range[1]});
    }
    moveCursorInFrameworkText(
        node,
        editing,
        selectionMode,
        cursor,
        range,
        text,
        CursorGranularity.CHARACTER.value,
        forward,
        eventId);
    return range;
  }

  /** Why the last character move was left to the app, or an empty string when it was made here. */
  String characterMoveDeclined() {
    String declined = characterMoveDeclined;
    return declined == null ? "" : declined;
  }

  /** Whether {@code node} is text the app moves through itself, in a web page or a plain view. */
  boolean movesThroughTextItself(AccessibilityNodeInfoCompat node) {
    return appMovesThroughText(node);
  }

  private boolean appMovesThroughText(AccessibilityNodeInfoCompat node) {
    return node.getMovementGranularities() != 0
        && !TextUtils.isEmpty(AccessibilityNodeInfoUtils.getText(node))
        && TextUtils.isEmpty(getIterableTextForAccessibility(node));
  }

  /**
   * Whether a character move in text the app moves through is made here. The app moves that text by
   * cluster, so a mark is never a stop of its own. The move is made here only for text with such a
   * character, and only until the app shows that it did not take a cursor set here: from then on
   * its text is left to it, so the worst case is the move it made before.
   */
  private boolean takesOverAppCharacterMove(
      AccessibilityNodeInfoCompat node, boolean selectionMode) {
    if (textsLeftToTheApp.contains(node)) {
      return false;
    }
    int[] asked = cursorsAskedInAppText.get(node);
    if (asked != null) {
      int start = node.getTextSelectionStart();
      int end = node.getTextSelectionEnd();
      // In copying mode a range was set here, and in reading mode a cursor. Only the one asked for
      // counts: a page that refuses the range leaves a collapsed cursor where it was, which is not
      // the app moving through its own text.
      boolean taken =
          selectionMode
              ? start == asked[0] && end == asked[1]
              : start == end && (end == asked[0] || end == asked[1]);
      if (!taken) {
        textsLeftToTheApp.add(node);
        cursorsAskedInAppText.remove(node);
        LogUtils.i(
            TAG,
            "The app did not take the cursor set here, so its text is left to it:"
                + " asked=%d-%d, selection=%d-%d",
            asked[0],
            asked[1],
            start,
            end);
        return false;
      }
    }
    CharSequence text = AccessibilityNodeInfoUtils.getText(node);
    return !TextUtils.isEmpty(text) && hasCharacterTheAppCannotReach(text);
  }

  /**
   * Whether the character move from {@code current} is made here rather than by the app. A text
   * with a character the app cannot reach has every one of its character moves made here, in
   * copying mode as outside it: the app's own move there may go over a whole cluster. Any other
   * text has its moves made here only outside copying mode, and only where the app's own character
   * goes over a different text, so that in copying mode the app's own selection stays the only one.
   */
  private boolean takesOverCharacterMove(
      CharSequence text, int current, boolean forward, boolean selectionMode) {
    if (hasCharacterTheAppCannotReach(text)) {
      // The app's own character need not be the framework's. A Compose field in BlindGram moved
      // over four characters at a time, at positions where the framework's rule agrees with
      // SandFly's and would leave the move to it. Where the text has a character the app cannot
      // reach, every character move here is SandFly's, so its cursor stays the only one.
      LogUtils.v(TAG, "Character move made here: the text has a mark the app cannot reach");
      return true;
    }
    if (selectionMode) {
      // In copying mode only a character the app cannot reach is taken over. Every other character
      // move is the app's own, as it is outside copying mode.
      return false;
    }
    return characterInFrameworkText(text, current, forward) != null;
  }

  /**
   * Whether {@code text} has a character the app's own character rule cannot reach: a letter of a
   * Brahmic script and a mark after it, which the app moves over as one cluster. A text with no
   * such character, such as English, has none of them.
   */
  /**
   * Whether a text the app moves through itself, in a web page or a plain view, has a character the
   * app cannot reach, which is the only reason to take its character moves over.
   */
  static boolean hasCharacterTheAppCannotReach(CharSequence text) {
    String string = text.toString();
    if (!hasBrahmicLetterWithMark(string)) {
      // No letter of a Brahmic script has a mark after it, so no character here is one the app
      // cannot reach: the clusters need not be walked at all.
      return false;
    }
    BreakIterator clusters = BreakIterator.getCharacterInstance(Locale.getDefault());
    clusters.setText(string);
    int start = clusters.first();
    int end = clusters.following(start);
    while (end != BreakIterator.DONE) {
      int sandFlyEnd = CharacterSegments.end(string, clusters, start);
      if (sandFlyEnd != BreakIterator.DONE && sandFlyEnd < end) {
        return true;
      }
      start = end;
      end = clusters.following(start);
    }
    return false;
  }

  /**
   * Whether {@code text} has a letter of a Brahmic script followed by a mark, which is the only
   * place a character the app cannot reach can be.
   */
  private static boolean hasBrahmicLetterWithMark(String text) {
    int previous = -1;
    for (int i = 0; i < text.length(); ) {
      int codePoint = text.codePointAt(i);
      int type = Character.getType(codePoint);
      if ((type == Character.NON_SPACING_MARK || type == Character.COMBINING_SPACING_MARK)
          && previous >= 0
          && CharacterSegments.isBrahmicLetter(previous)) {
        return true;
      }
      previous = codePoint;
      i += Character.charCount(codePoint);
    }
    return false;
  }

  /** The character to move over from {@code current} in {@code text}, whoever moves it. */
  int @Nullable [] sandFlyCharacter(CharSequence text, int current, boolean forward) {
    TextSegmentIterator iterator =
        GranularityIterator.getIteratorForGranularity(text, CursorGranularity.CHARACTER.value);
    return forward ? iterator.following(current) : iterator.preceding(current);
  }

  /**
   * The character to move over from {@code current} in {@code text}, or null when the app's own
   * character goes over the same text.
   */
  int @Nullable [] characterInFrameworkText(CharSequence text, int current, boolean forward) {
    int[] range = sandFlyCharacter(text, current, forward);
    if (range == null) {
      return null;
    }
    int[] appRange =
        FrameworkTextSegments.move(
            text.toString(),
            AccessibilityNodeInfoCompat.MOVEMENT_GRANULARITY_CHARACTER,
            forward,
            current,
            Locale.getDefault());
    if (appRange != null && appRange[0] == range[0] && appRange[1] == range[1]) {
      return null;
    }
    return range;
  }

  /**
   * Moves the cursor of text the framework moves through to {@code cursor}, and speaks the move
   * over the range that {@code cursor} is at the end of.
   */
  private void moveCursorInFrameworkText(
      AccessibilityNodeInfoCompat node,
      boolean editing,
      boolean selectionMode,
      int cursor,
      int[] range,
      CharSequence text,
      int granularity,
      boolean forward,
      EventId eventId) {
    if (editing && !selectionMode) {
      pipelineReturner.ifPresent(
          feedbackReturner ->
              feedbackReturner.returnFeedback(
                  Feedback.create(
                      eventId,
                      Feedback.part()
                          .setEdit(Feedback.edit(node, MOVE_CURSOR).setCursorIndex(cursor).build())
                          .build())));
      // A field answers a cursor move with a selection event of its own, which is the echo of this
      // move and must not cancel the phonetic letter said for it.
      if (processorPhoneticLetters != null) {
        processorPhoneticLetters.expectOwnCursorEcho(node);
      }
    } else {
      // Selectable text keeps its traversal cursor as its selection, as the framework does. In
      // copying mode the anchor stays put and the other end moves, so a forward move grows the
      // selection and a backward move shrinks it by one stop, keeping everything before it.
      int previousStart = node.getTextSelectionStart();
      int previousEnd = node.getTextSelectionEnd();
      int start = cursor;
      int end = cursor;
      if (selectionMode) {
        int anchor = selectionAnchor(node, text, forward);
        start = Math.min(anchor, cursor);
        end = Math.max(anchor, cursor);
        if (start == end) {
          // Nothing is left selected, so the next move starts a new selection where it is.
          selectionAnchors.remove(node);
        } else {
          selectionAnchors.put(node, anchor);
        }
      }
      Bundle args = new Bundle();
      args.putInt(AccessibilityNodeInfoCompat.ACTION_ARGUMENT_SELECTION_START_INT, start);
      args.putInt(AccessibilityNodeInfoCompat.ACTION_ARGUMENT_SELECTION_END_INT, end);
      boolean selectionSet = false;
      if (pipelineReturner.isPresent()) {
        selectionSet =
            pipelineReturner
                .get()
                .returnFeedback(
                    eventId,
                    Feedback.nodeAction(
                        node, AccessibilityNodeInfoCompat.ACTION_SET_SELECTION, args));
      }
      if (selectionMode && appMovesThroughText(node)) {
        // Whether the app took a range set in its own text: a page that refuses one selects
        // nothing, and its moves are left to it from then on.
        LogUtils.d(
            TAG,
            "Selection set at %d-%d in text the app moves through: accepted=%s",
            start,
            end,
            selectionSet);
      }
      if (selectionMode && editing) {
        // A field's own event is what says a selection, and it says nothing for a selection grown
        // towards the start.
        armSelectionAnnouncement(node, text, start, end, previousStart, previousEnd, forward);
      } else if (selectionMode && appMovesThroughText(node)) {
        if (!selectionSet) {
          // The app refused the range, so it keeps no selection here at all. The selection is kept
          // here instead, from this same stop on, and the copy comes from it.
          textsLeftToTheApp.add(node);
          cursorsAskedInAppText.remove(node);
          ownCursors.put(node, forward ? end : start);
        }
        // Ending copying mode copies what is selected here rather than the app's own selection, so
        // the move is recorded here whether the app took the range or not.
        CopySelection.Change change = copySelection.move(node, text, start, end, forward);
        if (change != null
            && !(TextUtils.isEmpty(change.selected) && TextUtils.isEmpty(change.deselected))) {
          if (selectionSet
              && saysSelectionMove(text, previousStart, previousEnd, start, end, forward)) {
            // The app says this selection in an event of its own, so it is left to the app. What
            // the app says nothing for is said here at once.
            announceAfterDelay(node, change.selected, change.deselected, /* appSaysIt= */ true);
          } else {
            announceCopyChange(change.selected, change.deselected);
          }
        }
      }
    }
    if (!selectionMode) {
      // In copying mode the move is said from the selection itself, whether the app says it or it
      // is said here, and the traversed text would say it a second time.
      sendViewTextTraversedAtGranularityEvent(
          range[0], range[1], forward, text, granularity, node, eventId);
    }
  }

  /**
   * Gets the iterator for granularity traversal. Talkback can handle character, word, line and
   * paragraph granularity movements. If the granularity is not supported by Talkback, it returns
   * {@code null}.
   *
   * @param node on which granularity traversal has to be performed.
   * @param text the text of the node to move through.
   * @param granularity that has been requested by the user.
   * @return the iterator for text traversal or {@code null}.
   */
  @Nullable
  private static TextSegmentIterator getIteratorForGranularity(
      AccessibilityNodeInfoCompat node, CharSequence text, int granularity) {
    if (granularity == AccessibilityNodeInfo.MOVEMENT_GRANULARITY_LINE) {
      if (AccessibilityNodeInfoUtils.supportsTextLocation(node)
          && TextUtils.equals(text, AccessibilityNodeInfoUtils.getText(node))) {
        return GranularityIterator.getLineIterator(
            GranularityIterator.LineIteratorMode.EXCLUDE_NEWLINE, node, text);
      }
      // Without the text's layout, a line ends at a line break, as a paragraph does.
      granularity = AccessibilityNodeInfo.MOVEMENT_GRANULARITY_PARAGRAPH;
    }
    return GranularityIterator.getIteratorForGranularity(text, granularity);
  }

  /**
   * Gets the text for granularity traversal. For edit texts, it first checks for text and then the
   * hint text and then the content description.
   *
   * <p><strong>Note:</strong> For edit texts with no text and just hint text, getText() returns the
   * hint text.
   *
   * @param node on which granularity traversal has to be performed.
   * @return the content description or the text/hint text in case of edit fields, since navigation
   *     on these is not handled by the framework. Also the text of a node that has no content
   *     description and no movement granularities, such as a Telegram message, whose text the app
   *     doesn't let the screen reader move through.
   */
  public static CharSequence getIterableTextForAccessibility(AccessibilityNodeInfoCompat node) {
    @Nullable CharSequence nodeText = AccessibilityNodeInfoUtils.getText(node);
    if (AccessibilityNodeInfoUtils.isTextSelectable(node) && !TextUtils.isEmpty(nodeText)) {
      return nodeText;
    }

    CharSequence contentDescription = node.getContentDescription();
    if (TextUtils.isEmpty(contentDescription)
        && !TextUtils.isEmpty(nodeText)
        && (node.getMovementGranularities() == 0 || LocalTraversalOrder.isCompose(node))) {
      return nodeText;
    }
    return contentDescription;
  }

  int getCursorPosition(AccessibilityNodeInfoCompat node) {
    if (cache.containsKey(node)) {
      return cache.get(node);
    }
    return ACCESSIBILITY_CURSOR_POSITION_UNDEFINED;
  }

  /**
   * Places the cursor at {@code index} in {@code node}, if it is moved through here or is web text.
   */
  boolean moveCursorTo(AccessibilityNodeInfoCompat node, int index) {
    if (!shouldHandleGranularityTraversalInSandFly(node)) {
      if (!WebInterfaceUtils.isWebContainer(node)
          || node.isEditable()
          || TextUtils.isEmpty(AccessibilityNodeInfoUtils.getText(node))) {
        return false;
      }
      webTexts.add(node);
    }
    setCursorPosition(node, index);
    return true;
  }

  /** Whether {@code node} is moved through here, also when it is web text. */
  boolean handles(AccessibilityNodeInfoCompat node) {
    return webTexts.contains(node) || shouldHandleGranularityTraversalInSandFly(node);
  }

  /** Stores the cursor position for each node in the map. */
  private void setCursorPosition(AccessibilityNodeInfoCompat node, int index) {
    cache.put(node, index);
  }

  /** Sets the cursor position for granularity traversal */
  private void setAccessibilityCursor(
      AccessibilityNodeInfoCompat node, int end, int start, int length, boolean forward) {
    if (forward && end <= length) {
      LogUtils.v(TAG, "Setting accessibility cursor at end position: " + end);
      setCursorPosition(node, end);
    } else if (!forward && start >= 0) {
      LogUtils.v(TAG, "Setting accessibility cursor at start position: " + start);
      setCursorPosition(node, start);
    }
  }

  private CharSequence describeChange(
      CharSequence selectedText,
      CharSequence deselectedText,
      boolean isSandFlyPackage,
      boolean byCharacter) {
    CharSequence deselected =
        TextUtils.isEmpty(deselectedText)
            ? ""
            : SpannableUtils.getSpannedFormattedString(
                context.getString(R.string.template_text_unselected),
                processorPhoneticLetters.getSelectionSpeech(
                    isSandFlyPackage,
                    deselectedText,
                    CompositorUtils.refineInputText(context, deselectedText),
                    byCharacter));
    CharSequence selected =
        TextUtils.isEmpty(selectedText)
            ? ""
            : SpannableUtils.getSpannedFormattedString(
                context.getString(R.string.template_text_selected),
                processorPhoneticLetters.getSelectionSpeech(
                    isSandFlyPackage,
                    selectedText,
                    CompositorUtils.refineInputText(context, selectedText),
                    byCharacter));
    return CompositorUtils.joinCharSequences(deselected, selected);
  }

  /**
   * Keeps what the move selected or deselected to be said here unless the app says it first. The
   * app answers a move in a field with a selection event of its own. It says the move where the
   * start of the selection stays put and its end moves, which is how its event is read; where the
   * start moves instead, as a selection grown towards the start or one given up from its start, it
   * says nothing, so those moves are said here.
   *
   * <p>The ranges are worked out here rather than taken from the selection of copying mode: a field
   * keeps the app's own selection, so copying mode never records one for it, and the change would
   * otherwise be dropped before it could be said.
   */
  private void armSelectionAnnouncement(
      AccessibilityNodeInfoCompat node,
      CharSequence text,
      int start,
      int end,
      int previousStart,
      int previousEnd,
      boolean forward) {
    if (!hasSelection(text, previousStart, previousEnd)) {
      // No selection to grow from yet: the move itself is what was selected.
      announceAfterDelay(node, text.subSequence(start, end), "", forward);
      return;
    }
    CharSequence[] change = difference(text, previousStart, previousEnd, start, end);
    announceAfterDelay(
        node,
        change[0],
        change[1],
        saysSelectionMove(text, previousStart, previousEnd, start, end, forward));
  }

  /**
   * Whether the app's own selection event says a move that leaves the selection from {@code start}
   * to {@code end}: the field says a selection whose start stays put and whose end moves, growing
   * or giving up text alike, and says nothing for one that moves its start. It also says a
   * selection that is given up altogether, as a cleared selection. A text the app moves through
   * says the same, so a move it does not say is said here.
   */
  private static boolean saysSelectionMove(
      CharSequence text, int previousStart, int previousEnd, int start, int end, boolean forward) {
    if (start == end) {
      // A selection collapsed onto its anchor is read as a cleared selection, which is said.
      return true;
    }
    if (!hasSelection(text, previousStart, previousEnd)) {
      // The move its event reads is the one that grows a selection, which is a move forward.
      return forward;
    }
    return Math.min(previousStart, previousEnd) == start;
  }

  /** Whether {@code previousStart} to {@code previousEnd} is a selection of {@code text}. */
  private static boolean hasSelection(CharSequence text, int previousStart, int previousEnd) {
    return previousStart >= 0
        && previousEnd >= 0
        && previousStart <= text.length()
        && previousEnd <= text.length();
  }

  /**
   * Moves SandFly's own selection through text the app will not select, one stop at {@code
   * granularity}, and says what it selected. The copy comes from this selection, not from the app,
   * which keeps no selection of its own here.
   *
   * @return the range the selection grew over, or null if there is nothing to move over.
   */
  private int @Nullable [] moveOwnSelection(
      AccessibilityNodeInfoCompat node, boolean forward, int granularity) {
    if (!node.refresh()) {
      return null;
    }
    CharSequence text = AccessibilityNodeInfoUtils.getText(node);
    if (TextUtils.isEmpty(text)) {
      return null;
    }
    int current = ownCursor(node, text, forward);
    int[] range =
        granularity == CursorGranularity.CHARACTER.value
            ? sandFlyCharacter(text, current, forward)
            : sandFlyWord(text, current, forward);
    if (range == null) {
      return null;
    }
    ownCursors.put(node, forward ? range[1] : range[0]);
    CopySelection.Change change = copySelection.move(node, text, range[0], range[1], forward);
    if (change != null
        && !(TextUtils.isEmpty(change.selected) && TextUtils.isEmpty(change.deselected))) {
      announceCopyChange(change.selected, change.deselected);
    }
    return range;
  }

  /** Where SandFly's own move through {@code node} starts. */
  private int ownCursor(AccessibilityNodeInfoCompat node, CharSequence text, boolean forward) {
    Integer kept = ownCursors.get(node);
    if (kept != null) {
      return Math.max(0, Math.min(kept, text.length()));
    }
    int start = node.getTextSelectionStart();
    int end = node.getTextSelectionEnd();
    if (start >= 0 && end >= 0 && start <= text.length() && end <= text.length() && start != end) {
      // A selection the app does have, such as one the user made before copying mode: carry on
      // from the end the move goes from.
      return forward ? end : start;
    }
    return forward ? 0 : text.length();
  }

  /** Whether the app did not take a range set in its own text, so the selection is kept here. */
  private boolean refusesRangeInItsText(AccessibilityNodeInfoCompat node) {
    return textsLeftToTheApp.contains(node);
  }

  /**
   * Says what a move the app made itself in copying mode selected or deselected. A text the app
   * moves through says a selection it grew forward with an event of its own and says nothing for
   * one grown towards the start, so the change is said here.
   */
  void announceAppMove(AccessibilityNodeInfoCompat node, int previousStart, int previousEnd) {
    if (!node.refresh()) {
      return;
    }
    CharSequence text = AccessibilityNodeInfoUtils.getText(node);
    if (TextUtils.isEmpty(text)) {
      return;
    }
    int start = node.getTextSelectionStart();
    int end = node.getTextSelectionEnd();
    if (start < 0 || end < 0 || start > text.length() || end > text.length()) {
      return;
    }
    CharSequence[] change = difference(text, previousStart, previousEnd, start, end);
    announceAfterDelay(node, change[0], change[1], /* appSaysIt= */ false);
  }

  /**
   * What a selection from {@code previousStart} to {@code previousEnd} became when it grew to
   * {@code start} and {@code end}: the text selected first, then the text no longer selected.
   */
  private static CharSequence[] difference(
      CharSequence text, int previousStart, int previousEnd, int start, int end) {
    int oldStart = Math.max(0, Math.min(previousStart, previousEnd));
    int oldEnd = Math.min(text.length(), Math.max(previousStart, previousEnd));
    CharSequence selected = "";
    CharSequence deselected = "";
    if (end > oldEnd) {
      selected = text.subSequence(oldEnd, Math.min(end, text.length()));
    } else if (oldEnd > end) {
      deselected = text.subSequence(end, oldEnd);
    }
    if (start < oldStart) {
      selected = CompositorUtils.joinCharSequences(text.subSequence(start, oldStart), selected);
    } else if (oldStart < start) {
      deselected = CompositorUtils.joinCharSequences(text.subSequence(oldStart, start), deselected);
    }
    return new CharSequence[] {selected, deselected};
  }

  /** Keeps a change to be said here unless the app says it first, and says it if it does not. */
  private void announceAfterDelay(
      AccessibilityNodeInfoCompat node,
      CharSequence selected,
      CharSequence deselected,
      boolean appSaysIt) {
    if (TextUtils.isEmpty(selected) && TextUtils.isEmpty(deselected)) {
      return;
    }
    cancelSelectionAnnouncement(node);
    final SelectionAnnouncement announcement =
        new SelectionAnnouncement(node, selected, deselected, appSaysIt);
    pendingSelectionAnnouncement = announcement;
    mainHandler.postDelayed(
        () -> {
          if (pendingSelectionAnnouncement == announcement) {
            pendingSelectionAnnouncement = null;
            announceCopyChange(announcement.selected, announcement.deselected);
          }
        },
        SELECTION_ANNOUNCEMENT_DELAY_MS);
  }

  /**
   * Told that the app said the selection of {@code node} itself, so it is not said here. A field
   * answers a move it is asked for with a selection event of its own either way. It says a
   * selection that grew forward in that event, and says nothing for one grown towards the start,
   * so an event for the latter must not take away what is kept here.
   */
  void cancelSelectionAnnouncement(AccessibilityNodeInfoCompat node) {
    SelectionAnnouncement pending = pendingSelectionAnnouncement;
    if (pending != null && pending.node.equals(node) && pending.appSaysIt) {
      pendingSelectionAnnouncement = null;
    }
  }

  /** A change made here in copying mode that the app may say first. */
  private static final class SelectionAnnouncement {
    final AccessibilityNodeInfoCompat node;
    final CharSequence selected;
    final CharSequence deselected;

    /** Whether the app's own event for this change says it, so that it is left to the app. */
    final boolean appSaysIt;

    SelectionAnnouncement(
        AccessibilityNodeInfoCompat node,
        CharSequence selected,
        CharSequence deselected,
        boolean appSaysIt) {
      this.node = node;
      this.selected = selected;
      this.deselected = deselected;
      this.appSaysIt = appSaysIt;
    }
  }

  /** Says what copying mode selected and deselected, for a change not made by moving a cursor. */
  void announceCopyChange(CharSequence selected, CharSequence deselected) {
    ChangeSink sink = changeSink;
    if (sink != null) {
      sink.say(selected, deselected);
      return;
    }
    if (pipelineReceiver.isPresent()) {
      pipelineReceiver
          .get()
          .input(
              SyntheticEvent.Type.TEXT_TRAVERSAL,
              describeChange(
                  selected, deselected, /* isSandFlyPackage= */ false, /* byCharacter= */ false));
    }
  }

  /**
   * Gets the text that moving through {@code node} by character, word and paragraph moves through:
   * what {@link #traverseAtGranularity} moves over, or else what the framework moves over.
   */
  static CharSequence getTraversedText(AccessibilityNodeInfoCompat node) {
    if (shouldHandleGranularityTraversalInSandFly(node)) {
      return getIterableTextForAccessibility(node);
    }
    CharSequence text = AccessibilityNodeInfoUtils.getText(node);
    return TextUtils.isEmpty(text) ? node.getContentDescription() : text;
  }

  /** Creates and sends the traversal event to the compositor */
  private void sendViewTextTraversedAtGranularityEvent(
      int fromIndex,
      int toIndex,
      boolean forward,
      CharSequence text,
      int granularity,
      AccessibilityNodeInfoCompat node,
      EventId eventId) {

    CharSequence traversedText =
        TextEventInterpreter.getSubsequenceWithSpans(
            text, Math.min(fromIndex, toIndex), Math.max(fromIndex, toIndex));
    // No current case where isSandFlyPackage would be true, but just kept it for safety.
    boolean isSandFlyPackage = PackageManagerUtils.isSandFlyPackage(node.getPackageName());
    boolean isCharacterGranularity = (granularity == CursorGranularity.CHARACTER.value);
    if (pipelineReceiver.isPresent()) {
      // The user can choose to hear the phonetic word with or in place of the letter.
      CharSequence spokenText =
          isCharacterGranularity
              ? processorPhoneticLetters
                  .getPhoneticInPlaceOfLetter(
                      isSandFlyPackage, traversedText, /* typing= */ false)
                  .orElse(traversedText)
              : traversedText;
      CopySelection.Change change =
          copySelection.move(
              node, text, Math.min(fromIndex, toIndex), Math.max(fromIndex, toIndex), forward);
      if (change != null) {
        // Copying mode: say what the move selected and deselected, not what it moved over.
        spokenText =
            describeChange(
                change.selected, change.deselected, isSandFlyPackage, isCharacterGranularity);
      }
      LogUtils.d(TAG, "sendViewTextTraversedAtGranularityEvent: " + spokenText);
      pipelineReceiver.get().input(SyntheticEvent.Type.TEXT_TRAVERSAL, spokenText);
    }

    if (isCharacterGranularity) {
      processorPhoneticLetters.speakPhoneticLetterForTraversedText(
          isSandFlyPackage, traversedText.toString(), eventId);
    }
  }
}
