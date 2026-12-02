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

package com.google.android.accessibility.talkback.dialog;

import static com.google.android.accessibility.utils.Performance.EVENT_ID_UNTRACKED;

import android.content.Context;
import android.content.DialogInterface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.InsetDrawable;
import android.os.Handler;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.Window;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.RadioGroup;
import android.widget.TextView;
import androidx.annotation.Nullable;
import androidx.annotation.VisibleForTesting;
import androidx.core.view.ViewCompat;
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat;
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat.AccessibilityActionCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.accessibility.talkback.Feedback;
import com.google.android.accessibility.talkback.Pipeline.FeedbackReturner;
import com.google.android.accessibility.talkback.R;
import com.google.android.accessibility.talkback.TalkBackService;
import com.google.android.accessibility.talkback.granularediting.RangeSelection;
import com.google.android.accessibility.talkback.menurules.TextEntityMenu;
import com.google.android.accessibility.utils.ClipboardHistory;
import com.google.android.accessibility.utils.SharedPreferencesUtils;
import com.google.android.accessibility.utils.SpannableUtils;
import com.google.android.accessibility.utils.material.A11yAlertDialogWrapper;
import com.google.android.accessibility.utils.output.EmojiSpeech;
import com.google.android.accessibility.utils.output.FeedbackItem;
import com.google.android.accessibility.utils.output.SpeechController;
import com.google.android.libraries.accessibility.utils.log.LogUtils;
import java.text.BreakIterator;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.BitSet;
import java.util.List;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;
import kotlin.ranges.IntRange;

/**
 * Dialog that allows selecting and copying text from the entire screen
 * with granularity options (addresses and numbers, characters, words, and paragraphs),
 * selecting words individually from the last spoken phrase, or choosing which of the texts that
 * Continuous copy collected to save. Long pressing an item, or its Start selection and End
 * selection actions, checks every item between two.
 */
public class WordSelectionDialog extends BaseDialog {

  public enum Granularity {
    /** The web and email addresses, phone numbers and codes found by {@link TextEntityMenu}. */
    ENTITIES,
    CHARACTERS,
    WORDS,
    PARAGRAPHS,
    /** One item for each text Continuous copy collected, as it is. */
    LINES
  }

  private static final String TAG = "WordSelectionDialog";

  /** What a check box of the Continuous copy window changes, see {@link CheckScope}. */
  private static final String PREF_CHECK_SCOPE = "continuous_copy_check_scope";

  /** The items that checking or unchecking an item of the Continuous copy window changes. */
  @VisibleForTesting
  enum CheckScope {
    ITEM,
    ITEM_AND_BELOW,
    SAME_TYPE
  }

  @VisibleForTesting static final int MAX_TOKENS = 1000;
  /** The most text collected from the screen or the last utterance. */
  @VisibleForTesting static final int MAX_TEXT_CHARS = 20_000;
  /** The longest item; longer paragraphs and words are split into several items. */
  @VisibleForTesting static final int MAX_ITEM_CHARS = 300;

  // One thread, which ends when it has been idle for a while.
  private static final ThreadPoolExecutor EXECUTOR = createExecutor();

  private static ThreadPoolExecutor createExecutor() {
    ThreadPoolExecutor executor =
        new ThreadPoolExecutor(
            1,
            1,
            30,
            TimeUnit.SECONDS,
            new LinkedBlockingQueue<>(),
            r -> {
              Thread thread = new Thread(r, "WordSelection");
              thread.setDaemon(true);
              return thread;
            });
    executor.allowCoreThreadTimeOut(true);
    return executor;
  }

  /** One item of the list. */
  @VisibleForTesting
  static final class Token {
    final String text;
    /**
     * What joins this item to the one before it when both are copied, because both come from one
     * paragraph or word that was too long for one item; null when the granularity's delimiter does.
     */
    @Nullable final String glue;

    Token(String text, @Nullable String glue) {
      this.text = text;
      this.glue = glue;
    }
  }

  /** The items of one granularity, and whether text was left out. */
  @VisibleForTesting
  static final class Tokens {
    final List<Token> items = new ArrayList<>();
    boolean truncated;

    List<String> texts() {
      List<String> texts = new ArrayList<>();
      for (Token token : items) {
        texts.add(token.text);
      }
      return texts;
    }

    boolean isFull() {
      return items.size() >= MAX_TOKENS;
    }
  }

  /**
   * The collected text, and whether the {@link #MAX_TEXT_CHARS} limit cut it off, with the
   * addresses and numbers found in it.
   */
  @VisibleForTesting
  static final class Collected {
    final List<String> paragraphs = new ArrayList<>();
    final List<String> entities = new ArrayList<>();
    int chars;
    boolean truncated;

    /** Adds {@code text} within the limit; returns false once the limit is reached. */
    boolean add(String text) {
      int room = MAX_TEXT_CHARS - chars;
      if (room <= 0) {
        truncated = true;
        return false;
      }
      if (text.length() > room) {
        text = text.substring(0, safeEnd(text, room));
        truncated = true;
      }
      paragraphs.add(text);
      chars += text.length();
      return !truncated;
    }
  }

