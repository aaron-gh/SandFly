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

package io.github.aaron_gh.sandfly.brailleime;

import static io.github.aaron_gh.sandfly.braille.common.ImeConnection.AnnounceType.NORMAL;
import static io.github.aaron_gh.sandfly.braille.common.ImeConnection.AnnounceType.SILENCE;

import android.content.Context;
import android.content.res.Resources;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.text.InputType;
import android.text.TextUtils;
import android.view.KeyEvent;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputConnection;
import androidx.annotation.Nullable;
import io.github.aaron_gh.sandfly.braille.common.BrailleCommonSandFlySpeaker;
import io.github.aaron_gh.sandfly.braille.common.BrailleCommonUtils;
import io.github.aaron_gh.sandfly.braille.common.BrailleImeAction;
import io.github.aaron_gh.sandfly.braille.common.BrailleUserPreferences;
import io.github.aaron_gh.sandfly.braille.common.FeedbackManager;
import io.github.aaron_gh.sandfly.braille.common.ImeConnection;
import io.github.aaron_gh.sandfly.braille.common.translate.BrailleLanguages;
import io.github.aaron_gh.sandfly.braille.common.translate.BrailleLanguages.Code;
import io.github.aaron_gh.sandfly.braille.common.translate.EditBuffer;
import io.github.aaron_gh.sandfly.braille.common.translate.EditBufferUtils;
import io.github.aaron_gh.sandfly.braille.interfaces.BrailleCharacter;
import io.github.aaron_gh.sandfly.braille.interfaces.BrailleDisplayForBrailleIme;
import io.github.aaron_gh.sandfly.braille.interfaces.BrailleDisplayForBrailleIme.ResultForDisplay;
import io.github.aaron_gh.sandfly.braille.interfaces.BrailleImeForBrailleDisplay;
import io.github.aaron_gh.sandfly.braille.interfaces.ImeAction;
import io.github.aaron_gh.sandfly.braille.interfaces.SandFlyForBrailleIme;
import io.github.aaron_gh.sandfly.utils.input.AccessibilityTextInput;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.function.Supplier;

/**
 * Braille typed on a braille display, put into the focused text field through the screen reader's
 * own input connection (Android 13+), whichever keyboard is in use. It edits with the same edit
 * buffer and actions as the braille keyboard, and shows the field on the display as it does.
 */
