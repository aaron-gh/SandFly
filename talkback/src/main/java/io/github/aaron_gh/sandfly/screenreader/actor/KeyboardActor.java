/*
 * Copyright (C) 2025 Google Inc.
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

import android.content.Context;
import io.github.aaron_gh.sandfly.screenreader.keyboard.KeyComboManager;
import io.github.aaron_gh.sandfly.screenreader.keyboard.KeyboardShortcutsDialog;

/** Actor performs TalkBack keyboard related actions. */
public class KeyboardActor {
  private final Context context;
  private KeyboardShortcutsDialog keyboardShortcutsDialog;

  public KeyboardActor(Context context) {
    this.context = context;
    keyboardShortcutsDialog = new KeyboardShortcutsDialog(this.context);
  }

  public void setKeyComboManager(KeyComboManager keyComboManager) {
    keyboardShortcutsDialog.setKeyComboManager(keyComboManager);
  }

  public void showKeyboardShortcutsDialog() {
    keyboardShortcutsDialog.showDialog();
  }
}