  private List<String> paragraphs;
  private List<String> entities;
  private boolean textTruncated;
  private final List<Token> tokens = new ArrayList<>();
  private boolean listTruncated;
  @Nullable private TextView truncatedNotice;
  private final BitSet checked = new BitSet();
  private final RangeSelection range = new RangeSelection();
  @Nullable private final FeedbackReturner pipeline;
  private Granularity currentGranularity = Granularity.WORDS;
  @Nullable private RecyclerView wordsRecyclerView;
  @Nullable private TokenAdapter adapter;
  private final boolean showGranularityOptions;
  /** Whether every item starts checked, as the texts of Continuous copy do. */
  private boolean checkedAtFirst;
  /**
   * The type of the item of each text of Continuous copy, which the check boxes change together
   * with {@link CheckScope#SAME_TYPE}; null for other lists.
   */
  @Nullable private List<String> lineTypes;
  /** Whether the user stopped the Continuous copy collection before its end. */
  private boolean stoppedByUser;
  private CheckScope checkScope = CheckScope.ITEM;
  /**
   * The checks of the texts that a Continuous copy collected before Select more added the others,
   * which start checked; null when every text starts checked.
   */
  @Nullable private BitSet checkedBefore;
  /** How many of the texts {@link #checkedBefore} has the checks of. */
  private int itemsBefore;
  /**
   * Select more, given the checked texts once the window closed; null when the window has no
   * Select more button.
   */
  @Nullable private Consumer<BitSet> onSelectMore;
  @Nullable private A11yAlertDialogWrapper shown;
  /** The screen's text, whose list Scroll up and Scroll down scroll; null for other lists. */
  @Nullable private ScreenText.Session session;
  /** Whether a Scroll up or Scroll down runs. */
  private boolean scrolling;
  @Nullable private View entitiesButton;

  public WordSelectionDialog(
      Context context,
      int titleResId,
      Collected collected,
      @Nullable FeedbackReturner pipeline,
      boolean showGranularityOptions) {
    super(context, titleResId, pipeline);
    this.paragraphs = collected.paragraphs;
    this.entities = collected.entities;
    this.textTruncated = collected.truncated;
    this.pipeline = pipeline;
    this.showGranularityOptions = showGranularityOptions;
    setPositiveButtonStringRes(android.R.string.copy);
    setNegativeButtonStringRes(android.R.string.cancel);
    setNeutralButtonStringRes(R.string.button_select_all);
    setIncludePositiveButton(true);
    setIncludeNegativeButton(true);
  }

  @Override
  public void handleDialogClick(int buttonClicked) {
    // Handled by custom button listeners in showDialog().
  }

  @Override
  public void handleDialogDismiss() {
    @Nullable ScreenText.Session scrolled = session;
    if (scrolled != null) {
      session = null;
      EXECUTOR.execute(
          () -> {
            try {
              scrolled.restore();
            } catch (Throwable t) {
              LogUtils.w(TAG, "Can't scroll the list back: %s", t);
            }
          });
    }
    entitiesButton = null;
    shown = null;
    tokens.clear();
    checked.clear();
    range.clear();
    adapter = null;
    wordsRecyclerView = null;
    truncatedNotice = null;
  }

  @Override
  public @Nullable String getMessageString() {
    return null;
  }

  @Override
  public View getCustomizedView(LayoutInflater inflater) {
    View view = inflater.inflate(R.layout.word_selection_dialog, null, false);
    TextView granularityLabel = view.findViewById(R.id.granularity_label);
    truncatedNotice = view.findViewById(R.id.truncated_notice);
    RadioGroup radioGroup = view.findViewById(R.id.granularity_group);

    if (!showGranularityOptions) {
      if (granularityLabel != null) {
        granularityLabel.setVisibility(View.GONE);
      }
      if (radioGroup != null) {
        radioGroup.setVisibility(View.GONE);
      }
    } else if (radioGroup != null) {
      entitiesButton = radioGroup.findViewById(R.id.radio_entities);
      if (entitiesButton != null && entities.isEmpty()) {
        entitiesButton.setVisibility(View.GONE);
      }
      radioGroup.setOnCheckedChangeListener(
          (group, checkedId) -> {
            if (checkedId == R.id.radio_entities) {
              setGranularity(Granularity.ENTITIES);
            } else if (checkedId == R.id.radio_characters) {
              setGranularity(Granularity.CHARACTERS);
            } else if (checkedId == R.id.radio_paragraphs) {
              setGranularity(Granularity.PARAGRAPHS);
            } else {
              setGranularity(Granularity.WORDS);
            }
          });
    }

    setUpCheckScope(view);

    View selectMore = view.findViewById(R.id.select_more);
    if (selectMore != null) {
      selectMore.setVisibility(onSelectMore != null ? View.VISIBLE : View.GONE);
      selectMore.setOnClickListener(v -> selectMore());
    }

    boolean canScroll = session != null && session.canScroll();
    for (int id : new int[] {R.id.scroll_up, R.id.scroll_down}) {
      View button = view.findViewById(id);
      if (button != null) {
        button.setVisibility(canScroll ? View.VISIBLE : View.GONE);
        boolean forward = id == R.id.scroll_down;
        button.setOnClickListener(v -> scrollList(forward));
      }
    }

    wordsRecyclerView = view.findViewById(R.id.words_recycler_view);
    if (wordsRecyclerView != null) {
      wordsRecyclerView.setLayoutManager(new LinearLayoutManager(context));
      adapter = new TokenAdapter();
      wordsRecyclerView.setAdapter(adapter);
    }

    populateItems(currentGranularity);
    return view;
  }

