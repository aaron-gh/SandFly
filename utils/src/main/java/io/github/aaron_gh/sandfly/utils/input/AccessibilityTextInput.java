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

package io.github.aaron_gh.sandfly.utils.input;

import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.InputMethod;
import android.os.Build;
import android.text.InputType;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputConnection;
import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * The text field the accessibility service edits through its own input connection (Android 13+),
 * next to whichever keyboard is in use. Braille typed on a braille display or on the screen goes
 * into the field through it, without the braille keyboard being the system keyboard.
 */
public final class AccessibilityTextInput {

  /** Told when a text field starts or finishes taking input, and when its selection changes. */
  public interface Listener {
    void onStartInput(EditorInfo editorInfo, boolean restarting);

    void onFinishInput();

    void onUpdateSelection(int oldSelStart, int oldSelEnd, int newSelStart, int newSelEnd);
  }

  private static final CopyOnWriteArrayList<Listener> listeners = new CopyOnWriteArrayList<>();
  @Nullable private static AccessibilityService service;
  @Nullable private static AccessibilityInputConnectionAdapter adapter;

  private AccessibilityTextInput() {}

  /** Whether the system gives accessibility services an input connection. */
  public static boolean isSupported() {
    return Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU;
  }

  /** Called with the service as it starts, and with null as it stops. */
  public static void setService(@Nullable AccessibilityService accessibilityService) {
    service = accessibilityService;
    adapter = null;
  }

  /** The input method the service returns from {@code onCreateInputMethod}. */
  @RequiresApi(api = Build.VERSION_CODES.TIRAMISU)
  public static InputMethod createInputMethod(AccessibilityService accessibilityService) {
    return new Method(accessibilityService);
  }

  public static void addListener(Listener listener) {
    listeners.addIfAbsent(listener);
  }

  public static void removeListener(Listener listener) {
    listeners.remove(listener);
  }

  /** The field taking input, or null when none does or the system has no such connection. */
  @Nullable
  public static EditorInfo editorInfo() {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
      return null;
    }
    InputMethod inputMethod = inputMethod();
    if (inputMethod == null || !inputMethod.getCurrentInputStarted()) {
      return null;
    }
    return inputMethod.getCurrentInputEditorInfo();
  }

  /** Whether a text field takes input now. */
  public static boolean isEditing() {
    EditorInfo info = editorInfo();
    return info != null && info.inputType != InputType.TYPE_NULL && inputConnection() != null;
  }

  /**
   * An {@link InputConnection} to the field taking input, or null. Composing text is kept by the
   * connection itself, as the system's connection for accessibility services has none.
   */
  @Nullable
  public static InputConnection inputConnection() {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
      return null;
    }
    InputMethod inputMethod = inputMethod();
    if (inputMethod == null || !inputMethod.getCurrentInputStarted()) {
      return null;
    }
    if (inputMethod.getCurrentInputConnection() == null) {
      return null;
    }
    if (adapter == null) {
      adapter = new AccessibilityInputConnectionAdapter(inputMethod);
    }
    return adapter;
  }

  /** The start of the composing text kept by the connection, or -1. */
  public static int composingStart() {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU || adapter == null) {
      return -1;
    }
    return adapter.composingStart();
  }

  /** The end of the composing text kept by the connection, or -1. */
  public static int composingEnd() {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU || adapter == null) {
      return -1;
    }
    return adapter.composingEnd();
  }

  @Nullable
  @RequiresApi(api = Build.VERSION_CODES.TIRAMISU)
  private static InputMethod inputMethod() {
    if (service == null) {
      return null;
    }
    return service.getInputMethod();
  }

  @RequiresApi(api = Build.VERSION_CODES.TIRAMISU)
  private static final class Method extends InputMethod {
    Method(AccessibilityService accessibilityService) {
      super(accessibilityService);
    }

    @Override
    public void onStartInput(EditorInfo attribute, boolean restarting) {
      super.onStartInput(attribute, restarting);
      if (adapter != null) {
        adapter.forgetComposingText();
      }
      for (Listener listener : listeners) {
        listener.onStartInput(attribute, restarting);
      }
    }

    @Override
    public void onFinishInput() {
      super.onFinishInput();
      if (adapter != null) {
        adapter.forgetComposingText();
      }
      for (Listener listener : listeners) {
        listener.onFinishInput();
      }
    }

    @Override
    public void onUpdateSelection(
        int oldSelStart,
        int oldSelEnd,
        int newSelStart,
        int newSelEnd,
        int candidatesStart,
        int candidatesEnd) {
      super.onUpdateSelection(
          oldSelStart, oldSelEnd, newSelStart, newSelEnd, candidatesStart, candidatesEnd);
      for (Listener listener : listeners) {
        listener.onUpdateSelection(oldSelStart, oldSelEnd, newSelStart, newSelEnd);
      }
    }
  }
}
