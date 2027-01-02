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
import android.text.TextUtils;
import android.view.accessibility.AccessibilityNodeInfo;
import androidx.annotation.Nullable;
import androidx.annotation.VisibleForTesting;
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
import io.github.aaron_gh.sandfly.utils.input.CursorGranularity;
import io.github.aaron_gh.sandfly.utils.input.GranularityIterator;
import io.github.aaron_gh.sandfly.utils.input.GranularityIterator.TextSegmentIterator;
import io.github.aaron_gh.sandfly.utils.input.IndicMarkStops;
import io.github.aaron_gh.sandfly.utils.input.TextEventInterpreter;
import io.github.aaron_gh.sandfly.utils.input.WordMarks;
import io.github.aaron_gh.sandfly.screenreader.R;
import io.github.aaron_gh.sandfly.screenreader.compositor.CompositorUtils;
import io.github.aaron_gh.sandfly.utils.SpannableUtils;
import io.github.aaron_gh.sandfly.utils.output.CopySelection;
import io.github.aaron_gh.sandfly.utils.output.EmojiSpeech;
import io.github.aaron_gh.sandfly.libraries.utils.log.LogUtils;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;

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

  /** The sentences of the item last moved through by sentence. Dropped with the cursor cache. */
  @Nullable private SentenceSegmentIterator sentences;

  private final CopySelection copySelection;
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

  public void setPipelineEventReceiver(Pipeline.EventReceiver pipeline) {
    pipelineReceiver = Optional.of(pipeline);
  }

  /** Takes what moves say in place of the pipeline, in tests. */
  @VisibleForTesting @Nullable Consumer<CharSequence> spokenForTest;

  /** Whether what moves say goes anywhere. */
  private boolean canSay() {
    return pipelineReceiver.isPresent() || spokenForTest != null;
  }

  /** Says {@code text} as a move through text. */
  private void say(CharSequence text) {
    @Nullable Consumer<CharSequence> test = spokenForTest;
    if (test != null) {
      test.accept(text);
    }
    pipelineReceiver.ifPresent(
        receiver -> receiver.input(SyntheticEvent.Type.TEXT_TRAVERSAL, text));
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
    sentences = null;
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

  /** The selection set by {@link #traverseWhereTheAppMovesElsewhere}. */
  static final class OwnMove {
    final int anchor;
    final int cursor;

    OwnMove(int anchor, int cursor) {
      this.anchor = anchor;
      this.cursor = cursor;
    }
  }

  /** The text last checked by {@link #mayMoveElsewhere}. */
  @Nullable private String checkedText;

  /** Whether the app's words in {@link #checkedText} can differ from SandFly's. */
  private boolean checkedWords;

  /** Whether {@link #checkedText} has characters that Stop on each mark in Indic scripts splits. */
  private boolean checkedCharacters;

  /**
   * Moves by word or character through text that the app moves through itself, a text field
   * included, where the app's move would go elsewhere than SandFly's. Android ends a word only at a
   * letter or digit, so its moves skip a word that ends in a vowel sign, virama or other mark going
   * back, and stop at such a word going forward. With Stop on each mark in Indic scripts on, a
   * letter and each mark after it are characters of their own ({@link IndicMarkStops}), where the
   * app moves over them together. SandFly then sets the cursor, or in selection mode the selection,
   * and says the move, as its own moves through text are said. Every other move is left to the
   * app, as are words in texts with Chinese, Japanese, Thai and other words found by dictionary,
   * which the app's locale can split differently.
   *
   * @param focus the accessibility focus read from the app for this move, whose text and selection
   *     are current, or null
   * @param selectionMode whether selection mode is on
   * @param recordedPosition the app's position in text other than an edit text, from {@link
   *     FrameworkTextMoves#recordedPosition}, used when the node has no selection
   * @return the selection set, or null if the move is left to the app
   */
  @Nullable OwnMove traverseWhereTheAppMovesElsewhere(
      AccessibilityNodeInfoCompat node,
      @Nullable AccessibilityNodeInfoCompat focus,
      int granularity,
      boolean forward,
      boolean selectionMode,
      int recordedPosition,
      EventId eventId) {
    boolean byWord = granularity == AccessibilityNodeInfo.MOVEMENT_GRANULARITY_WORD;
    if (!(byWord
            || (granularity == AccessibilityNodeInfo.MOVEMENT_GRANULARITY_CHARACTER
                && IndicMarkStops.isOn()))
        || (node.getMovementGranularities() & granularity) == 0
        || node.isPassword()
        || WebInterfaceUtils.isWebContainer(node)) {
      return null;
    }
    boolean editing = Role.getRole(node) == Role.ROLE_EDIT_TEXT && node.isFocused();
    if (!editing && node.isEditable()) {
      return null;
    }
    // The focus read for this move is current. Other text is checked as it was read before, so
    // that text where the app moves as SandFly does costs no call to the app, and then read again.
    AccessibilityNodeInfoCompat current = (focus != null && focus.equals(node)) ? focus : node;
    if (!mayMoveElsewhere(AccessibilityNodeInfoUtils.getText(current), granularity)
        || (current != focus && !node.refresh())
        || (editing && current.isShowingHintText())) {
      return null;
    }
    CharSequence text = AccessibilityNodeInfoUtils.getText(current);
    if (!mayMoveElsewhere(text, granularity)) {
      return null;
    }
    String string = text.toString();
    int length = string.length();
    int anchor = current.getTextSelectionStart();
    int cursor = current.getTextSelectionEnd();
    if (anchor < 0 || cursor < 0) {
      if (editing
          || recordedPosition == FrameworkTextMoves.Records.UNKNOWN
          || recordedPosition > length) {
        return null;
      }
      // No selection: the app moves from where its last move ended, or from an end of the text.
      cursor = recordedPosition;
      anchor = recordedPosition;
    }
    if (cursor > length || anchor > length || (!selectionMode && anchor != cursor)) {
      return null;
    }
    int from = (cursor < 0) ? (forward ? 0 : length) : cursor;
    TextSegmentIterator iterator = GranularityIterator.getIteratorForGranularity(string, granularity);
    if (iterator == null) {
      return null;
    }
    int[] range = forward ? iterator.following(from) : iterator.preceding(from);
    if (range == null
        || Arrays.equals(
            range,
            FrameworkTextSegments.move(string, granularity, forward, from, Locale.getDefault()))
        || (byWord && EmojiSpeech.emojiWordEnd(string, range[0]) == range[1])) {
      // The app makes the same move, or the word is an emoji, which is left as it was.
      return null;
    }
    int newCursor = forward ? range[1] : range[0];
    // In selection mode, SandFly keeps the selection of text that the app keeps none in, and the
    // app's position only follows it.
    boolean keptHere =
        selectionMode
            && copySelection.isActive()
            && CursorGranularityManager.selectsForCopy(node);
    int newAnchor = (selectionMode && !keptHere) ? ((anchor < 0) ? from : anchor) : newCursor;
    boolean set;
    if (editing) {
      set =
          pipelineReturner.isPresent()
              && pipelineReturner
                  .get()
                  .returnFeedback(
                      eventId,
                      Feedback.edit(node, Feedback.EditText.Action.SET_SELECTION)
                          .setRangeStart(newAnchor)
                          .setRangeEnd(newCursor));
    } else {
      // Android's views take a selection only from its lower end.
      set =
          newAnchor <= newCursor
              && AccessibilityNodeInfoUtils.supportsAction(
                  node, AccessibilityNodeInfoCompat.ACTION_SET_SELECTION)
              && pipelineReturner.isPresent()
              && pipelineReturner
                  .get()
                  .returnFeedback(
                      eventId,
                      Feedback.nodeAction(
                          node,
                          AccessibilityNodeInfoCompat.ACTION_SET_SELECTION,
                          selection(newAnchor, newCursor)));
    }
    if (!set) {
      LogUtils.d(TAG, "Selection %d-%d not set, the move is left to the app", newAnchor, newCursor);
      return null;
    }
    LogUtils.d(
        TAG,
        "Moved where the app moves elsewhere: granularity=%d forward=%s range=%d-%d",
        granularity,
        forward,
        range[0],
        range[1]);
    if (selectionMode && !keptHere) {
      int oldCursor = (cursor < 0) ? newAnchor : cursor;
      CharSequence[] change = selectionChange(text, newAnchor, oldCursor, newCursor);
      announceSelectionMove(change[0], change[1], text, range, granularity, node, eventId);
    } else {
      sendViewTextTraversedAtGranularityEvent(
          range[0], range[1], forward, text, granularity, node, eventId);
    }
    return new OwnMove(newAnchor, newCursor);
  }

  /** Arguments of {@code ACTION_SET_SELECTION} from {@code start} to {@code end}. */
  private static Bundle selection(int start, int end) {
    Bundle args = new Bundle();
    args.putInt(AccessibilityNodeInfoCompat.ACTION_ARGUMENT_SELECTION_START_INT, start);
    args.putInt(AccessibilityNodeInfoCompat.ACTION_ARGUMENT_SELECTION_END_INT, end);
    return args;
  }

  /**
   * Whether a move at {@code granularity} through {@code text} can go elsewhere when the app makes
   * it. The last text checked is kept with its answer, so that moving through the same text
   * doesn't look through it again.
   */
  private boolean mayMoveElsewhere(@Nullable CharSequence text, int granularity) {
    if (TextUtils.isEmpty(text)) {
      return false;
    }
    String string = text.toString();
    if (!string.equals(checkedText)) {
      checkedText = string;
      checkedWords =
          WordMarks.hasMarks(string) && !FrameworkTextSegments.hasDictionaryWords(string);
      checkedCharacters = IndicMarkStops.hasScripts(string);
    }
    return switch (granularity) {
      case AccessibilityNodeInfo.MOVEMENT_GRANULARITY_WORD -> checkedWords;
      case AccessibilityNodeInfo.MOVEMENT_GRANULARITY_CHARACTER ->
          checkedCharacters && IndicMarkStops.isOn();
      default -> false;
    };
  }

  /**
   * The text selected and the text deselected, in that order, when the cursor of a selection that
   * starts at {@code anchor} moves from {@code oldCursor} to {@code newCursor}. Either is empty.
   */
  @VisibleForTesting
  static CharSequence[] selectionChange(
      CharSequence text, int anchor, int oldCursor, int newCursor) {
    int oldSide = Integer.signum(oldCursor - anchor);
    int newSide = Integer.signum(newCursor - anchor);
    if (oldSide != 0 && newSide != 0 && oldSide != newSide) {
      // The cursor passed the anchor: all of the old selection goes, and the new one is selected.
      return new CharSequence[] {
        sub(text, anchor, newCursor), sub(text, anchor, oldCursor),
      };
    }
    CharSequence moved = sub(text, oldCursor, newCursor);
    return Math.abs(newCursor - anchor) >= Math.abs(oldCursor - anchor)
        ? new CharSequence[] {moved, ""}
        : new CharSequence[] {"", moved};
  }

  private static CharSequence sub(CharSequence text, int from, int to) {
    return TextEventInterpreter.getSubsequenceWithSpans(
        text, Math.min(from, to), Math.max(from, to));
  }

  /**
   * Says what a move in selection mode selected and deselected, in text that keeps its own
   * selection, as the app's selection event for it would be said.
   */
  private void announceSelectionMove(
      CharSequence selected,
      CharSequence deselected,
      CharSequence text,
      int[] range,
      int granularity,
      AccessibilityNodeInfoCompat node,
      EventId eventId) {
    boolean isSandFlyPackage = PackageManagerUtils.isSandFlyPackage(node.getPackageName());
    boolean byCharacter = granularity == CursorGranularity.CHARACTER.value;
    if (canSay()) {
      say(describeChange(selected, deselected, isSandFlyPackage, byCharacter));
    }
    if (byCharacter) {
      processorPhoneticLetters.speakPhoneticLetterForTraversedText(
          isSandFlyPackage, sub(text, range[0], range[1]).toString(), eventId);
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
   * What to say for a change of the text selected in copying mode, as for a move through text:
   * "selected" after the text selected, and "unselected" after the text no longer selected, a
   * character read as set for characters when {@code byCharacter}.
   */
  CharSequence describeCopyChange(CopySelection.Change change, boolean byCharacter) {
    return describeChange(
        change.selected, change.deselected, /* isSandFlyPackage= */ false, byCharacter);
  }

  /** Says what copying mode selected and deselected, for a change not made by moving a cursor. */
  void announceCopyChange(CharSequence selected, CharSequence deselected) {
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
    if (canSay()) {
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
      say(spokenText);
    }

    if (isCharacterGranularity) {
      processorPhoneticLetters.speakPhoneticLetterForTraversedText(
          isSandFlyPackage, traversedText.toString(), eventId);
    }
  }
}