  private void setGranularity(Granularity granularity) {
    if (currentGranularity == granularity) {
      return;
    }
    currentGranularity = granularity;
    populateItems(granularity);
    announceTruncated(SpeechController.QUEUE_MODE_INTERRUPT);
  }

  private void populateItems(Granularity granularity) {
    Tokens extracted =
        granularity == Granularity.ENTITIES
            ? entityTokens(entities)
            : extractTokens(paragraphs, granularity);
    tokens.clear();
    tokens.addAll(extracted.items);
    listTruncated = textTruncated || extracted.truncated;
    checked.clear();
    range.clear();
    if (checkedAtFirst) {
      checked.or(initialChecks(tokens.size(), checkedBefore, itemsBefore));
    }
    if (adapter != null) {
      adapter.notifyDataSetChanged();
    }
    if (truncatedNotice != null) {
      truncatedNotice.setText(truncatedText());
      truncatedNotice.setVisibility(listTruncated ? View.VISIBLE : View.GONE);
    }
    updateCounts();
  }

  /**
   * The checks the texts of the Continuous copy window start with: those of the first {@code
   * itemsBefore} as in {@code before}, the ones Select more added, or all when {@code before} is
   * null, checked.
   */
  @VisibleForTesting
  static BitSet initialChecks(int size, @Nullable BitSet before, int itemsBefore) {
    BitSet checks = new BitSet();
    checks.set(0, size);
    if (before != null) {
      for (int i = 0; i < Math.min(itemsBefore, size); i++) {
        checks.set(i, before.get(i));
      }
    }
    return checks;
  }

  /** Closes the window and lets Continuous copy go on, keeping the checks for its next window. */
  private void selectMore() {
    @Nullable Consumer<BitSet> more = onSelectMore;
    @Nullable A11yAlertDialogWrapper dialog = shown;
    if (more == null || dialog == null) {
      return;
    }
    onSelectMore = null;
    BitSet checks = (BitSet) checked.clone();
    dialog.dismiss();
    more.accept(checks);
  }

  /** Shows the check scope options in the Continuous copy window, hides them in other lists. */
  private void setUpCheckScope(View view) {
    View label = view.findViewById(R.id.check_scope_label);
    @Nullable RadioGroup group = view.findViewById(R.id.check_scope_group);
    boolean lines = lineTypes != null;
    if (label != null) {
      label.setVisibility(lines ? View.VISIBLE : View.GONE);
    }
    if (group == null) {
      return;
    }
    group.setVisibility(lines ? View.VISIBLE : View.GONE);
    if (!lines) {
      return;
    }
    checkScope = readCheckScope();
    group.check(
        switch (checkScope) {
          case ITEM_AND_BELOW -> R.id.radio_check_item_and_below;
          case SAME_TYPE -> R.id.radio_check_same_type;
          case ITEM -> R.id.radio_check_item;
        });
    group.setOnCheckedChangeListener(
        (g, checkedId) -> {
          checkScope =
              checkedId == R.id.radio_check_item_and_below
                  ? CheckScope.ITEM_AND_BELOW
                  : checkedId == R.id.radio_check_same_type
                      ? CheckScope.SAME_TYPE
                      : CheckScope.ITEM;
          SharedPreferencesUtils.getSharedPreferences(context)
              .edit()
              .putString(PREF_CHECK_SCOPE, checkScope.name())
              .apply();
        });
  }

  private CheckScope readCheckScope() {
    @Nullable String saved =
        SharedPreferencesUtils.getSharedPreferences(context).getString(PREF_CHECK_SCOPE, null);
    if (saved != null) {
      for (CheckScope scope : CheckScope.values()) {
        if (scope.name().equals(saved)) {
          return scope;
        }
      }
    }
    return CheckScope.ITEM;
  }

