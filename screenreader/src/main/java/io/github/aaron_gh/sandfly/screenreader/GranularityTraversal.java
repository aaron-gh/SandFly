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

  /**
   * Moves the cursor of text the framework moves through, a focused edit text or selectable text,
   * over the next or the previous word when the text is written with words the framework's own
   * word rule cannot move over. The framework takes a word only when a letter or a digit is the
   * character before its end; in Malayalam and the other Indic scripts a word ends in a vowel sign,
   * a virama or an anusvara, which is neither. Going back it goes past such a word, and going
   * forward its move can leave the cursor where it was, so a word is never reached again. Text
   * without such a word, and the other granularities, are left to the framework, so its cursor
   * stays the only one.
   *
   * <p>In copying mode the selection is extended over the word rather than a cursor moved, and
   * the move is made here too: the app's own word rule is the one that cannot reach these words.
   *
   * @return the range the cursor moved over, or null if it was left to the framework.
   */
  public int[] traverseWordInFrameworkText(
      AccessibilityNodeInfoCompat node, boolean forward, boolean selectionMode, EventId eventId) {
    boolean editing = Role.getRole(node) == Role.ROLE_EDIT_TEXT && node.isFocused();
    if (!(editing || AccessibilityNodeInfoUtils.isNonEditableSelectableText(node))
        || !node.refresh()) {
      return null;
    }
    CharSequence text = getIterableTextForAccessibility(node);
    if (TextUtils.isEmpty(text)) {
      return null;
    }
    // Copying mode moves the end of the selection whichever way it goes, and keeps its start, so a
    // move backward shrinks the selection by one stop instead of starting a new one.
    int current =
        selectionMode || forward ? node.getTextSelectionEnd() : node.getTextSelectionStart();
    if (current < 0) {
      // No cursor yet: the framework starts from the end the move goes away from.
      current = forward ? 0 : text.length();
    }
    if (current > text.length()) {
      return null;
    }
    int[] range = wordInFrameworkText(text, current, forward);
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
   * The word to move over from {@code current} in {@code text}, or null when the framework's own
   * move is the right one: text whose words all end in a letter or a digit, where its rule reaches
   * every word; text of a script whose words are found in a dictionary, which the framework breaks
   * into words; and the edge of the text, where its move fails as it did before.
   */
  int[] wordInFrameworkText(CharSequence text, int current, boolean forward) {
    if (!hasWordsEndingInCombiningMark(text)
        || FrameworkTextSegments.hasDictionaryWords(text.toString())) {
      return null;
    }
    TextSegmentIterator iterator =
        GranularityIterator.getIteratorForGranularity(text, CursorGranularity.WORD.value);
    return forward ? iterator.following(current) : iterator.preceding(current);
  }

  /**
   * Whether {@code text} has a word that ends in a character that is neither a letter nor a digit,
   * as Malayalam and the other Indic scripts write their words. A text with no combining mark at
   * all, such as English, has none of these words, so its words are left to the framework.
   */
  static boolean hasWordsEndingInCombiningMark(CharSequence text) {
    for (int i = 0; i < text.length(); ) {
      int codePoint = Character.codePointAt(text, i);
      int type = Character.getType(codePoint);
      if (type == Character.NON_SPACING_MARK
          || type == Character.COMBINING_SPACING_MARK
          || type == Character.ENCLOSING_MARK) {
        return true;
      }
      i += Character.charCount(codePoint);
    }
    return false;
  }

  /**
   * Moves the cursor of text the framework moves through, a focused edit text or selectable text,
   * over one character of a letter that the framework moves over whole. The framework stops on a
   * grapheme cluster, so a Malayalam letter and the vowel sign, virama or anusvara after it are one
   * character to it; here a letter and its marks are a character each, as they are when moving by
   * character through text SandFly moves through itself. A cluster that is one character to both,
   * such as an emoji, is left to the framework.
   *
   * @return the range the cursor moved over, or null if it was left to the framework.
   */
  public int[] traverseCharacterInFrameworkText(
      AccessibilityNodeInfoCompat node, boolean forward, boolean selectionMode, EventId eventId) {
    boolean editing = Role.getRole(node) == Role.ROLE_EDIT_TEXT && node.isFocused();
    if (!(editing || AccessibilityNodeInfoUtils.isNonEditableSelectableText(node))
        || !node.refresh()) {
      return null;
    }
    CharSequence text = getIterableTextForAccessibility(node);
    if (TextUtils.isEmpty(text)) {
      return null;
    }
    // Copying mode moves the end of the selection whichever way it goes, and keeps its start, so a
    // move backward shrinks the selection by one stop instead of starting a new one.
    int current =
        selectionMode || forward ? node.getTextSelectionEnd() : node.getTextSelectionStart();
    if (current < 0) {
      // No cursor yet: the framework starts from the end the move goes away from.
      current = forward ? 0 : text.length();
    }
    if (current > text.length()) {
      return null;
    }
    // Copying mode moves over every character here: a move the app makes at a word boundary clears
    // the selection instead of growing it, so the selection would never pass a space.
    int[] range =
        selectionMode
            ? characterInFrameworkText(text, current, forward)
            : characterInsideCluster(text, current, forward);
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
        CursorGranularity.CHARACTER.value,
        forward,
        eventId);
    return range;
  }

  /** The character to move over from {@code current} in {@code text}, whoever would move it. */
  int[] characterInFrameworkText(CharSequence text, int current, boolean forward) {
    TextSegmentIterator iterator =
        GranularityIterator.getIteratorForGranularity(text, CursorGranularity.CHARACTER.value);
    return forward ? iterator.following(current) : iterator.preceding(current);
  }

  /**
   * The character to move over from {@code current} in {@code text}, or null when the framework's
   * own move goes over the same text, because the character is a whole cluster to it.
   */
  int[] characterInsideCluster(CharSequence text, int current, boolean forward) {
    TextSegmentIterator iterator =
        GranularityIterator.getIteratorForGranularity(text, CursorGranularity.CHARACTER.value);
    int[] range = forward ? iterator.following(current) : iterator.preceding(current);
    if (range == null) {
      return null;
    }
    BreakIterator clusters = BreakIterator.getCharacterInstance(Locale.getDefault());
    clusters.setText(text.toString());
    if (clusters.isBoundary(range[0]) && clusters.isBoundary(range[1])) {
      // One character to the framework too, so its own move goes over the same text.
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
    } else {
      // Selectable text keeps its traversal cursor as its selection, as the framework does. In
      // copying mode the selection is extended from where it began, which is the end the move goes
      // away from, as the app's own move extends it.
      int start = cursor;
      int end = cursor;
      if (selectionMode) {
        // The start of the selection stays put in both directions: forward grows the end, backward
        // shrinks it, so going back one stop keeps everything selected before it.
        int anchor = node.getTextSelectionStart();
        if (anchor < 0) {
          anchor = forward ? 0 : text.length();
        }
        start = Math.min(anchor, cursor);
        end = Math.max(anchor, cursor);
      }
      Bundle args = new Bundle();
      args.putInt(AccessibilityNodeInfoCompat.ACTION_ARGUMENT_SELECTION_START_INT, start);
      args.putInt(AccessibilityNodeInfoCompat.ACTION_ARGUMENT_SELECTION_END_INT, end);
      pipelineReturner.ifPresent(
          feedbackReturner ->
              feedbackReturner.returnFeedback(
                  eventId,
                  Feedback.nodeAction(
                      node, AccessibilityNodeInfoCompat.ACTION_SET_SELECTION, args)));
    }
    sendViewTextTraversedAtGranularityEvent(
        range[0], range[1], forward, text, granularity, node, eventId);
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