public final class AccessibilityBrailleTyping
    implements BrailleImeForBrailleDisplay, AccessibilityTextInput.Listener {

  private static final String TAG = "AccessibilityBrailleTyping";
  /** How long after its last edit a text change is taken as braille display typing. */
  private static final long EDIT_EVENT_MS = 1_000L;

  private static final int[] SEND_BUTTON_ATTEMPT_DELAYS_MS = {100, 200, 300};

  private final Context context;
  private final SandFlyForBrailleIme sandFlyForBrailleIme;
  private final BrailleDisplayForBrailleIme brailleDisplayForBrailleIme;
  private final BrailleImeActor actor;
  private final Handler handler = new Handler(Looper.getMainLooper());

  @Nullable private EditBuffer editBuffer;
  @Nullable private String editBufferKey;
  private volatile long lastEditUptime;
  /** Whether the last edit came from braille typed on the screen, not on a braille display. */
  private volatile boolean lastEditFromScreen;
  /** Whether braille typed on the screen is being put in the field now. */
  private boolean screenInput;

  AccessibilityBrailleTyping(
      Context context,
      SandFlyForBrailleIme sandFlyForBrailleIme,
      BrailleDisplayForBrailleIme brailleDisplayForBrailleIme,
      FeedbackManager feedbackManager) {
    this.context = context;
    this.sandFlyForBrailleIme = sandFlyForBrailleIme;
    this.brailleDisplayForBrailleIme = brailleDisplayForBrailleIme;
    actor = new BrailleImeActor(context, actorCallback, sandFlyForBrailleIme, feedbackManager);
    AccessibilityTextInput.addListener(this);
  }

  /** Stops following the field, when the screen reader stops. */
  void shutdown() {
    AccessibilityTextInput.removeListener(this);
    handler.removeCallbacksAndMessages(null);
  }

  /** Whether a text change at {@code eventTime} comes from typing through this. */
  boolean isRecentEdit(long eventTime) {
    long edit = lastEditUptime;
    return edit != 0 && eventTime - edit <= EDIT_EVENT_MS && eventTime >= edit - 50;
  }

  /** Whether the last edit came from braille typed on the screen. */
  boolean isLastEditFromScreen() {
    return lastEditFromScreen;
  }

  private void markEdit() {
    lastEditFromScreen = screenInput;
    lastEditUptime = SystemClock.uptimeMillis();
  }

  /**
   * The actor that types and edits through this, for braille typed on the screen. Run its actions
   * in {@link #fromScreen}.
   */
  public BrailleImeActor actor() {
    return actor;
  }

  /**
   * Runs {@code action}, which types or edits with braille typed on the screen: keyboard echo
   * follows the braille keyboard's setting, and a connected braille display shows the field after.
   */
  public <T> T fromScreen(Supplier<T> action) {
    boolean outer = screenInput;
    screenInput = true;
    try {
      markEdit();
      return action.get();
    } finally {
      screenInput = outer;
      showOnBrailleDisplay(/* retranslate= */ false);
    }
  }

  /** Whether a text field takes input that braille typed on the screen can go into. */
  public boolean isEditing() {
    return AccessibilityTextInput.isEditing();
  }

  // AccessibilityTextInput.Listener

  @Override
  public void onStartInput(EditorInfo editorInfo, boolean restarting) {
    if (!restarting) {
      actor.resetFieldSuggestion();
    }
    if (isBrailleKeyboardActivated()) {
      showOnBrailleDisplay(/* retranslate= */ false);
    }
  }

  @Override
  public void onFinishInput() {
    // The braille typed so far goes into the field it was typed for, not the next one.
    commitHoldings();
    editBuffer = null;
    editBufferKey = null;
  }

  @Override
  public void onUpdateSelection(int oldSelStart, int oldSelEnd, int newSelStart, int newSelEnd) {
    if (editBuffer == null || !isConnectionValid()) {
      return;
    }
    editBuffer.onSelectionUpdated(
        imeConnection(),
        newSelStart,
        newSelEnd,
        AccessibilityTextInput.composingStart(),
        AccessibilityTextInput.composingEnd());
  }

  // BrailleImeForBrailleDisplay

  @Override
  public void onBrailleDisplayConnected() {}

  @Override
  public void onBrailleDisplayDisconnected() {
    commitHoldings();
  }

  @Override
  public boolean performImeAction(ImeAction action) {
    markEdit();
    boolean result = actor.performAction((BrailleImeAction) action);
    if (result) {
      showOnBrailleDisplay(/* retranslate= */ false);
    }
    return result;
  }

  @Override
  public boolean sendBrailleDots(BrailleCharacter brailleCharacter) {
    markEdit();
    boolean result;
    if (brailleCharacter.isEmpty()) {
      result = actor.performAction(BrailleImeAction.ADD_SPACE_OR_NEXT_ITEM);
    } else if (brailleCharacter.equals(BrailleCharacter.DOT7)) {
      result = actor.performAction(BrailleImeAction.DELETE_CHARACTER_OR_PREVIOUS_ITEM);
    } else if (brailleCharacter.equals(BrailleCharacter.DOT8)) {
      result = commitHoldingsAndPerformEnterKeyAction();
    } else {
      result = !TextUtils.isEmpty(actor.performTyping(brailleCharacter, () -> {}));
    }
    if (result) {
      showOnBrailleDisplay(/* retranslate= */ false);
    }
    return result;
  }

  @Override
  public boolean moveTextFieldCursor(int toIndex) {
    EditBuffer buffer = editBuffer();
    if (buffer == null) {
      return false;
    }
    boolean result = buffer.moveTextFieldCursor(imeConnection(), toIndex);
    if (result) {
      speakCharacterAtRouting(toIndex);
      showOnBrailleDisplay(/* retranslate= */ false);
    }
    return result;
  }

  private void speakCharacterAtRouting(int index) {
    EditorInfo editorInfo = AccessibilityTextInput.editorInfo();
    InputConnection connection = AccessibilityTextInput.inputConnection();
    if (!BrailleUserPreferences.readSpeakCharacterAtRouting(context)
        || editorInfo == null
        || connection == null
        || BrailleCommonUtils.isPasswordField(editorInfo)) {
      return;
    }
    String text = EditBufferUtils.getTextFieldText(connection);
    if (index < 0 || index >= text.length()) {
      return;
    }
    int end = index + Character.charCount(text.codePointAt(index));
    EditBufferUtils.speak(
        context, BrailleCommonSandFlySpeaker.getInstance(), text.substring(index, end));
  }

  @Override
  public boolean moveHoldingsCursor(int toIndex) {
    EditBuffer buffer = editBuffer();
    if (buffer == null) {
      return false;
    }
    boolean result = buffer.moveHoldingsCursor(imeConnection(), toIndex);
    if (result) {
      showOnBrailleDisplay(/* retranslate= */ false);
    }
    return result;
  }

  @Override
  public void commitHoldings() {
    if (editBuffer != null && isConnectionValid()) {
      markEdit();
      editBuffer.commit(imeConnection());
    }
  }

  @Override
  public boolean commitHoldingsAndPerformEnterKeyAction() {
    EditorInfo editorInfo = AccessibilityTextInput.editorInfo();
    InputConnection connection = AccessibilityTextInput.inputConnection();
    if (editorInfo == null || connection == null) {
      return false;
    }
    markEdit();
    if (EditBufferUtils.isMultiLineField(editorInfo.inputType)) {
      return performImeAction(BrailleImeAction.ADD_NEWLINE);
    }
    commitHoldings();
    int editorAction = editorInfo.imeOptions & EditorInfo.IME_MASK_ACTION;
    if ((editorInfo.imeOptions & EditorInfo.IME_FLAG_NO_ENTER_ACTION) == 0
        && editorAction != EditorInfo.IME_ACTION_UNSPECIFIED
        && editorAction != EditorInfo.IME_ACTION_NONE) {
      return connection.performEditorAction(editorAction);
    }
    connection.sendKeyEvent(new KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_ENTER));
    return connection.sendKeyEvent(new KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_ENTER));
  }

  @Override
  public void updateResultForDisplay() {
    showOnBrailleDisplay(/* retranslate= */ false);
  }

  /** Whether a text field takes input through the screen reader's own connection now. */
  @Override
  public boolean isBrailleKeyboardActivated() {
    return AccessibilityTextInput.isEditing();
  }

  @Override
  public boolean handleBrailleKeyForBARDMobile(int keyCode) {
    return false;
  }

  /** Shows the field and the braille being typed on the display, as the braille keyboard does. */
  void showOnBrailleDisplay(boolean retranslate) {
    handler.post(
        () -> {
          if (!brailleDisplayForBrailleIme.isBrailleDisplayConnectedAndNotSuspended()
              || !isConnectionValid()) {
            return;
          }
          EditBuffer buffer = editBuffer();
          EditorInfo editorInfo = AccessibilityTextInput.editorInfo();
          InputConnection connection = AccessibilityTextInput.inputConnection();
          if (buffer == null || editorInfo == null || connection == null) {
            return;
          }
          ImeConnection imeConnection = imeConnection();
          ResultForDisplay result =
              ResultForDisplay.builder()
                  .setHoldingsInfo(buffer.getHoldingsInfo(imeConnection))
                  .setOnScreenText(EditBufferUtils.getTextFieldText(connection))
                  .setTextSelection(BrailleCommonUtils.getTextSelection(connection))
                  .setIsMultiLine(EditBufferUtils.isMultiLineField(editorInfo.inputType))
                  .setAction(actionLabel(context, editorInfo).toString())
                  .setHint(Utils.getHint(imeConnection).toString())
                  .setTextMasked(
                      BrailleCommonUtils.isPasswordField(editorInfo)
                          && !BrailleCommonUtils.isVisiblePasswordField(editorInfo))
                  .setRetranslate(retranslate)
                  .build();
          brailleDisplayForBrailleIme.showOnDisplay(result);
        });
  }

  private boolean isConnectionValid() {
    return AccessibilityTextInput.inputConnection() != null
        && AccessibilityTextInput.editorInfo() != null;
  }

  private ImeConnection imeConnection() {
    boolean echo = sandFlyForBrailleIme.shouldEchoBrailleCharacters(!screenInput);
    return new ImeConnection(
        AccessibilityTextInput.inputConnection(),
        AccessibilityTextInput.editorInfo(),
        echo ? NORMAL : SILENCE);
  }

  /**
   * The edit buffer for the braille keyboard's table and contracted setting. A change of either
   * puts the braille typed so far into the field, then starts a buffer for the new ones.
   */
  @Nullable
  private EditBuffer editBuffer() {
    Code code = BrailleUserPreferences.readCurrentActiveInputCodeAndCorrect(context);
    boolean contracted =
        BrailleUserPreferences.readContractedMode(context) && code.isSupportsContracted(context);
    if (BrailleIme.takesBrailleCells(AccessibilityTextInput.editorInfo())) {
      code = Code.UNICODE_BRAILLE;
      contracted = false;
    }
    String key = code.name() + ":" + contracted;
    if (editBuffer != null && Objects.equals(key, editBufferKey)) {
      return editBuffer;
    }
    if (editBuffer != null && isConnectionValid()) {
      editBuffer.commit(imeConnection());
    }
    BrailleImeLog.d(TAG, "Code: " + code.name() + " contracted: " + contracted);
    editBuffer =
        BrailleLanguages.createEditBuffer(
            context,
            BrailleCommonSandFlySpeaker.getInstance(),
            code,
            BrailleUserPreferences.readTranslatorFactory(context),
            contracted);
    editBufferKey = key;
    return editBuffer;
  }

  /** The label of the field's action, such as Send or Search, or an empty string. */
  private static CharSequence actionLabel(Context context, EditorInfo editorInfo) {
    if (!TextUtils.isEmpty(editorInfo.actionLabel)) {
      return editorInfo.actionLabel;
    }
    String name =
        switch (editorInfo.imeOptions & EditorInfo.IME_MASK_ACTION) {
          case EditorInfo.IME_ACTION_GO -> "ime_action_go";
          case EditorInfo.IME_ACTION_SEARCH -> "ime_action_search";
          case EditorInfo.IME_ACTION_SEND -> "ime_action_send";
          case EditorInfo.IME_ACTION_NEXT -> "ime_action_next";
          case EditorInfo.IME_ACTION_DONE -> "ime_action_done";
          case EditorInfo.IME_ACTION_PREVIOUS -> "ime_action_previous";
          default -> null;
        };
    if (name == null) {
      return "";
    }
    Resources system = Resources.getSystem();
    int id = system.getIdentifier(name, "string", "android");
    return id == 0 ? "" : system.getText(id);
  }

  private void performEditorAction() {
    EditorInfo editorInfo = AccessibilityTextInput.editorInfo();
    InputConnection connection = AccessibilityTextInput.inputConnection();
    if (editorInfo == null || connection == null) {
      return;
    }
    int editorAction = editorInfo.imeOptions & EditorInfo.IME_MASK_ACTION;
    if (SubmitAction.sendsWithButton(editorInfo.imeOptions)) {
      clickSendButton(editorInfo, editorAction, /* attempt= */ 0);
    } else {
      connection.performEditorAction(editorAction);
      speakSubmitting(editorAction);
    }
  }

  /**
   * Presses the send button next to the field, trying again while the app updates for the text
   * just committed; without one, performs the editor action, or presses Enter in a single-line
   * field.
   */
  private void clickSendButton(EditorInfo editorInfo, int editorAction, int attempt) {
    handler.postDelayed(
        () -> {
          if (sandFlyForBrailleIme.clickSendButton(sendWords(editorInfo))) {
            speakSubmitting(EditorInfo.IME_ACTION_SEND);
            return;
          }
          if (attempt + 1 < SEND_BUTTON_ATTEMPT_DELAYS_MS.length) {
            clickSendButton(editorInfo, editorAction, attempt + 1);
            return;
          }
          InputConnection connection = AccessibilityTextInput.inputConnection();
          if (connection == null) {
            return;
          }
          if (editorAction != EditorInfo.IME_ACTION_UNSPECIFIED
              && editorAction != EditorInfo.IME_ACTION_NONE) {
            connection.performEditorAction(editorAction);
            speakSubmitting(editorAction);
          } else if (!isMultiLine(editorInfo)) {
            connection.sendKeyEvent(new KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_ENTER));
            connection.sendKeyEvent(new KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_ENTER));
            speakSubmitting(EditorInfo.IME_ACTION_DONE);
          }
        },
        SEND_BUTTON_ATTEMPT_DELAYS_MS[attempt]);
  }

  private void speakSubmitting(int editorAction) {
    if (editorAction == EditorInfo.IME_ACTION_NEXT) {
      BrailleCommonSandFlySpeaker.getInstance()
          .speak(context.getString(R.string.perform_action_next));
    } else if (BrailleUserPreferences.readSpeakSubmitting(context)) {
      BrailleCommonSandFlySpeaker.getInstance()
          .speak(context.getString(R.string.perform_action_submitting));
    }
  }

  private static List<String> sendWords(EditorInfo editorInfo) {
    Set<String> words = new LinkedHashSet<>();
    if (!TextUtils.isEmpty(editorInfo.actionLabel)) {
      words.add(editorInfo.actionLabel.toString());
    }
    Resources system = Resources.getSystem();
    int id = system.getIdentifier("ime_action_send", "string", "android");
    if (id != 0) {
      words.add(system.getString(id));
    }
    words.add("Send");
    return new ArrayList<>(words);
  }

  private static boolean isMultiLine(EditorInfo editorInfo) {
    return (editorInfo.inputType & InputType.TYPE_MASK_CLASS) == InputType.TYPE_CLASS_TEXT
        && (editorInfo.inputType & InputType.TYPE_TEXT_FLAG_MULTI_LINE) != 0;
  }

  private final BrailleImeActor.Callback actorCallback =
      new BrailleImeActor.Callback() {
        @Override
        public void hideBrailleKeyboard() {}

        @Override
        public void switchToNextInputMethod() {}

        @Override
        public void showContextMenu() {}

        @Override
        public void performEditorAction() {
          AccessibilityBrailleTyping.this.performEditorAction();
        }

        @Override
        public void submitText() {
          AccessibilityBrailleTyping.this.performEditorAction();
        }

        @Override
        public void toggleOrientationLock() {}

        @Override
        public void switchToNextBrailleTable() {}

        @Override
        public void startEmojiSearch() {}

        @Override
        public boolean isConnectionValid() {
          return AccessibilityBrailleTyping.this.isConnectionValid();
        }

        @Override
        public ImeConnection getImeConnection() {
          return imeConnection();
        }

        @Override
        public EditBuffer getEditBuffer() {
          return editBuffer();
        }
      };
}