  /**
   * Checks or unchecks the item at {@code index}, and in the Continuous copy window the other items
   * that the check scope takes with it.
   */
  private void setChecked(int index, boolean isChecked) {
    @Nullable List<String> types = lineTypes;
    if (types == null || checkScope == CheckScope.ITEM) {
      checked.set(index, isChecked);
      updateCounts();
      return;
    }
    BitSet changed = itemsToChange(types, tokens.size(), index, checkScope);
    checked.andNot(changed);
    if (isChecked) {
      checked.or(changed);
    }
    if (adapter != null && wordsRecyclerView != null) {
      // Not while the list's check box is still handling its click.
      RecyclerView list = wordsRecyclerView;
      TokenAdapter listAdapter = adapter;
      list.post(
          () -> {
            if (adapter == listAdapter) {
              listAdapter.notifyDataSetChanged();
            }
          });
    }
    updateCounts();
    if (changed.cardinality() > 1 && pipeline != null) {
      // After the check box's own Checked or Not checked.
      pipeline.returnFeedback(
          EVENT_ID_UNTRACKED,
          Feedback.speech(
              selectedText(),
              SpeechController.SpeakOptions.create()
                  .setQueueMode(SpeechController.QUEUE_MODE_QUEUE)));
    }
  }

  /**
   * The items that checking or unchecking the item at {@code index} changes with {@code scope}, of
   * {@code size} items whose types are {@code types}.
   */
  @VisibleForTesting
  static BitSet itemsToChange(List<String> types, int size, int index, CheckScope scope) {
    BitSet items = new BitSet();
    switch (scope) {
      case ITEM_AND_BELOW -> items.set(index, size);
      case SAME_TYPE -> {
        @Nullable String type = index < types.size() ? types.get(index) : null;
        for (int i = 0; i < size; i++) {
          if (i == index || (type != null && i < types.size() && type.equals(types.get(i)))) {
            items.set(i);
          }
        }
      }
      case ITEM -> items.set(index);
    }
    return items;
  }

  private String selectedText() {
    return context.getString(
        R.string.continuous_copy_selected, checked.cardinality(), tokens.size());
  }

  /**
   * In the Continuous copy window, shows the number of checked items in the title and the number of
   * characters they have on Save.
   */
  private void updateCounts() {
    @Nullable A11yAlertDialogWrapper dialog = shown;
    if (lineTypes == null || dialog == null) {
      return;
    }
    // The title view only: a new window title would be announced as a window change.
    int titleId = context.getResources().getIdentifier("alertTitle", "id", context.getPackageName());
    @Nullable TextView title = titleId != 0 ? dialog.getDialog().findViewById(titleId) : null;
    if (title != null) {
      title.setText(titleText());
    } else {
      dialog.getDialog().setTitle(titleText());
    }
    Button save = dialog.getButton(DialogInterface.BUTTON_POSITIVE);
    if (save != null) {
      int characters = selectedCharacters(tokens, checked);
      save.setText(
          context
              .getResources()
              .getQuantityString(
                  R.plurals.continuous_copy_save_characters,
                  characters,
                  NumberFormat.getIntegerInstance().format(characters)));
    }
  }

  private String titleText() {
    return stoppedByUser
        ? context.getString(
            R.string.continuous_copy_stopped_selected, checked.cardinality(), tokens.size())
        : selectedText();
  }

  /** The characters Save copies: the checked items' and a line break between two. */
  @VisibleForTesting
  static int selectedCharacters(List<Token> tokens, BitSet checked) {
    int characters = 0;
    int count = 0;
    for (int i = checked.nextSetBit(0); i >= 0 && i < tokens.size(); i = checked.nextSetBit(i + 1)) {
      String text = tokens.get(i).text;
      characters += text.codePointCount(0, text.length());
      count++;
    }
    return count > 1 ? characters + count - 1 : characters;
  }

  private String truncatedText() {
    return context.getString(R.string.word_selection_list_cut_off, tokens.size());
  }

  private void announceTruncated(int queueMode) {
    if (listTruncated && pipeline != null) {
      pipeline.returnFeedback(
          EVENT_ID_UNTRACKED,
          Feedback.speech(
              truncatedText(), SpeechController.SpeakOptions.create().setQueueMode(queueMode)));
    }
  }

  /** One item for each address or number, as written. */
  @VisibleForTesting
  static Tokens entityTokens(List<String> entities) {
    Tokens tokens = new Tokens();
    for (String entity : entities) {
      if (tokens.isFull()) {
        tokens.truncated = true;
        break;
      }
      tokens.items.add(new Token(entity, /* glue= */ null));
    }
    return tokens;
  }

  /**
   * The items of {@code granularity}, other than {@link Granularity#ENTITIES}, which come from
   * {@link #entityTokens}.
   */
  @VisibleForTesting
  static Tokens extractTokens(List<String> paragraphs, Granularity granularity) {
    Tokens tokens = new Tokens();
    switch (granularity) {
      case LINES:
        // Continuous copy keeps to its own limits.
        for (String p : paragraphs) {
          tokens.items.add(new Token(p, /* glue= */ null));
        }
        break;
      case PARAGRAPHS:
        for (String p : paragraphs) {
          addPieces(tokens, p.trim(), /* glue= */ " ");
          if (tokens.truncated) {
            break;
          }
        }
        break;
      case CHARACTERS:
        String fullText = String.join("\n\n", paragraphs);
        BreakIterator boundary = BreakIterator.getCharacterInstance();
        boundary.setText(fullText);
        int start = boundary.first();
        for (int end = boundary.next(); end != BreakIterator.DONE; start = end, end = boundary.next()) {
          if (tokens.isFull()) {
            tokens.truncated = true;
            break;
          }
          tokens.items.add(new Token(fullText.substring(start, end), /* glue= */ null));
        }
        break;
      case WORDS:
      default:
        for (String p : paragraphs) {
          int length = p.length();
          int i = 0;
          while (i < length) {
            while (i < length && Character.isWhitespace(p.charAt(i))) {
              i++;
            }
            int wordStart = i;
            while (i < length && !Character.isWhitespace(p.charAt(i))) {
              i++;
            }
            if (i > wordStart) {
              addPieces(tokens, p.substring(wordStart, i), /* glue= */ "");
              if (tokens.truncated) {
                break;
              }
            }
          }
          if (tokens.truncated) {
            break;
          }
        }
        break;
    }
    return tokens;
  }

  /**
   * Adds {@code text} as one item, or as several of at most {@link #MAX_ITEM_CHARS} when it is
   * longer, split at whitespace where there is some. Sets {@link Tokens#truncated} when the list is
   * full before the end of {@code text}.
   */
  private static void addPieces(Tokens tokens, String text, String glue) {
    if (text.isEmpty()) {
      return;
    }
    if (tokens.isFull()) {
      tokens.truncated = true;
      return;
    }
    int start = 0;
    boolean first = true;
    while (start < text.length()) {
      if (tokens.isFull()) {
        tokens.truncated = true;
        return;
      }
      int end = text.length();
      if (end - start > MAX_ITEM_CHARS) {
        end = safeEnd(text, start + MAX_ITEM_CHARS);
        int space = end;
        while (space > start && !Character.isWhitespace(text.charAt(space - 1))) {
          space--;
        }
        if (space > start) {
          end = space;
        }
      }
      String piece = text.substring(start, end).trim();
      if (!piece.isEmpty()) {
        tokens.items.add(new Token(piece, first ? null : glue));
        first = false;
      }
      start = end;
    }
  }

  /** Returns {@code end}, moved back one so that it does not split a surrogate pair. */
  private static int safeEnd(String text, int end) {
    if (end > 0 && end < text.length() && Character.isHighSurrogate(text.charAt(end - 1))) {
      return end - 1;
    }
    return end;
  }

  @Override
  public A11yAlertDialogWrapper showDialog() {
    A11yAlertDialogWrapper dialog = super.showDialog();
    shown = dialog;
    if (dialog != null) {
      fillScreen(dialog);
      updateCounts();
      announceTruncated(SpeechController.QUEUE_MODE_QUEUE);
      Button neutralButton = dialog.getButton(DialogInterface.BUTTON_NEUTRAL);
      if (neutralButton != null) {
        neutralButton.setOnClickListener(v -> toggleSelectAll());
      }

      Button positiveButton = dialog.getButton(DialogInterface.BUTTON_POSITIVE);
      if (positiveButton != null) {
        positiveButton.setOnClickListener(
            v -> {
              if (checked.isEmpty()) {
                if (pipeline != null) {
                  int emptyFeedbackRes =
                      showGranularityOptions || currentGranularity == Granularity.LINES
                          ? R.string.no_text_selected
                          : R.string.no_words_selected;
                  pipeline.returnFeedback(
                      EVENT_ID_UNTRACKED,
                      Feedback.speech(context.getString(emptyFeedbackRes)));
                }
                return;
              }

              int count = checked.cardinality();
              ClipboardHistory.copy(context, joinSelected(tokens, checked, currentGranularity));
              if (pipeline != null) {
                pipeline.returnFeedback(
                    EVENT_ID_UNTRACKED,
                    Feedback.speech(
                        context
                            .getResources()
                            .getQuantityString(R.plurals.word_selection_copied, count, count)));
              }
              dialog.dismiss();
            });
      }
    }
    return dialog;
  }

  /**
   * Makes the dialog fill the screen, with the list taking the height between the options and the
   * buttons.
   */
  private void fillScreen(A11yAlertDialogWrapper dialog) {
    Window window = dialog.getWindow();
    if (window == null) {
      return;
    }
    // The material background's insets keep the dialog away from the screen edges.
    Drawable background = window.getDecorView().getBackground();
    if (background instanceof InsetDrawable inset && inset.getDrawable() != null) {
      window.setBackgroundDrawable(inset.getDrawable());
    }
    window.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
    // The dialog's panels wrap their content; up to the window's content they take its height.
    View content = window.findViewById(android.R.id.content);
    View view = wordsRecyclerView;
    while (view != null && view != content) {
      ViewParent parent = view.getParent();
      if (view != wordsRecyclerView) {
        ViewGroup.LayoutParams params = view.getLayoutParams();
        if (params != null) {
          params.height = ViewGroup.LayoutParams.MATCH_PARENT;
          view.setLayoutParams(params);
        }
      }
      view = (parent instanceof View parentView) ? parentView : null;
    }
  }

  /**
   * Scrolls the screen's list a page up or down, past the text read so far, and adds that page's
   * text to the list, keeping the checked items.
   */
  private void scrollList(boolean forward) {
    @Nullable ScreenText.Session scrolled = session;
    if (scrolled == null || scrolling) {
      return;
    }
    scrolling = true;
    EXECUTOR.execute(
        () -> {
          int result;
          @Nullable Collected collected = null;
          try {
            result = scrolled.scroll(forward);
            if (result > 0) {
              collected = scrolled.collected();
              try {
                collected.entities.addAll(findEntities(context, collected.paragraphs));
              } catch (Throwable t) {
                LogUtils.w(TAG, "Can't find addresses and numbers on the screen: %s", t);
              }
            }
          } catch (Throwable t) {
            LogUtils.w(TAG, "Can't scroll the list: %s", t);
            result = ScreenText.NOT_SCROLLED;
          }
          int scrollResult = result;
          @Nullable Collected added = collected;
          new Handler(context.getMainLooper())
              .post(
                  () -> {
                    scrolling = false;
                    if (adapter == null || session != scrolled) {
                      // Closed.
                      return;
                    }
                    if (added != null) {
                      addScrolledText(added, forward);
                    } else if (scrollResult == ScreenText.FULL) {
                      announceTruncated(SpeechController.QUEUE_MODE_INTERRUPT);
                    } else {
                      speak(context.getString(R.string.word_selection_no_more_text));
                    }
                  });
        });
  }

  /**
   * Shows {@code collected}, the text before with a page more of the list, keeping the checked
   * items when they are all still listed.
   */
  private void addScrolledText(Collected collected, boolean forward) {
    List<Token> before = new ArrayList<>(tokens);
    BitSet checkedBefore = (BitSet) checked.clone();
    paragraphs = collected.paragraphs;
    entities = collected.entities;
    textTruncated = collected.truncated;
    if (entitiesButton != null && !entities.isEmpty()) {
      entitiesButton.setVisibility(View.VISIBLE);
    }
    populateItems(currentGranularity);
    int added = tokens.size() - before.size();
    int offset = forward ? 0 : added;
    if (added >= 0 && sameTexts(before, tokens, offset)) {
      for (int i = checkedBefore.nextSetBit(0); i >= 0; i = checkedBefore.nextSetBit(i + 1)) {
        checked.set(i + offset);
      }
      if (adapter != null) {
        adapter.notifyDataSetChanged();
      }
    }
    if (added > 0) {
      speak(
          context.getResources().getQuantityString(R.plurals.word_selection_added, added, added));
    } else {
      speak(context.getString(R.string.word_selection_no_more_text));
    }
    announceTruncated(SpeechController.QUEUE_MODE_QUEUE);
  }

  /** Whether {@code after}, from {@code offset}, starts with the texts of {@code before}. */
  @VisibleForTesting
  static boolean sameTexts(List<Token> before, List<Token> after, int offset) {
    if (offset < 0 || offset + before.size() > after.size()) {
      return false;
    }
    for (int i = 0; i < before.size(); i++) {
      if (!before.get(i).text.equals(after.get(offset + i).text)) {
        return false;
      }
    }
    return true;
  }

  private void speak(String text) {
    if (pipeline != null) {
      pipeline.returnFeedback(
          EVENT_ID_UNTRACKED,
          Feedback.speech(
              text,
              SpeechController.SpeakOptions.create()
                  .setQueueMode(SpeechController.QUEUE_MODE_INTERRUPT)));
    }
  }

  /** Checks the item and marks it as the start of a range that End selection checks. */
  private void startSelection(int index) {
    if (index < 0 || index >= tokens.size()) {
      return;
    }
    range.start(index);
    checked.set(index);
    // Every item now offers End selection.
    if (adapter != null) {
      adapter.notifyDataSetChanged();
    }
    updateCounts();
    if (pipeline != null) {
      pipeline.returnFeedback(
          EVENT_ID_UNTRACKED,
          Feedback.speech(context.getString(R.string.selection_range_started)));
    }
  }

  /** Checks every item from the one Start selection marked to this one. */
  private void endSelection(int index) {
    if (index < 0 || index >= tokens.size()) {
      return;
    }
    IntRange chosen = range.end(index);
    checked.set(chosen.getFirst(), chosen.getLast() + 1);
    if (adapter != null) {
      adapter.notifyDataSetChanged();
    }
    updateCounts();
    if (pipeline != null) {
      int count = chosen.getLast() - chosen.getFirst() + 1;
      pipeline.returnFeedback(
          EVENT_ID_UNTRACKED,
          Feedback.speech(
              context
                  .getResources()
                  .getQuantityString(R.plurals.selection_range_selected, count, count)));
    }
  }

  private void toggleSelectAll() {
    boolean anyUnchecked = checked.cardinality() < tokens.size();
    if (anyUnchecked) {
      checked.set(0, tokens.size());
    } else {
      checked.clear();
    }
    range.clear();
    if (adapter != null) {
      adapter.notifyDataSetChanged();
    }
    updateCounts();
    if (pipeline != null) {
      String feedback =
          context.getString(anyUnchecked ? R.string.value_selected : R.string.value_not_selected);
      pipeline.returnFeedback(EVENT_ID_UNTRACKED, Feedback.speech(feedback));
    }
  }

  /**
   * Joins the checked items with the granularity's delimiter, or with their own glue where an item
   * continues the one before it and both are checked.
   */
  @VisibleForTesting
  static String joinSelected(List<Token> tokens, BitSet checked, Granularity granularity) {
    String delimiter =
        switch (granularity) {
          case PARAGRAPHS -> "\n\n";
          case ENTITIES, LINES -> "\n";
          case WORDS -> " ";
          case CHARACTERS -> "";
        };
    StringBuilder joined = new StringBuilder();
    int previous = -1;
    for (int i = checked.nextSetBit(0); i >= 0 && i < tokens.size(); i = checked.nextSetBit(i + 1)) {
      Token token = tokens.get(i);
      if (previous >= 0) {
        joined.append(token.glue != null && previous == i - 1 ? token.glue : delimiter);
      }
      joined.append(token.text);
      previous = i;
    }
    return joined.toString();
  }

  /**
   * Shows the word selection dialog for the last spoken utterance.
   *
   * @param service The TalkBackService instance.
   * @param pipeline The feedback returner for speech/audio.
   * @param fromMenu Whether the action was triggered from the context menu (uses saved utterance).
   */
  public static void showForLastUtterance(
      TalkBackService service, @Nullable FeedbackReturner pipeline, boolean fromMenu) {
    FeedbackItem item = null;
    if (fromMenu && service.getSpeechController() != null) {
      item = service.getSpeechController().getSavedUtterance();
    }
    if (item == null && service.getSpeechController() != null) {
      item = service.getSpeechController().getLastUtterance();
    }

    CharSequence copyableText =
        (item != null)
            ? EmojiSpeech.restoreOriginalText(SpannableUtils.getCopyableText(item.getAggregateText()))
            : null;
    String text = (copyableText != null) ? copyableText.toString().trim() : "";

    if (text.isEmpty()) {
      if (pipeline != null) {
        pipeline.returnFeedback(
            EVENT_ID_UNTRACKED,
            Feedback.speech(service.getString(R.string.no_phrase_to_select)));
      }
      return;
    }

    Collected collected = new Collected();
    collected.add(text);

    WordSelectionDialog dialog =
        new WordSelectionDialog(
            service,
            R.string.title_select_last_spoken_phrase_word_by_word,
            collected,
            pipeline,
            /* showGranularityOptions= */ false);
    if (fromMenu) {
      dialog.setRestoreFocus(true);
    }
    dialog.showDialog();
  }

  /**
   * Shows the texts Continuous copy collected, one item each, all checked; Save puts the checked
   * ones, one per line, on the clipboard and in the clipboard history. {@code types} has the type
   * of the item of each text, which a check box can change together; {@code stoppedByUser} whether
   * the user stopped the collection before its end, which the title says. The title gives the
   * number of checked texts, Save the number of their characters. The first {@code itemsBefore}
   * texts start with the checks of {@code checkedBefore} when it isn't null, as after Select more;
   * {@code onSelectMore}, when not null, adds the Select more button, which closes the window and
   * passes it the checked texts.
   */
  public static void showForLines(
      TalkBackService service,
      @Nullable FeedbackReturner pipeline,
      List<String> lines,
      List<String> types,
      boolean truncated,
      boolean stoppedByUser,
      @Nullable BitSet checkedBefore,
      int itemsBefore,
      @Nullable Consumer<BitSet> onSelectMore) {
    Collected collected = new Collected();
    collected.paragraphs.addAll(lines);
    collected.truncated = truncated;
    WordSelectionDialog dialog =
        new WordSelectionDialog(
            service,
            R.string.title_continuous_copy,
            collected,
            pipeline,
            /* showGranularityOptions= */ false);
    dialog.currentGranularity = Granularity.LINES;
    dialog.checkedAtFirst = true;
    dialog.lineTypes = new ArrayList<>(types);
    dialog.stoppedByUser = stoppedByUser;
    dialog.checkedBefore = checkedBefore;
    dialog.itemsBefore = itemsBefore;
    dialog.onSelectMore = onSelectMore;
    dialog.setPositiveButtonStringRes(R.string.continuous_copy_save);
    // The title before the window is shown; it changes with the checked items.
    int count = lines.size();
    int selected = initialChecks(count, checkedBefore, itemsBefore).cardinality();
    dialog.setTitle(
        stoppedByUser
            ? service.getString(R.string.continuous_copy_stopped_selected, selected, count)
            : service.getString(R.string.continuous_copy_selected, selected, count));
    dialog.showDialog();
  }

  /**
   * Collects the text on the screen off the main thread, then shows the dialog, with Scroll up and
   * Scroll down when the screen has a list that scrolls.
   */
  public static void showForScreen(TalkBackService service, @Nullable FeedbackReturner pipeline) {
    EXECUTOR.execute(
        () -> {
          Collected collected;
          @Nullable ScreenText.Session screen = null;
          try {
            screen = ScreenText.collect(service, pipeline);
            collected = screen.collected();
          } catch (Throwable t) {
            LogUtils.w(TAG, "Can't collect the text on the screen: %s", t);
            collected = new Collected();
          }
          try {
            collected.entities.addAll(findEntities(service, collected.paragraphs));
          } catch (Throwable t) {
            LogUtils.w(TAG, "Can't find addresses and numbers on the screen: %s", t);
          }
          Collected result = collected;
          @Nullable ScreenText.Session session = screen;
          new Handler(service.getMainLooper())
              .post(
                  () -> {
                    if (!TalkBackService.isServiceActive()) {
                      return;
                    }
                    if (result.paragraphs.isEmpty()) {
                      if (pipeline != null) {
                        pipeline.returnFeedback(
                            EVENT_ID_UNTRACKED,
                            Feedback.speech(service.getString(R.string.no_text_on_screen)));
                      }
                      return;
                    }

                    WordSelectionDialog dialog =
                        new WordSelectionDialog(
                            service,
                            R.string.title_copy_text_from_screen,
                            result,
                            pipeline,
                            /* showGranularityOptions= */ true);
                    dialog.session = session;
                    dialog.showDialog();
                  });
        });
  }

  /**
   * The web and email addresses, phone numbers and codes in {@code paragraphs}, as written, waiting
   * for Android's text classifier as long as {@link TextEntityMenu#classify} does.
   */
  private static List<String> findEntities(Context context, List<String> paragraphs) {
    List<String> found = new ArrayList<>();
    if (paragraphs.isEmpty()) {
      return found;
    }
    String text = String.join("\n\n", paragraphs);
    for (TextEntityMenu.Entity entity :
        TextEntityMenu.find(
            text,
            TextEntityMenu.classify(context, text),
            TextEntityMenu.ALL_TYPES,
            MAX_TOKENS)) {
      found.add(entity.getText());
    }
    return found;
  }

  private class TokenAdapter extends RecyclerView.Adapter<TokenViewHolder> {
    private final int minHeight =
        (int) (48 * context.getResources().getDisplayMetrics().density);

    @Override
    public TokenViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
      CheckBox checkBox = new CheckBox(context);
      checkBox.setLayoutParams(
          new RecyclerView.LayoutParams(
              ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
      checkBox.setMinHeight(minHeight);
      checkBox.setTextAppearance(R.style.A11yAlertDialogContentTextStyle);
      return new TokenViewHolder(checkBox);
    }

    @Override
    public void onBindViewHolder(TokenViewHolder holder, int position) {
      holder.checkBox.setOnCheckedChangeListener(null);
      holder.checkBox.setText(tokens.get(position).text);
      holder.checkBox.setChecked(checked.get(position));
      holder.checkBox.setOnCheckedChangeListener(
          (buttonView, isChecked) -> {
            int at = holder.getBindingAdapterPosition();
            if (at != RecyclerView.NO_POSITION) {
              setChecked(at, isChecked);
            }
          });
      // Long press starts a range, and once one is started, ends it. Start selection stays
      // available as an action to move the start.
      boolean started = range.isStarted();
      holder.checkBox.setOnLongClickListener(
          v -> {
            int at = holder.getBindingAdapterPosition();
            if (at != RecyclerView.NO_POSITION) {
              if (range.isStarted()) {
                endSelection(at);
              } else {
                startSelection(at);
              }
            }
            return true;
          });
      ViewCompat.replaceAccessibilityAction(
          holder.checkBox,
          AccessibilityActionCompat.ACTION_LONG_CLICK,
          context.getString(started ? R.string.selection_range_end : R.string.selection_range_start),
          null);
      if (holder.startActionId != View.NO_ID) {
        ViewCompat.removeAccessibilityAction(holder.checkBox, holder.startActionId);
        holder.startActionId = View.NO_ID;
      }
      if (started) {
        holder.startActionId =
            ViewCompat.addAccessibilityAction(
                holder.checkBox,
                context.getString(R.string.selection_range_start),
                (view, arguments) -> {
                  int at = holder.getBindingAdapterPosition();
                  if (at != RecyclerView.NO_POSITION) {
                    startSelection(at);
                  }
                  return true;
                });
      }
    }

    @Override
    public int getItemCount() {
      return tokens.size();
    }
  }

  private static class TokenViewHolder extends RecyclerView.ViewHolder {
    final CheckBox checkBox;
    /** The Start selection action added while a range is started, or {@link View#NO_ID}. */
    int startActionId = View.NO_ID;

    TokenViewHolder(CheckBox itemView) {
      super(itemView);
      this.checkBox = itemView;
    }
  }
}
